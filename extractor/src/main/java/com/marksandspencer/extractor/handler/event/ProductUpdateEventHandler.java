package com.marksandspencer.extractor.handler.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.domain.event.EventEnums;
import com.marksandspencer.extractor.domain.event.EventTypeEnum;
import com.marksandspencer.extractor.domain.event.ProductCloudEventType;
import com.marksandspencer.extractor.domain.event.ProductChange;
import com.marksandspencer.extractor.domain.event.ProductChangeEventData;
import com.marksandspencer.extractor.domain.event.ProductAttributeChangeEventData;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.ProductEnums;
import com.marksandspencer.extractor.domain.persistence.ProductEnums.ChangedField;
import com.marksandspencer.helper.product.Utils;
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
import org.javers.core.diff.changetype.map.EntryChange;
import org.javers.core.diff.changetype.map.MapChange;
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
import java.util.ArrayList;
import java.util.stream.Collectors;

@Component
public class ProductUpdateEventHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());


    private static final String PRODUCT_UPDATE_TRIGGER = "SAP Message";

    private static final String URI_PART_FOR_CLOUD_EVENT_SOURCE = "/api/products/v1";

    private static final String URI_PART_FOR_CLOUD_EVENT_SUBJECT = URI_PART_FOR_CLOUD_EVENT_SOURCE + "/id/";

    private static final String STATUS = "status";

    private static final String CHANGE = "change";

    private final URI cloudEventSoureUri;

    private final String eventUriPart;

    @Value("#{'${events.trigger.attributes}'.split(',')}")
    private List<String> eventTriggerAttributes;


    @Value("${kafkaeventhub.sendEvents}")
    private boolean sendEvents;

    @Value("${kafkaeventhub.statusChangeUpdateEvents}")
    private boolean sendStatusChangeEvents;

    @Value("${kafkaeventhub.bomsChangeEvents}")
    private boolean sendBomsChangeEvents;

    @Value("${kafkaeventhub.productChangeEvents}")
    private boolean sendProductChangeEvents;

    @Value("${kafkaeventhub.attributeChangeUpdateEvents}")
    private boolean sendAttributeChangeEvents;

    @Value("${kafkaeventhub.cloudevent.kafka.topic}")
    private String statusChangeEventTopic;

    @Value("${kafkaeventhub.cloudevent.kafka.bomsEventTopic}")
    private String bomsEventTopic;

    @Value("${kafkaeventhub.cloudevent.kafka.changeEventTopic}")
    private String changeEventTopic;

    @Value("${schemaRef.bomsSchema}")
    private String bomsSchema;

    @Value("${schemaRef.productSchema}")
    private String productSchema;

    private final KafkaEventIntegrityService eventIntegrityService;

    private final KafkaEventHubService kafkaEventHubService;

    private final KafkaCloudEventService kafkaCloudEventService;


    public ProductUpdateEventHandler(@Value("${kafka.handler.baseProductUrl}") String baseUri,
                                     @Autowired KafkaEventIntegrityService eventIntegrityService,
                                     @Autowired KafkaEventHubService kafkaEventHubService,
                                     @Autowired KafkaCloudEventService kafkaCloudEventService) {
        cloudEventSoureUri = URI.create(URI_PART_FOR_CLOUD_EVENT_SOURCE);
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
                    this.kafkaCloudEventService.emitCloudEvent(cloudEvent, statusChangeEventTopic, false);
                    logger.info("Emitted status change event with id {}", cloudEvent.getCloudEventId());
                    emitUpdateEvent(product, buildUpdateEvent(product, statusChangeMap));
                }
                if (changedAttributesMap.size() > 0 && sendAttributeChangeEvents) {
                    emitUpdateEvent(product, buildUpdateEvent(product, changedAttributesMap));
                }
            }
        }
    }

    public void processEvent(final Product product, final Product existingProduct) {
        if (sendBomsChangeEvents || sendProductChangeEvents) {
            List<ChangedField> changedFields = findChangedFields(product, existingProduct);

            if (sendBomsChangeEvents && changedFields.contains(ChangedField.BOMS)) {
                CloudEvent cloudEvent = buildBomsChangeCloudEvent(product, existingProduct, ProductCloudEventType.getForAttibuteName(CHANGE));
                this.kafkaCloudEventService.emitCloudEvent(cloudEvent, bomsEventTopic, false);
                logger.info("Emitted boms change event with id {}", cloudEvent.getCloudEventId());
                changedFields.remove(ChangedField.BOMS);
            }

            if (sendProductChangeEvents && !changedFields.isEmpty()) {
                CloudEvent cloudEvent = buildProductChangeCloudEvent(product, existingProduct, ProductCloudEventType.getForAttibuteName(CHANGE), changedFields);
                this.kafkaCloudEventService.emitCloudEvent(cloudEvent, changeEventTopic, false);
                logger.info("Emitted product change event with id {}", cloudEvent.getCloudEventId());
            }
        }
    }

    public void processEventForNewProduct(final Product product) {
        if (sendBomsChangeEvents || sendProductChangeEvents) {
            if (sendBomsChangeEvents && product.getBoms() != null) {
                CloudEvent cloudEvent = buildBomsChangeCloudEvent(product, null, ProductCloudEventType.getForAttibuteName(CHANGE));
                this.kafkaCloudEventService.emitCloudEvent(cloudEvent, bomsEventTopic, false);
                logger.info("Emitted boms change event with id {}", cloudEvent.getCloudEventId());
            }

            if (sendProductChangeEvents) {
                List<ChangedField> changedFields = new ArrayList<>();
                changedFields.add(ChangedField.STATUS);
                if (product.getCustoms() != null) {
                    changedFields.add(ChangedField.COMMODITY_CODE);
                }
                if (product.getVersion() != null) {
                    changedFields.add(ChangedField.VERSION);
                }
                if (product.getSuppliers() != null) {
                    changedFields.add(ChangedField.SUPPLIERS);
                }
                CloudEvent cloudEvent = buildProductChangeCloudEvent(product, null, ProductCloudEventType.getForAttibuteName(CHANGE), changedFields);
                this.kafkaCloudEventService.emitCloudEvent(cloudEvent, changeEventTopic, false);
                logger.info("Emitted product change event with id {}", cloudEvent.getCloudEventId());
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

    public CloudEvent buildBomsChangeCloudEvent(Product product, Product existingProduct, ProductCloudEventType cloudEventType) {
        ObjectMapper oMapper = new ObjectMapper();
        ProductChange newValue = new ProductChange();
        ProductChange oldValue = new ProductChange();
        List<ChangedField> changedFields = new ArrayList<>();
        List<ProductChangeEventData.Change> changes = new ArrayList<>();

        CloudEvent cloudEvent = new CloudEvent(CloudEventSpecVersion.VERSION_1,
                UUID.randomUUID().toString(), cloudEventSoureUri, cloudEventType.getType());
        cloudEvent.setSubject(URI_PART_FOR_CLOUD_EVENT_SUBJECT + product.getProductId());
        cloudEvent.setTime(OffsetDateTime.now());
        cloudEvent.setDataContentType(DataContentType.APPLICATION_JSON_TYPE);
        ProductChangeEventData productChangeEventData = new ProductChangeEventData(
                product.getProductId(), product.getAssortmentListType(), bomsSchema);

        changedFields.add(ChangedField.BOMS);
        productChangeEventData.setChangedFields(changedFields);
        ProductChangeEventData.Change change = new ProductChangeEventData.Change();
        change.setHref("#/" + ChangedField.BOMS);
        if (existingProduct != null && existingProduct.getBoms() != null) {
            oldValue.setBoms(existingProduct.getBoms());
            change.setOldValue(Utils.flatten(oMapper.convertValue(oldValue, Map.class)).toString());
        } else {
            change.setOldValue(null);
        }

        if (product.getBoms() != null) {
            newValue.setBoms(product.getBoms());
            change.setNewValue(Utils.flatten(oMapper.convertValue(newValue, Map.class)).toString());
        } else {
            change.setNewValue(null);
        }
        changes.add(change);
        productChangeEventData.setChanges(changes);
        cloudEvent.setData(productChangeEventData);
        return cloudEvent;
    }

    public CloudEvent buildProductChangeCloudEvent(Product product, Product existingProduct, ProductCloudEventType cloudEventType, List<ChangedField> changedFields) {
        ObjectMapper oMapper = new ObjectMapper();
        List<ProductChangeEventData.Change> changes = new ArrayList<>();
        CloudEvent cloudEvent = new CloudEvent(CloudEventSpecVersion.VERSION_1,
                UUID.randomUUID().toString(), cloudEventSoureUri, cloudEventType.getType());
        cloudEvent.setSubject(URI_PART_FOR_CLOUD_EVENT_SUBJECT + product.getProductId());
        cloudEvent.setTime(OffsetDateTime.now());
        cloudEvent.setDataContentType(DataContentType.APPLICATION_JSON_TYPE);
        ProductChangeEventData productChangeEventData = new ProductChangeEventData(
                product.getProductId(), product.getAssortmentListType(), productSchema);
        productChangeEventData.setChangedFields(changedFields);

        for (ChangedField changeField : changedFields) {
            ProductChangeEventData.Change change = new ProductChangeEventData.Change();
            ProductChange newValue = new ProductChange();
            ProductChange oldValue = new ProductChange();
            change.setHref("#/" + changeField);
            if (changeField.equals(ChangedField.STATUS)) {
                if (existingProduct != null) {
                    change.setOldValue(existingProduct.getStatus());
                } else {
                    change.setOldValue(null);
                }
                change.setNewValue(product.getStatus());
                changes.add(change);
            } else if (changeField.equals(ChangedField.COMMODITY_CODE)) {
                if (existingProduct != null && existingProduct.getCustoms() != null) {
                    change.setOldValue(existingProduct.getCustoms().getCommodityCode());
                } else {
                    change.setOldValue(null);
                }

                if (product.getCustoms() != null) {
                    change.setNewValue(product.getCustoms().getCommodityCode());
                } else {
                    change.setNewValue(null);
                }
                changes.add(change);
            } else if (changeField.equals(ChangedField.VERSION)) {
                if (existingProduct != null && existingProduct.getVersion() != null) {
                    oldValue.setVersion(existingProduct.getVersion());
                    change.setOldValue(Utils.flatten(oMapper.convertValue(oldValue, Map.class)).toString());
                } else {
                    change.setOldValue(null);
                }

                if (product.getVersion() != null) {
                    newValue.setVersion(product.getVersion());
                    change.setNewValue(Utils.flatten(oMapper.convertValue(newValue, Map.class)).toString());
                } else {
                    change.setNewValue(null);
                }
                changes.add(change);
            } else if (changeField.equals(ChangedField.SUPPLIERS)) {
                if (existingProduct != null && existingProduct.getSuppliers() != null) {
                    oldValue.setSuppliers(existingProduct.getSuppliers());
                    change.setOldValue(Utils.flatten(oMapper.convertValue(oldValue, Map.class)).toString());
                } else {
                    change.setOldValue(null);
                }

                if (product.getSuppliers() != null) {
                    newValue.setSuppliers(product.getSuppliers());
                    change.setNewValue(Utils.flatten(oMapper.convertValue(newValue, Map.class)).toString());
                } else {
                    change.setNewValue(null);
                }
                changes.add(change);
            }
        }
        productChangeEventData.setChanges(changes);
        cloudEvent.setData(productChangeEventData);

        return cloudEvent;
    }

    public List<ChangedField> findChangedFields(final Product product, final Product existingProduct) {
        ObjectMapper oMapper = new ObjectMapper();
        List<ChangedField> changedFields = new ArrayList<>();
        Map<String, Object> existingProductFlatten = Utils.flatten(oMapper.convertValue(existingProduct, Map.class));
        Map<String, Object> productFlatten = Utils.flatten(oMapper.convertValue(product, Map.class));
        final Javers javers = JaversBuilder.javers().build();
        final Diff diff = javers.compare(existingProductFlatten, productFlatten);
        for (Change change : diff.getChanges()) {
            final MapChange mapChange = (MapChange) change;
            for (EntryChange entryChange : mapChange.getEntryChanges()) {
                if (sendBomsChangeEvents && entryChange.getKey().toString().startsWith("/boms/")) {
                    changedFields.add(ChangedField.BOMS);
                } else if (entryChange.getKey().toString().startsWith("/status")) {
                    changedFields.add(ChangedField.STATUS);
                } else if (entryChange.getKey().toString().startsWith("/customs/commodityCode")) {
                    changedFields.add(ChangedField.COMMODITY_CODE);
                } else if (entryChange.getKey().toString().startsWith("/version/")) {
                    changedFields.add(ChangedField.VERSION);
                } else if (entryChange.getKey().toString().startsWith("/suppliers/")) {
                    changedFields.add(ChangedField.SUPPLIERS);
                }
            }
        }
        List<ChangedField> changedFieldsList = changedFields.stream().distinct().collect(Collectors.toList());
        return changedFieldsList;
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

    public void setSendBomsChangeEvents(boolean sendBomsChangeEvents) {
        this.sendBomsChangeEvents = sendBomsChangeEvents;
    }

    public void setSendProductChangeEvents(boolean sendProductChangeEvents) {
        this.sendProductChangeEvents = sendProductChangeEvents;
    }

    public void setSendStatusChangeEvents(boolean sendStatusChangeEvents) {
        this.sendStatusChangeEvents = sendStatusChangeEvents;
    }
}
