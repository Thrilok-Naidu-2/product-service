package com.marksandspencer.extractor.handler.event;

import com.marksandspencer.common.service.ChangeTypeEnums;
import com.marksandspencer.extractor.domain.event.Event;
import com.marksandspencer.extractor.domain.event.EventEnums;
import com.marksandspencer.extractor.domain.event.ProductLiveEvent;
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
public class ProductLiveEventHandler {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Value("${kafka.handler.baseProductUrl}")
	private String baseUrl;

	@Value("${kafka.productLiveEvent.enabled}")
	private boolean sendProductLiveEvent;

	private static final String EVENT_NAME = "ProductLive";

	private final KafkaMessageSender kafkaMessageSender;

	private static final String PATH_TO_RESOURCE = "/api/products/v1/details/id/";
	
	@Autowired
	public ProductLiveEventHandler(final KafkaMessageSender kafkaMessageSender) {
		this.kafkaMessageSender = kafkaMessageSender;
	}

	public void process(final Product product, final Product existingProduct) {
		if (shouldEmitProductliveEvent(product, existingProduct)) {
			final Event productLiveEvent = buildEvent(product);
			try {
				logger.info("Sending ProductLive Event to Kafka :" + productLiveEvent.toString());
				kafkaMessageSender.sendMessage(productLiveEvent);
			} catch (Exception e) {
				throw new EventMessageHandlerException("Error occurred while sending ProductLive Event", e);
			}
		}
	}

	private boolean shouldEmitProductliveEvent(final Product product, final Product existingProduct) {
		return sendProductLiveEvent && isProductLiveForFirstTime(product, existingProduct);
	}

	private boolean isProductLiveForFirstTime(final Product product, final Product existingProduct) {
		return product.getStatus().equals("05") && (existingProduct == null || !existingProduct.getStatus().equals("05"));
	}

	public ProductLiveEvent buildEvent(Product product) {
		ProductLiveEvent productLiveEvent = new ProductLiveEvent();
		UUID eventId = UUID.randomUUID();
		productLiveEvent.setEventId(eventId.toString());
		productLiveEvent.setEventName(EventEnums.PRODUCT_LIVE_EVENT.value());
		productLiveEvent.setEventType(ChangeTypeEnums.UPDATE.value());
		productLiveEvent.setEventTime(Instant.now());

		ProductLiveEvent.EventMessage eventMessage = new ProductLiveEvent.EventMessage();
		eventMessage.setProductId(product.getProductId());
		eventMessage.setAssortmentListType(product.getAssortmentListType().value());
		eventMessage.setStatus(product.getStatus());
		eventMessage.setLastUpdatedSource(product.getLastUpdatedSource());
		List<ProductLiveEvent.Version> versions = product.getVersion().stream().map(version -> createVersion(version)).collect(Collectors.toList());

		eventMessage.setVersion(versions);

		List<ProductLiveEvent.EventMessage> eventMessages = new ArrayList<>();
		eventMessages.add(eventMessage);

		productLiveEvent.setEventMessages(eventMessages);

		productLiveEvent.setEventUrl(generateUri(product));

		return productLiveEvent;
	}

	private String generateUri(final Product product) {
		final String apiKey = baseUrl + PATH_TO_RESOURCE + product.getProductId();
		return apiKey;
	}


	private ProductLiveEvent.Version createVersion(Version version) {
		ProductLiveEvent.Version versionInfo = new ProductLiveEvent.Version();
		versionInfo.setBarcodes(version.getBarcodes());
		versionInfo.setVersion(version.getVersion());
		return versionInfo;
	}
}
