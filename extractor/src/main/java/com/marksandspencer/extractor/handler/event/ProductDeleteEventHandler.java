package com.marksandspencer.extractor.handler.event;

import com.marksandspencer.extractor.domain.event.EventEnums;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.ProductEnums;
import com.marksandspencer.kafkaeventhub.domain.enums.ChangeTypeEnums;
import com.marksandspencer.kafkaeventhub.domain.event.EventMetaData;
import com.marksandspencer.kafkaeventhub.domain.event.EventTrigger;
import com.marksandspencer.kafkaeventhub.domain.eventintegrity.EventHistory;
import com.marksandspencer.kafkaeventhub.handler.KafkaEventHubService;
import com.marksandspencer.kafkaeventhub.service.KafkaEventIntegrityService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class ProductDeleteEventHandler {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private static final String PRODUCT_DELETE_TRIGGER = "SAP Message";

	private static final String UPC = "UPC";

	private static final String pathToResource = "/api/products/";

	private static final String pathToProduct = "id/";

	private static final String version = "v1/";

	@Value("${kafkaeventhub.deleteEvents}")
	private boolean sendDeleteEvents;

	@Value("${kafka.handler.baseProductUrl}")
	private String baseUrl;

	@Autowired
	private KafkaEventHubService kafkaEventHubService;

	@Autowired
	private KafkaEventIntegrityService eventIntegrityService;

	public void process(final Product product, final Product existingProduct, final EventEnums eventType) {

		Map<String, String> changedAttributesMap = new HashMap<>();
		if (sendDeleteEvents && existingProduct.getBarcodes() != null && existingProduct.getBarcodes().containsKey(ProductEnums.BarcodeType.UPC) && (product.getBarcodes() == null || !product.getBarcodes().containsKey(ProductEnums.BarcodeType.UPC))) {
			changedAttributesMap.put(UPC, existingProduct.getBarcodes().get(ProductEnums.BarcodeType.UPC));
			emitDeleteEvent(buildDeleteEvent(product, changedAttributesMap), eventType);
		}
	}

	public void process(final Product product, final EventEnums eventType) {

		Map<String, String> changedAttributesMap = new HashMap<>();
       	if (sendDeleteEvents) {
			emitDeleteEvent(buildDeleteEvent(product, changedAttributesMap), eventType);
		}
	}

	public EventMetaData buildDeleteEvent(Product product, Map changedAttributes) {

		EventMetaData eventMetaData = new EventMetaData();

		EventTrigger eventTrigger = new EventTrigger();
		eventTrigger.setSourceTriggerId(product.getMessageId());
		eventTrigger.setTrigger(PRODUCT_DELETE_TRIGGER);
		eventTrigger.setTriggerTimestamp(String.valueOf(product.getLastUpdatedSource()));
		eventTrigger.setMessageOffset(Integer.parseInt(product.getOffset()));

		eventMetaData.setId(product.getProductId());
		if (!changedAttributes.isEmpty()) {
			eventMetaData.setChangedAttributes(changedAttributes);
		}
		eventMetaData.setUrl(generateUri(product));
		eventMetaData.setEventTrigger(eventTrigger);
		return eventMetaData;
	}

	protected void emitDeleteEvent(final EventMetaData eventMetaData, EventEnums eventType) {

		try {
			emitEventIfMostRecent(eventMetaData, eventType.value(), ChangeTypeEnums.DELETE);
		} catch (Exception e) {
			logger.error("Error Thrown in Event Hub " + e.getMessage());
		}
	}

	private void emitEventIfMostRecent(final EventMetaData eventMetaData, final String eventType, final ChangeTypeEnums changeType) throws Exception {
		final EventHistory eventTypeHistory = eventIntegrityService.getEventHistory(eventType);
		if (eventIntegrityService.isEventToSend(eventMetaData, changeType, eventTypeHistory)) {
			kafkaEventHubService.sendEvent(eventMetaData, eventType, changeType);
			logger.info("ProductDeleted event has been emitted to event hub successfully");
			eventIntegrityService.updateEventHistory(eventMetaData, eventType, eventTypeHistory, changeType);
		} else {
			logger.info("Not sending event as it is a duplicate");
		}
	}

	private String generateUri(final Product product) {
		final String apiKey = baseUrl + pathToResource + version + pathToProduct + product.getProductId();
		return apiKey;
	}

	public KafkaEventHubService getKafkaEventHubService() {
		return kafkaEventHubService;
	}

	public void setKafkaEventHubService(KafkaEventHubService kafkaEventHubService) {
		this.kafkaEventHubService = kafkaEventHubService;
	}

	public KafkaEventIntegrityService getEventIntegrityService() {
		return eventIntegrityService;
	}

	public void setEventIntegrityService(KafkaEventIntegrityService eventIntegrityService) {
		this.eventIntegrityService = eventIntegrityService;
	}
}
