package com.marksandspencer.extractor.handler.event;

import com.marksandspencer.common.service.ChangeTypeEnums;
import com.marksandspencer.extractor.domain.event.Event;
import com.marksandspencer.extractor.domain.event.EventEnums;
import com.marksandspencer.extractor.domain.event.ProductStatusChangeEvent;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.Version;
import com.marksandspencer.extractor.exception.EventMessageHandlerException;
import com.marksandspencer.extractor.kafka.KafkaMessageSender;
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
public class ProductStatusChangeEventHandler {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Value("${kafka.handler.baseProductUrl}")
	private String baseUrl;

	@Value("${kafka.statusChangeEvent.enabled}")
	private boolean sendStatusChangeEvent;

	private final KafkaMessageSender kafkaMessageSender;

	private static final String PATH_TO_RESOURCE = "/api/products/v1/details/id/";
	
	@Autowired
	public ProductStatusChangeEventHandler(final KafkaMessageSender kafkaMessageSender) {
		this.kafkaMessageSender = kafkaMessageSender;
	}

	public void process(final Product product, final Product existingProduct) {
		if (shouldEmitProductStatusChangeEvent(product, existingProduct)) {
			final Event productStatusChangeEvent = buildEvent(product);
			try {
				logger.info("Sending Product Status Change Event to Kafka :" + productStatusChangeEvent.toString());
				kafkaMessageSender.sendMessage(productStatusChangeEvent);
			} catch (Exception e) {
				throw new EventMessageHandlerException("Error occurred while sending Product Status Change Event", e);
			}
		}
	}

	private boolean shouldEmitProductStatusChangeEvent(final Product product, final Product existingProduct) {
		return sendStatusChangeEvent && isProductStatusChanged(product, existingProduct);
	}

	private boolean isProductStatusChanged(final Product product, final Product existingProduct) {
		return existingProduct == null || !product.getStatus().equals(existingProduct.getStatus());
	}

	public ProductStatusChangeEvent buildEvent(Product product) {
		ProductStatusChangeEvent productStatusChangeEvent = new ProductStatusChangeEvent();
		UUID eventId = UUID.randomUUID();
		productStatusChangeEvent.setEventId(eventId.toString());
		productStatusChangeEvent.setEventName(EventEnums.PRODUCT_STATUS_CHANGE_EVENT.value());
		productStatusChangeEvent.setEventType(ChangeTypeEnums.UPDATE.value());
		productStatusChangeEvent.setEventTime(Instant.now());

		ProductStatusChangeEvent.EventMessage eventMessage = new ProductStatusChangeEvent.EventMessage();
		eventMessage.setProductId(product.getProductId());
		eventMessage.setAssortmentListType(product.getAssortmentListType().value());
		eventMessage.setStatus(product.getStatus());
		eventMessage.setLastUpdatedSource(product.getLastUpdatedSource());
		List<ProductStatusChangeEvent.Version> versions = product.getVersion().stream().map(version -> createVersion(version)).collect(Collectors.toList());

		eventMessage.setVersion(versions);

		List<ProductStatusChangeEvent.EventMessage> eventMessages = new ArrayList<>();
		eventMessages.add(eventMessage);

		productStatusChangeEvent.setEventMessages(eventMessages);

		productStatusChangeEvent.setEventUrl(generateUri(product));

		return productStatusChangeEvent;
	}

	private String generateUri(final Product product) {
		final String apiKey = baseUrl + PATH_TO_RESOURCE + product.getProductId();
		return apiKey;
	}


	private ProductStatusChangeEvent.Version createVersion(Version version) {
		ProductStatusChangeEvent.Version versionInfo = new ProductStatusChangeEvent.Version();
		versionInfo.setBarcodes(version.getBarcodes());
		versionInfo.setVersion(version.getVersion());
		return versionInfo;
	}
}
