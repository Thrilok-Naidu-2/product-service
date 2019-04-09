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
import org.javers.core.Javers;
import org.javers.core.JaversBuilder;
import org.javers.core.diff.Change;
import org.javers.core.diff.Diff;
import org.javers.core.diff.changetype.ValueChange;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class ProductUpdateEventHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());


    private static final String PRODUCT_UPDATE_TRIGGER = "SAP Message";

    private static final String pathToResource = "/api/products/";

    private static final String pathToProduct = "id/";

    private static final String version = "v1/";

    private static final String STATUS = "status";

    private static final String PRODUCT_CATEGORY = "productType";

    private static final List<String> EVENT_CHANGE_ATTRIBUTES = Arrays.asList(STATUS, PRODUCT_CATEGORY);   //TODO move to feature Toggle


    @Value("${kafkaeventhub.sendEvents}")
    private boolean sendEvents;

    @Value("${kafkaeventhub.statusChangeUpdateEvents}")
    private boolean sendStatusChangeEvents;

    @Value("${kafkaeventhub.attributeChangeUpdateEvents}")
    private boolean sendAttributeChangeEvents;

    @Value("${kafka.handler.baseProductUrl}")
    private String baseUrl;

    @Autowired
    private KafkaEventIntegrityService eventIntegrityService;

    @Autowired
    private KafkaEventHubService kafkaEventHubService;

    public void process(final Product product, final Product existingProduct) {
        if (sendStatusChangeEvents || sendAttributeChangeEvents) {
            Map<String, String> changedAttributesMap = getChangedAttributes(product, existingProduct);
            if (changedAttributesMap.size() > 0) {
                Map<String, String> statusChangeMap = new HashMap<String, String>(1);
                statusChangeMap.put(STATUS, changedAttributesMap.get(STATUS));
                changedAttributesMap.entrySet().removeIf(entry -> entry.getKey().equals(STATUS));

                if (statusChangeMap.containsKey(STATUS) && statusChangeMap.get(STATUS).equals("05") && sendStatusChangeEvents) {
                    emitUpdateEvent(product, buildUpdateEvent(product, statusChangeMap));
                    changedAttributesMap.remove(STATUS);
                }
                if (changedAttributesMap.size() > 0 && sendAttributeChangeEvents) {
                    emitUpdateEvent(product, buildUpdateEvent(product, changedAttributesMap));
                }
            }
        }
    }


    private Diff findDelta(final Product product, final Product existingProduct) {
        final Javers javers = JaversBuilder.javers().build();
        final Diff diff = javers.compare(existingProduct, product);
        return diff;
    }

    public EventMetaData buildUpdateEvent(Product product, Map changedAttributes) {


        //TODO - if changed attributes then create the ProductUpdateEvent - which now must become a more generic EventMetaData object from kafka-eventhub-framework

        EventMetaData eventMetaData = new EventMetaData();

        EventTrigger eventTrigger = new EventTrigger();
        eventTrigger.setSourceTriggerId(product.getMessageId());
        eventTrigger.setTrigger(PRODUCT_UPDATE_TRIGGER);
        eventTrigger.setTriggerTimestamp(String.valueOf(product.getLastUpdatedSource()));
        eventTrigger.setMessageOffset(Integer.parseInt(product.getOffset()));

        eventMetaData.setChangedAttributes(changedAttributes);
        eventMetaData.setId(product.getProductId());
        eventMetaData.setUrl(generateUri(product));
        eventMetaData.setEventTrigger(eventTrigger);

        return eventMetaData;

    }


    protected void emitUpdateEvent(Product product, final EventMetaData eventMetaData) {

        try {
            String eventType = EventEnums.NOT_DEFINED.value();
            if (product.getAssortmentListType().equals(ProductEnums.AssortmentListType.C_AND_H)) {
                eventType = EventEnums.PRODUCT_C_AND_H.value();
            } else if (product.getAssortmentListType().equals(ProductEnums.AssortmentListType.FOODS)) {
                eventType = EventEnums.PRODUCT_FOODS.value();
            }
            emitEventIfMostRecent(eventMetaData, eventType, ChangeTypeEnums.UPDATE);

        } catch (Exception e) {
            logger.error("Error Thrown in Event Hub " + e.getMessage());
        }

    }

    private void emitEventIfMostRecent(final EventMetaData eventMetaData, final String eventType, final ChangeTypeEnums changeType) throws Exception {
        final EventHistory eventTypeHistory = eventIntegrityService.getEventHistory(eventType);
        if (eventIntegrityService.isEventToSend(eventMetaData, changeType, eventTypeHistory)) {
            kafkaEventHubService.sendEvent(eventMetaData, eventType, changeType);
            eventIntegrityService.updateEventHistory(eventMetaData, eventType, eventTypeHistory, changeType);
        } else {
            logger.info("Not sending event as it is a duplicate");
        }
    }

    private Map<String, String> getChangedAttributes(Product product, Product existingProduct) {
        final Map changedAttributes = new HashMap();
        final Diff diff = findDelta(product, existingProduct);
        for (Change change : diff.getChanges()) {
            if (change instanceof ValueChange) {
                final ValueChange valueChange = (ValueChange) change;
                if (EVENT_CHANGE_ATTRIBUTES.contains(valueChange.getPropertyName())) {
                    changedAttributes.put(valueChange.getPropertyName(), valueChange.getRight());
                }
            }
        }
        return changedAttributes;
    }


    private String generateUri(final Product product) {
        final String apiKey = baseUrl + pathToResource + version + pathToProduct + product.getProductId();
        return apiKey;
    }


    public void setKafkaEventHubService(KafkaEventHubService kafkaEventHubService) {
        this.kafkaEventHubService = kafkaEventHubService;
    }

    public void setEventIntegrityService(KafkaEventIntegrityService eventIntegrityService) {
        this.eventIntegrityService = eventIntegrityService;
    }
}
