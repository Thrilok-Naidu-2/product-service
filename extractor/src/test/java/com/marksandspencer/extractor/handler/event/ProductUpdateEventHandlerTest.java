package com.marksandspencer.extractor.handler.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.domain.event.ChangeEventTrigger;
import com.marksandspencer.extractor.domain.event.ProductChange;
import com.marksandspencer.extractor.domain.event.ProductChangeEventData;
import com.marksandspencer.extractor.domain.event.ProductCloudEventType;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.factory.ProductFactory;
import com.marksandspencer.helper.product.Utils;
import com.marksandspencer.kafkaeventhub.domain.event.CloudEvent;
import com.marksandspencer.kafkaeventhub.domain.event.EventMetaData;
import com.marksandspencer.kafkaeventhub.handler.KafkaEventHubService;
import com.marksandspencer.kafkaeventhub.service.KafkaCloudEventService;
import com.marksandspencer.kafkaeventhub.service.KafkaEventIntegrityService;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.any;


public class ProductUpdateEventHandlerTest {

    private static final String EVENT_TRIGGER_ATTRIBUTES = "eventTriggerAttributes";

    private static final List<String> EVENT_TRIGGER_VALUES;

    private static final String URL = "product-service.dev.platform.mnscorp.net";

    private static final String STATUS = "status";

    private static final String STATUS_05 = "05";

    private static final String OFFSET = "50";

    private static final String DUMMY_PRODUCT_ID = "1234567";

    private static final String DUMMY_MESSAGE_ID = "afc74b2342d911e8a3cb00001a760314";


    private static final Product PRODUCT_UPDATED = ProductFactory.getProduct_001_Changed();

    private static final Product EXISTING_PRODUCT = ProductFactory.getExistingProduct();

    private static final Product PRODUCT = ProductFactory.getNewProduct();

    private static final Product PRODUCT_ORDER = ProductFactory.getProductWithDifferentOrder();

    private final KafkaEventHubService kafkaEventHubService = mock(KafkaEventHubService.class);

    private final KafkaEventIntegrityService eventIntegrityService = mock(KafkaEventIntegrityService.class);

    private final KafkaCloudEventService kafkaCloudEventService = mock(KafkaCloudEventService.class);

    private final ProductUpdateEventHandler productUpdateEventHandler = new ProductUpdateEventHandler(URL, eventIntegrityService, kafkaEventHubService, kafkaCloudEventService);

    static {
        EVENT_TRIGGER_VALUES = new ArrayList<String>(1);
        EVENT_TRIGGER_VALUES.add("status");
    }

    @Test
    public void testHandlerIfEventHasMandatoryAttributesWhenTheProductIsChanged() throws Exception {
        Map<String, String> changedAttributes = new HashMap();
        changedAttributes.put(STATUS, STATUS_05);
        ReflectionTestUtils.setField(productUpdateEventHandler, EVENT_TRIGGER_ATTRIBUTES, EVENT_TRIGGER_VALUES);
        final EventMetaData eventMetaData = productUpdateEventHandler.buildUpdateEvent(buildProduct(), changedAttributes);
        assertNotNull(eventMetaData.getId());
        assertNotNull(eventMetaData.getChangedAttributes());
        assertNotNull(eventMetaData.getUrl());
        assertNotNull(eventMetaData.getEventTrigger());

    }

    @Test
    public void testHandlerIfEventAttributesAreValidWhenTheProductIsChanged() throws Exception {
        Map<String, String> changedAttributes = new HashMap();
        changedAttributes.put(STATUS, STATUS_05);
        ReflectionTestUtils.setField(productUpdateEventHandler, EVENT_TRIGGER_ATTRIBUTES, EVENT_TRIGGER_VALUES);
        final EventMetaData eventMetaData = productUpdateEventHandler.buildUpdateEvent(PRODUCT_UPDATED, changedAttributes);

        assertTrue(eventMetaData.getChangedAttributes().size() == 1, "Changed Attributes map should have one entry");
        assertTrue(eventMetaData.getChangedAttributes().get("status").equals("05"), "EventTrigger should be SAP");
        assertEquals(eventMetaData.getEventTrigger().getSourceTriggerId(), PRODUCT_UPDATED.getMessageId());
        assertEquals(eventMetaData.getEventTrigger().getTriggerTimestamp().toString(), PRODUCT_UPDATED.getLastUpdatedSource().toString());
    }

    @Test
    public void shouldSendBomsChangeCloudEvent() throws Exception {
        productUpdateEventHandler.setSendBomsChangeEvents(true);
        productUpdateEventHandler.processEvent(PRODUCT, EXISTING_PRODUCT);

        verify(kafkaCloudEventService).emitCloudEvent(any(CloudEvent.class), any(), eq(false));
    }

