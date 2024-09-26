package com.marksandspencer.extractor.handler.event;

import com.marksandspencer.extractor.domain.Product;
import com.marksandspencer.extractor.domain.Version;
import com.marksandspencer.extractor.domain.enums.ChangeTypeEnums;
import com.marksandspencer.extractor.domain.event.Event;
import com.marksandspencer.extractor.domain.event.EventEnums;
import com.marksandspencer.extractor.domain.event.ProductStatusEvent;
import com.marksandspencer.extractor.kafka.KafkaMessageSender;
import com.marksandspencer.extractor.repository.FailedProductStatusEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class ProductStatusEventHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("${baseProductUrl}")
    private String baseUrl;

    @Value("${kafka.statusEvent.enabled}")
    private boolean sendStatusEvent;

    private final KafkaMessageSender kafkaMessageSender;

    private final FailedProductStatusEventRepository failedProductStatusEventRepository;

    private static final String PATH_TO_RESOURCE = "/api/products/v1/details/id/";
    
    @Autowired
    public ProductStatusEventHandler(final KafkaMessageSender kafkaMessageSender, FailedProductStatusEventRepository failedProductStatusEventRepository) {
        this.kafkaMessageSender = kafkaMessageSender;
        this.failedProductStatusEventRepository = failedProductStatusEventRepository;
    }

    public void process(final Product product) {
        if (sendStatusEvent) {
            final Event productStatusEvent = buildEvent(product);
            try {
                logger.info("Sending Product Status Event to Kafka :" + productStatusEvent.toString());
                kafkaMessageSender.sendMessage(productStatusEvent);
            } catch (Exception e) {
                pushEventToBackoutCollection((ProductStatusEvent) productStatusEvent);
                logger.error("Error occurred while sending Product Status Event. Event pushed to backout collection.");
            }
        }
    }

    public ProductStatusEvent buildEvent(Product product) {
        ProductStatusEvent productStatusEvent = new ProductStatusEvent();
        UUID eventId = UUID.randomUUID();
        productStatusEvent.setEventId(eventId.toString());
        productStatusEvent.setEventName(EventEnums.PRODUCT_STATUS_EVENT.value());
        productStatusEvent.setEventType(ChangeTypeEnums.UPDATE.value());
        productStatusEvent.setEventTime(Instant.now());

        ProductStatusEvent.EventMessage eventMessage = new ProductStatusEvent.EventMessage();
        eventMessage.setProductId(product.getProductId());
        eventMessage.setAssortmentListType(product.getAssortmentListType().value());
        eventMessage.setStatus(product.getStatus());
        eventMessage.setLastUpdatedSource(product.getLastUpdatedSource());
        List<ProductStatusEvent.Version> versions = product.getVersion().stream().map(version -> createVersion(version)).collect(Collectors.toList());

        eventMessage.setVersion(versions);

        List<ProductStatusEvent.EventMessage> eventMessages = new ArrayList<>();
        eventMessages.add(eventMessage);

        productStatusEvent.setEventMessages(eventMessages);

        productStatusEvent.setEventUrl(generateUri(product));

        return productStatusEvent;
    }

    private String generateUri(final Product product) {
        final String apiKey = baseUrl + PATH_TO_RESOURCE + product.getProductId();
        return apiKey;
    }

    private ProductStatusEvent.Version createVersion(Version version) {
        ProductStatusEvent.Version versionInfo = new ProductStatusEvent.Version();
        versionInfo.setBarcodes(version.getBarcodes());
        versionInfo.setVersion(version.getVersion());
        return versionInfo;
    }

    private void pushEventToBackoutCollection(ProductStatusEvent productStatusEvent) {
        failedProductStatusEventRepository.save(productStatusEvent);
    }
}
