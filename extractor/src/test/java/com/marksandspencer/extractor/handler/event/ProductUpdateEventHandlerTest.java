package com.marksandspencer.extractor.handler.event;

import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.factory.ProductFactory;
import com.marksandspencer.kafkaeventhub.domain.event.EventMetaData;
import com.marksandspencer.kafkaeventhub.handler.KafkaEventHubService;
import com.marksandspencer.kafkaeventhub.kafka.KafkaCloudEventSender;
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

    private final KafkaEventHubService kafkaEventHubService = mock(KafkaEventHubService.class);

    private final KafkaEventIntegrityService eventIntegrityService = mock(KafkaEventIntegrityService.class);

    private final KafkaCloudEventService kafkaCloudEventService = mock(KafkaCloudEventService.class);

    private final KafkaCloudEventSender kafkaCloudEventSender = mock(KafkaCloudEventSender.class);

    private final ProductUpdateEventHandler productUpdateEventHandler = new ProductUpdateEventHandler(URL, eventIntegrityService, kafkaEventHubService, kafkaCloudEventService, kafkaCloudEventSender);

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