    @Test
    public void shouldSendProductChangeCloudEvent() throws Exception {
        productUpdateEventHandler.setSendProductChangeEvents(true);
        productUpdateEventHandler.processEvent(PRODUCT, EXISTING_PRODUCT);

        verify(kafkaCloudEventService).emitCloudEvent(any(CloudEvent.class), any(), eq(false));
    }

    @Test
    public void testDataFieldsForBomsEvent() {
        ObjectMapper oMapper = new ObjectMapper();
        ProductChange newValue = new ProductChange();
        ProductChange oldValue = new ProductChange();

        productUpdateEventHandler.setSendBomsChangeEvents(true);
        CloudEvent cloudEvent = productUpdateEventHandler.buildBomsChangeCloudEvent(PRODUCT, EXISTING_PRODUCT, ProductCloudEventType.CHANGE_EVENT);

        ProductChangeEventData data = (ProductChangeEventData) cloudEvent.getData();
        assertEquals(data.getProductId(), PRODUCT.getProductId());
        assertEquals(data.getAssortmentListType(), PRODUCT.getAssortmentListType());
        assertTrue(data.getChangedFields().contains(ChangeEventTrigger.BOMS));
        assertEquals("#/boms", data.getChanges().get(0).getHref());
        oldValue.setBoms(EXISTING_PRODUCT.getBoms());
        assertEquals(Utils.flatten(oMapper.convertValue(oldValue, Map.class)).toString(), data.getChanges().get(0).getOldValue());
        newValue.setBoms(PRODUCT.getBoms());
        assertEquals(Utils.flatten(oMapper.convertValue(newValue, Map.class)).toString(), data.getChanges().get(0).getNewValue());
    }

    @Test
    public void testDataFieldsForProductChangeCloudEvent() {
        ObjectMapper oMapper = new ObjectMapper();
        ProductChange newValue = new ProductChange();
        ProductChange oldValue = new ProductChange();
        ProductChange newValueSupplier = new ProductChange();
        ProductChange oldValueSupplier = new ProductChange();

        productUpdateEventHandler.setSendProductChangeEvents(true);
        List<ChangeEventTrigger> changedField = productUpdateEventHandler.findChangedFields(PRODUCT, EXISTING_PRODUCT);
        CloudEvent cloudEvent = productUpdateEventHandler.buildProductChangeCloudEvent(PRODUCT, EXISTING_PRODUCT, ProductCloudEventType.CHANGE_EVENT, changedField);

        ProductChangeEventData data = (ProductChangeEventData) cloudEvent.getData();
        assertEquals(data.getProductId(), PRODUCT.getProductId());
        assertEquals(data.getAssortmentListType(), PRODUCT.getAssortmentListType());
        assertEquals(data.getChangedFields().size(), 4);
        assertEquals(data.getChanges().size(), 4);

        assertEquals("#/suppliers", data.getChanges().get(0).getHref());
        oldValueSupplier.setSuppliers(EXISTING_PRODUCT.getSuppliers());
        assertEquals(Utils.flatten(oMapper.convertValue(oldValueSupplier, Map.class)).toString(), data.getChanges().get(0).getOldValue());
        newValueSupplier.setSuppliers(PRODUCT.getSuppliers());
        assertEquals(Utils.flatten(oMapper.convertValue(newValueSupplier, Map.class)).toString(), data.getChanges().get(0).getNewValue());

        assertEquals("#/customs/commodityCode", data.getChanges().get(1).getHref());
        assertEquals(EXISTING_PRODUCT.getCustoms().getCommodityCode(), data.getChanges().get(1).getOldValue());
        assertEquals(PRODUCT.getCustoms().getCommodityCode(), data.getChanges().get(1).getNewValue());

        assertEquals("#/version", data.getChanges().get(2).getHref());
        oldValue.setVersion(EXISTING_PRODUCT.getVersion());
        assertEquals(Utils.flatten(oMapper.convertValue(oldValue, Map.class)).toString(), data.getChanges().get(2).getOldValue());
        newValue.setVersion(PRODUCT.getVersion());
        assertEquals(Utils.flatten(oMapper.convertValue(newValue, Map.class)).toString(), data.getChanges().get(2).getNewValue());

        assertEquals("#/status", data.getChanges().get(3).getHref());
        assertEquals(EXISTING_PRODUCT.getStatus(), data.getChanges().get(3).getOldValue());
        assertEquals(PRODUCT.getStatus(), data.getChanges().get(3).getNewValue());
    }

    @Test
    public void testChangedFieldWhenOnlyOrderIsDifferent() {
        List<ChangeEventTrigger> changedField = productUpdateEventHandler.findChangedFields(PRODUCT_ORDER, EXISTING_PRODUCT);
        assertTrue(changedField.isEmpty());
    }

    Product buildProduct() {
        Product product = new Product();
        product.setProductId(DUMMY_PRODUCT_ID);
        product.setStatus(STATUS_05);
        product.setLastUpdatedSource(Instant.now());
        product.setMessageId(DUMMY_MESSAGE_ID);
        product.setOffset(OFFSET);
        return product;

    }
}