package com.marksandspencer.extractor.handler.event;

import com.marksandspencer.domain.ChangeTypeEnums;
import com.marksandspencer.domain.EventMetaData;
import com.marksandspencer.domain.EventTrigger;
import com.marksandspencer.eventhub.service.EventHubService;
import com.marksandspencer.events.integrity.domain.EventHistory;
import com.marksandspencer.events.integrity.service.EventIntegrityService;
import com.marksandspencer.extractor.domain.event.EventEnums;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.ProductEnums;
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

	@Value("${eventhub.deleteEvents}")
	private boolean sendDeleteEvents;

	@Value("${kafka.handler.baseProductUrl}")
	private String baseUrl;

	@Autowired
	private EventHubService eventHubService;

	@Autowired
	private EventIntegrityService eventIntegrityService;

	public void process(final Product product, final Product existingProduct, final EventEnums eventType) {
        System.out.println("Existing article/product to be processed");

		Map<String, String> changedAttributesMap = new HashMap<>();
		if (sendDeleteEvents && existingProduct.getBarcodes() != null && existingProduct.getBarcodes().containsKey(ProductEnums.BarcodeType.UPC) && (product.getBarcodes() == null || !product.getBarcodes().containsKey(ProductEnums.BarcodeType.UPC))) {
			changedAttributesMap.put(UPC, existingProduct.getBarcodes().get(ProductEnums.BarcodeType.UPC));
            System.out.println("changedAttributesMap size" + changedAttributesMap.size());

            emitDeleteEvent(buildDeleteEvent(product, changedAttributesMap), eventType);
		}
	}

	public void process(final Product product, final EventEnums eventType) {
		System.out.println("Not existing article/product to be processed");

		Map<String,String> changedAttributesMap = new HashMap<>();
		if (sendDeleteEvents && (product.getBarcodes() == null || !product.getBarcodes().containsKey(ProductEnums.BarcodeType.UPC))) {
			//changedAttributesMap.put(UPC, ProductEnums.BarcodeType.UPC.toString());
            System.out.println("changedAttributesMap size" + changedAttributesMap.size());
			emitDeleteEvent(buildDeleteEvent(product, changedAttributesMap), eventType);
		}
	}

	public EventMetaData buildDeleteEvent(Product product, Map changedAttributes) {

		EventMetaData eventMetaData = new EventMetaData();

		EventTrigger eventTrigger = new EventTrigger();
		eventTrigger.setSourceTriggerID(product.getMessageId());
		eventTrigger.setTrigger(PRODUCT_DELETE_TRIGGER);
		eventTrigger.setTriggerTimestamp(String.valueOf(product.getLastUpdatedSource()));
		eventTrigger.setMessageOffset(Integer.parseInt(product.getOffset()));

		eventMetaData.setId(product.getProductId());
		eventMetaData.setChangedAttributes(changedAttributes);
		eventMetaData.setUrl(generateUri(product));
		eventMetaData.setEventTrigger(eventTrigger);
		System.out.println("eventMetadata...." + eventMetaData.getUrl());
        System.out.println("event trigger --getSourceTriggerID.." + eventMetaData.getEventTrigger().getSourceTriggerID());
        System.out.println("event trigger --getTrigger" + eventMetaData.getEventTrigger().getTrigger());
        System.out.println("event trigger --getTriggerTimestamp" + eventMetaData.getEventTrigger().getTriggerTimestamp());
        System.out.println("event trigger --getMessageOffset" + eventMetaData.getEventTrigger().getMessageOffset());
		System.out.println("eventMetaData.." + eventMetaData.getId() + "event details..." + eventMetaData.getChangedAttributes());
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
			eventHubService.sendEvent(eventMetaData, eventType, changeType);
			eventIntegrityService.updateEventHistory(eventMetaData, eventType, eventTypeHistory, changeType);
		} else {
			logger.info("Not sending event as it is a duplicate");
		}
	}

	private String generateUri(final Product product) {
		final String apiKey = baseUrl + pathToResource + version + pathToProduct + product.getProductId();
		return apiKey;
	}

	public void setEventHubService(EventHubService eventHubService) {
		this.eventHubService = eventHubService;
	}

	public void setEventIntegrityService(EventIntegrityService eventIntegrityService) {
		this.eventIntegrityService = eventIntegrityService;
	}
}
