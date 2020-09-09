package com.marksandspencer.extractor.handler.event;

import com.marksandspencer.extractor.domain.event.EventEnums;
import com.marksandspencer.extractor.domain.event.EventTypeEnum;
import com.marksandspencer.extractor.domain.event.ProductCloudEventType;
import com.marksandspencer.extractor.domain.event.ProductAttributeChangeEventData;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.ProductEnums;
import com.marksandspencer.kafkaeventhub.domain.enums.ChangeTypeEnums;
import com.marksandspencer.kafkaeventhub.domain.enums.CloudEventSpecVersion;
import com.marksandspencer.kafkaeventhub.domain.enums.DataContentType;
import com.marksandspencer.kafkaeventhub.domain.event.CloudEvent;
import com.marksandspencer.kafkaeventhub.domain.event.EventMetaData;
import com.marksandspencer.kafkaeventhub.domain.event.EventTrigger;
import com.marksandspencer.kafkaeventhub.domain.eventintegrity.EventHistory;
import com.marksandspencer.kafkaeventhub.handler.KafkaEventHubService;
import com.marksandspencer.kafkaeventhub.service.KafkaCloudEventService;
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

import java.net.URI;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
public class ProductUpdateEventHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());


    private static final String PRODUCT_UPDATE_TRIGGER = "SAP Message";

    private static final String URI_PART_FOR_CLOUD_EVENT_SOURCE = "/api/products/v1";

    private static final String URI_PART_FOR_CLOUD_EVENT_SUBJECT = URI_PART_FOR_CLOUD_EVENT_SOURCE + "/id/";

    private static final String STATUS = "status";

    private final URI cloudEventSoureUri;

    private final String eventUriPart;

    @Value("#{'${events.trigger.attributes}'.split(',')}")
    private List<String> eventTriggerAttributes;


    @Value("${kafkaeventhub.sendEvents}")
    private boolean sendEvents;

    @Value("${kafkaeventhub.statusChangeUpdateEvents}")
    private boolean sendStatusChangeEvents;

    @Value("${kafkaeventhub.attributeChangeUpdateEvents}")
    private boolean sendAttributeChangeEvents;

    private final KafkaEventIntegrityService eventIntegrityService;

    private final KafkaEventHubService kafkaEventHubService;

    private final KafkaCloudEventService kafkaCloudEventService;


    public ProductUpdateEventHandler(@Value("${kafka.handler.baseProductUrl}") String baseUri,
                                     @Autowired KafkaEventIntegrityService eventIntegrityService,
                                     @Autowired KafkaEventHubService kafkaEventHubService,
                                     @Autowired KafkaCloudEventService kafkaCloudEventService) {
        cloudEventSoureUri = URI.create(baseUri + URI_PART_FOR_CLOUD_EVENT_SOURCE);
        eventUriPart = baseUri + URI_PART_FOR_CLOUD_EVENT_SUBJECT;
        this.eventIntegrityService = eventIntegrityService;
        this.kafkaEventHubService = kafkaEventHubService;
        this.kafkaCloudEventService = kafkaCloudEventService;
    }

    public void process(final Product product, final Product existingProduct) {
        if (sendStatusChangeEvents || sendAttributeChangeEvents) {
            Map<String, String> changedAttributesMap = extractChangedAttributes(product, existingProduct);
            if (changedAttributesMap.size() > 0) {
                if (sendStatusChangeEvents && changedAttributesMap.containsKey(STATUS)) {
                    Map<String, String> statusChangeMap = new HashMap<String, String>(1);
                    statusChangeMap.put(STATUS, changedAttributesMap.get(STATUS));
                    changedAttributesMap.remove(STATUS);
                    CloudEvent cloudEvent = buildCloudEvent(product, existingProduct, ProductCloudEventType.getForAttibuteName(STATUS));
                    this.kafkaCloudEventService.emitCloudEvent(cloudEvent, false);
                    logger.info("Emitted status change event with id {}", cloudEvent.getCloudEventId());
                    emitUpdateEvent(product, buildUpdateEvent(product, statusChangeMap));
                }
                if (changedAttributesMap.size() > 0 && sendAttributeChangeEvents) {
                    emitUpdateEvent(product, buildUpdateEvent(product, changedAttributesMap));
                }
            }
        }
    }

    private CloudEvent buildCloudEvent(Product product, Product existingProduct, ProductCloudEventType cloudEventType) {
        CloudEvent cloudEvent = new CloudEvent(CloudEventSpecVersion.VERSION_1,
                UUID.randomUUID().toString(), cloudEventSoureUri, cloudEventType.getType());
        cloudEvent.setSubject(URI_PART_FOR_CLOUD_EVENT_SUBJECT + existingProduct.getProductId());
        cloudEvent.setTime(OffsetDateTime.now());
        cloudEvent.setDataContentType(DataContentType.APPLICATION_JSON_TYPE);
        ProductAttributeChangeEventData productAttributeChangeEventData = new ProductAttributeChangeEventData(
                product.getProductId(), existingProduct.getAssortmentListType(),
                cloudEventType.getAttributeName(), EventTypeEnum.UPDATE);
        productAttributeChangeEventData.setOldvalue(existingProduct.getStatus());
        productAttributeChangeEventData.setNewvalue(product.getStatus());
        cloudEvent.setData(productAttributeChangeEventData);
        return cloudEvent;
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
        eventMetaData.setUrl(eventUriPart + product.getProductId());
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

    private Map<String, String> extractChangedAttributes(Product product, Product existingProduct) {
        final Map changedAttributes = new HashMap();
        final Diff diff = findDelta(product, existingProduct);
        for (Change change : diff.getChanges()) {
            if (change instanceof ValueChange) {
                final ValueChange valueChange = (ValueChange) change;
                if (eventTriggerAttributes.contains(valueChange.getPropertyName())) {
                    changedAttributes.put(valueChange.getPropertyName(), valueChange.getRight());
                }
            }
        }
        return changedAttributes;
    }
}
