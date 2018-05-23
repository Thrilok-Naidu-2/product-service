package com.marksandspencer.extractor.handler;

import com.marksandspencer.common.service.ChangeTypeEnums;
import com.marksandspencer.common.service.EventEnums;
import com.marksandspencer.common.service.EventTrigger;
import com.marksandspencer.common.service.EventMetaData;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.common.service.EventHubService;
import com.marksandspencer.extractor.domain.persistence.ProductEnums;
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
public class ProductEventHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());


    private static final String PRODUCT_UPDATE_TRIGGER = "SAP Message";

    private static final String pathToResource = "/api/products/";

    private static final String pathToProduct = "id/";

    private static final String version = "v1/";

    private static final String STATUS = "status";

    private static final String PRODUCT_CATEGORY = "productType";

    private static final List<String> EVENT_CHANGE_ATTRIBUTES = Arrays.asList(STATUS, PRODUCT_CATEGORY);   //TODO move to feature Toggle


    @Value("${eventhub.sendEvents}")
    private boolean sendEvents;

    @Value("${eventhub.statusChangeUpdateEvents}")
    private boolean sendStatusChangeEvents;

    @Value("${eventhub.attributeChangeUpdateEvents}")
    private boolean sendAttributeChangeEvents;

    @Value("${kafka.handler.baseProductUrl}")
    private String baseUrl;

    @Autowired
    private EventHubService eventHubService;

    public void process(final Product product, final Product existingProduct) {
        if (sendStatusChangeEvents || sendAttributeChangeEvents) {
            Map<String, String> changedAttributesMap = getChangedAttributes(product, existingProduct);
            if (changedAttributesMap.size() > 0) {
                Map<String, String> statusChangeMap = new HashMap<String, String>(1);
                statusChangeMap.put(STATUS, changedAttributesMap.get(STATUS));
                changedAttributesMap.entrySet().removeIf(entry -> entry.getKey().equals(STATUS));

                // TODO - we need to have a feature toggle to decide what events to fire to replace below logic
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

    protected EventMetaData buildUpdateEvent(Product product, Map changedAttributes) {


        //TODO - if changed attributes then create the ProductUpdateEvent - which now must become a more generic EventMetaData object from eventhub-framework

        EventMetaData eventMetaData = new EventMetaData();

        EventTrigger eventTrigger = new EventTrigger();
        eventTrigger.setSourceTriggerID(product.getMessageId());
        eventTrigger.setTrigger(PRODUCT_UPDATE_TRIGGER);
        eventTrigger.setTriggerTimestamp(String.valueOf(product.getLastUpdatedSource()));


        eventMetaData.setChangedAttributes(changedAttributes);
        eventMetaData.setId(product.getProductId());
        eventMetaData.setUrl(generateUri(product));
        eventMetaData.setEventTrigger(eventTrigger);

        return eventMetaData;

    }



    protected void emitUpdateEvent(Product product, final EventMetaData eventMetaData) {

        //TODO put logic in here to check switches for events. check update attributes and check status change update. so may trigger 2 events!
        try {
            String eventType = EventEnums.NOT_DEFINED.value();
            if (product.getAssortmentListType().equals(ProductEnums.AssortmentListType.C_AND_H)) {
                eventType = EventEnums.PRODUCT_C_AND_H.value();
            } else if (product.getAssortmentListType().equals(ProductEnums.AssortmentListType.FOODS)) {
                eventType = EventEnums.PRODUCT_FOODS.value();
            }
            eventHubService.sendEvent(eventMetaData, eventType, ChangeTypeEnums.UPDATE);

        } catch (Exception e) {
            logger.error("Error Thrown in Event Hub " + e.getMessage());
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


    public void setEventHubService(EventHubService eventHubService) {
        this.eventHubService = eventHubService;
    }



}
