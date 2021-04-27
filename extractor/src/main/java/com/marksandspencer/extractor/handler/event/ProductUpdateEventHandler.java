package com.marksandspencer.extractor.handler.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.domain.event.EventEnums;
import com.marksandspencer.extractor.domain.event.EventTypeEnum;
import com.marksandspencer.extractor.domain.event.ProductCloudEventType;
import com.marksandspencer.extractor.domain.event.ProductChange;
import com.marksandspencer.extractor.domain.event.ProductChangeEventData;
import com.marksandspencer.extractor.domain.event.ProductAttributeChangeEventData;
import com.marksandspencer.extractor.domain.event.ProductChange.Customs;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.ProductEnums;
import com.marksandspencer.helper.product.Utils;
import com.marksandspencer.kafkaeventhub.domain.enums.ChangeTypeEnums;
import com.marksandspencer.kafkaeventhub.domain.enums.CloudEventSpecVersion;
import com.marksandspencer.kafkaeventhub.domain.enums.DataContentType;
import com.marksandspencer.kafkaeventhub.domain.event.CloudEvent;
import com.marksandspencer.kafkaeventhub.domain.event.EventMetaData;
import com.marksandspencer.kafkaeventhub.domain.event.EventTrigger;
import com.marksandspencer.kafkaeventhub.domain.eventintegrity.EventHistory;
import com.marksandspencer.kafkaeventhub.handler.KafkaEventHubService;
import com.marksandspencer.kafkaeventhub.kafka.KafkaCloudEventSender;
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

    @Value("${kafkaeventhub.bomsEvents}")
    private boolean sendBomsEvents;

    @Value("${kafkaeventhub.changeEvents}")
    private boolean sendIntlEvents;

    @Value("${kafkaeventhub.attributeChangeUpdateEvents}")
    private boolean sendAttributeChangeEvents;

    @Value("${kafkaeventhub.cloudevent.kafka.bomsEventTopic}")
    private String bomsEventTopic;

    @Value("${kafkaeventhub.cloudevent.kafka.changeEventTopic}")
    private String changeEventTopic;

    private final KafkaEventIntegrityService eventIntegrityService;

    private final KafkaEventHubService kafkaEventHubService;

    private final KafkaCloudEventService kafkaCloudEventService;

    private final KafkaCloudEventSender kafkaCloudEventSender;


    public ProductUpdateEventHandler(@Value("${kafka.handler.baseProductUrl}") String baseUri,
                                     @Autowired KafkaEventIntegrityService eventIntegrityService,
                                     @Autowired KafkaEventHubService kafkaEventHubService,
                                     @Autowired KafkaCloudEventService kafkaCloudEventService,
                                     @Autowired KafkaCloudEventSender kafkaCloudEventSender
                                     ) {
        cloudEventSoureUri = URI.create(URI_PART_FOR_CLOUD_EVENT_SOURCE);
        eventUriPart = baseUri + URI_PART_FOR_CLOUD_EVENT_SUBJECT;
        this.eventIntegrityService = eventIntegrityService;
        this.kafkaEventHubService = kafkaEventHubService;
        this.kafkaCloudEventService = kafkaCloudEventService;
        this.kafkaCloudEventSender = kafkaCloudEventSender;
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

    public void processEvent(final Product product, final Product existingProduct) {
        ObjectMapper oMapper = new ObjectMapper();
        List<String> changedFields = new ArrayList<>();
        if (sendBomsEvents || sendIntlEvents) {
            Map<String, Object> existingProductFlatten = Utils.flatten(oMapper.convertValue(existingProduct, Map.class));
            Map<String, Object> productFlatten = Utils.flatten(oMapper.convertValue(product, Map.class));
            final Javers javers = JaversBuilder.javers().build();
            final Diff diff = javers.compare(existingProductFlatten, productFlatten);
            for (Change change : diff.getChanges()) {
                final MapChange mapChange = (MapChange) change;
                for (EntryChange entryChange : mapChange.getEntryChanges()) {
                    if (entryChange.getKey().toString().startsWith("/boms/")) {
                        changedFields.add("boms");
                    } else if (entryChange.getKey().toString().startsWith("/status")) {
                        changedFields.add("status");
                    } else if (entryChange.getKey().toString().startsWith("/customs/commodityCode")) {
                        changedFields.add("customs/commodityCode");
                    } else if (entryChange.getKey().toString().startsWith("/version/")) {
                        changedFields.add("version");
                    } else if (entryChange.getKey().toString().startsWith("/suppliers/")) {
                        changedFields.add("suppliers");
                    }
                }
            }

            if (sendBomsEvents && changedFields.contains("boms")) {
                CloudEvent cloudEvent = buildBomsChangeCloudEvent(product, existingProduct, ProductCloudEventType.getForAttibuteName(CHANGE));
                this.kafkaCloudEventService.emitCloudEvent(cloudEvent, false);
                logger.info("Emitted boms change event with id {}", cloudEvent.getCloudEventId());
                changedFields.remove("boms");
            }
            if (sendIntlEvents && !changedFields.isEmpty()) {
                CloudEvent cloudEvent = buildProductChangeCloudEvent(product, existingProduct, ProductCloudEventType.getForAttibuteName(CHANGE), changedFields);
                this.kafkaCloudEventService.emitCloudEvent(cloudEvent, false);
                logger.info("Emitted product change event with id {}", cloudEvent.getCloudEventId());
            }
        }
    }

    public void processEventForNewProduct(final Product product) {
        if (product.getBoms() != null) {
            CloudEvent cloudEvent = buildBomsChangeCloudEvent(product, null, ProductCloudEventType.getForAttibuteName(CHANGE));
            this.kafkaCloudEventService.emitCloudEvent(cloudEvent, false);
            logger.info("Emitted boms change event with id {}", cloudEvent.getCloudEventId());
        }

        List<String> changedFields = new ArrayList<>();
        changedFields.add("status");
        if (product.getCustoms() != null) {
            changedFields.add("customs/commodityCode");
        }
        if (product.getVersion() != null) {
            changedFields.add("version");
        }
        if (product.getSuppliers() != null) {
            changedFields.add("suppliers");
        }
        CloudEvent cloudEvent = buildProductChangeCloudEvent(product, null, ProductCloudEventType.getForAttibuteName(CHANGE), changedFields);
        this.kafkaCloudEventService.emitCloudEvent(cloudEvent, false);
        logger.info("Emitted product change event with id {}", cloudEvent.getCloudEventId());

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

    private CloudEvent buildBomsChangeCloudEvent(Product product, Product existingProduct, ProductCloudEventType cloudEventType) {
        ObjectMapper oMapper = new ObjectMapper();
        ProductChange newValue = new ProductChange();
        ProductChange oldValue = new ProductChange();
        List<String> changedFields = new ArrayList<>();
        List<ProductChangeEventData.Change> changes = new ArrayList<>();

        CloudEvent cloudEvent = new CloudEvent(CloudEventSpecVersion.VERSION_1,
                UUID.randomUUID().toString(), cloudEventSoureUri, cloudEventType.getType());
        cloudEvent.setSubject(URI_PART_FOR_CLOUD_EVENT_SUBJECT + product.getProductId());
        cloudEvent.setTime(OffsetDateTime.now());
        cloudEvent.setDataContentType(DataContentType.APPLICATION_JSON_TYPE);
        kafkaCloudEventSender.setTopic(bomsEventTopic);
        ProductChangeEventData productChangeEventData = new ProductChangeEventData(
                product.getProductId(), product.getAssortmentListType());

        changedFields.add("boms");
        productChangeEventData.setChangedfield(changedFields);
        ProductChangeEventData.Change change = new ProductChangeEventData.Change();
        change.setHref("#/boms");
        if (existingProduct != null) {
            oldValue.setBoms(existingProduct.getBoms());
            change.setOldValue(Utils.flatten(oMapper.convertValue(oldValue, Map.class)).toString());
        } else {
            change.setOldValue(null);
        }
        newValue.setBoms(product.getBoms());
        change.setNewValue(Utils.flatten(oMapper.convertValue(newValue, Map.class)).toString());
        changes.add(change);
        productChangeEventData.setChanges(changes);
        cloudEvent.setData(productChangeEventData);
        return cloudEvent;
    }

    private CloudEvent buildProductChangeCloudEvent(Product product, Product existingProduct, ProductCloudEventType cloudEventType, List<String> changedFields) {
        ObjectMapper oMapper = new ObjectMapper();
        List<ProductChangeEventData.Change> changes = new ArrayList<>();
        CloudEvent cloudEvent = new CloudEvent(CloudEventSpecVersion.VERSION_1,
                UUID.randomUUID().toString(), cloudEventSoureUri, cloudEventType.getType());
        cloudEvent.setSubject(URI_PART_FOR_CLOUD_EVENT_SUBJECT + product.getProductId());
        cloudEvent.setTime(OffsetDateTime.now());
        cloudEvent.setDataContentType(DataContentType.APPLICATION_JSON_TYPE);
        kafkaCloudEventSender.setTopic(changeEventTopic);
        ProductChangeEventData productChangeEventData = new ProductChangeEventData(
                product.getProductId(), product.getAssortmentListType());
        productChangeEventData.setChangedfield(changedFields);

        for (String changeField : changedFields) {
            ProductChangeEventData.Change change = new ProductChangeEventData.Change();
            ProductChange newValue = new ProductChange();
            ProductChange oldValue = new ProductChange();
            change.setHref("#/" + changeField);
            if (changeField.equals("status")) {
                if (existingProduct != null) {
                    oldValue.setStatus(existingProduct.getStatus());
                    change.setOldValue(Utils.flatten(oMapper.convertValue(oldValue, Map.class)).toString());
                } else {
                    change.setOldValue(null);
                }
                newValue.setStatus(product.getStatus());
                change.setNewValue(Utils.flatten(oMapper.convertValue(newValue, Map.class)).toString());
                changes.add(change);
            } else if (changeField.equals("customs/commodityCode")) {
                Customs customs = new Customs();
                if (existingProduct != null && existingProduct.getCustoms() != null) {
                    customs.setCommodityCode(existingProduct.getCustoms().getCommodityCode());
                    oldValue.setCustoms(customs);
                    change.setOldValue(Utils.flatten(oMapper.convertValue(oldValue, Map.class)).toString());
                } else {
                    change.setOldValue(null);
                }
                if (product.getCustoms() != null) {
                    customs.setCommodityCode(product.getCustoms().getCommodityCode());
                    newValue.setCustoms(customs);
                    change.setNewValue(Utils.flatten(oMapper.convertValue(newValue, Map.class)).toString());
                } else {
                    change.setNewValue(null);
                }
                changes.add(change);
            } else if (changeField.equals("version")) {
                if (existingProduct != null) {
                    oldValue.setVersion(existingProduct.getVersion());
                    change.setOldValue(Utils.flatten(oMapper.convertValue(oldValue, Map.class)).toString());
                } else {
                    change.setOldValue(null);
                }
                newValue.setVersion(product.getVersion());
                change.setNewValue(Utils.flatten(oMapper.convertValue(newValue, Map.class)).toString());
                changes.add(change);
            } else if (changeField.equals("suppliers")) {
                if (existingProduct != null) {
                    oldValue.setSuppliers(existingProduct.getSuppliers());
                    change.setOldValue(Utils.flatten(oMapper.convertValue(oldValue, Map.class)).toString());
                } else {
                    change.setOldValue(null);
                }
                newValue.setSuppliers(product.getSuppliers());
                change.setNewValue(Utils.flatten(oMapper.convertValue(newValue, Map.class)).toString());
                changes.add(change);
            }
        }
        productChangeEventData.setChanges(changes);
        cloudEvent.setData(productChangeEventData);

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
