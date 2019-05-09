package com.marksandspencer.extractor.handler.event;

import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.factory.ProductFactory;
import com.marksandspencer.kafkaeventhub.domain.event.EventMetaData;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;


public class ProductDeleteEventHandlerTest {

    private static final String BASE_URL = "baseUrl";

    private static final String URL = "product-service.dev.platform.mnscorp.net";

    private static final String STATUS = "status";

    private static final String STATUS_08 = "08";

    private static final String DUMMY_PRODUCT_ID = "1234567";

    private static final String DUMMY_MESSAGE_ID = "afc74b2342d911e8a3cb00001a760314";

    private static final Product PRODUCT_UPDATED = ProductFactory.getProduct_001_Changed();

    private static final String UPC = "UPC";

    private static final String UPC_VALUE = "02325927";

    private static final String OFFSET = "50";

    private final ProductDeleteEventHandler productDeleteEventHandler = new ProductDeleteEventHandler();

    @Test
    public void testHandlerIfEventHasMandatoryAttributesWhenTheProductIsDeleted() throws Exception {
        Map<String, String> changedAttributes = new HashMap();
        changedAttributes.put(UPC, UPC_VALUE);
        ReflectionTestUtils.setField(productDeleteEventHandler, BASE_URL, URL);
        final EventMetaData eventMetaData = productDeleteEventHandler.buildDeleteEvent(buildProduct(), changedAttributes);
        assertNotNull(eventMetaData.getId());
        assertNotNull(eventMetaData.getChangedAttributes());
        assertNotNull(eventMetaData.getUrl());
        assertNotNull(eventMetaData.getEventTrigger());
    }

    @Test
    public void testHandlerIfEventDoesNotHaveChangedAttributesWhenProductDoesNotHaveBarcodeAndExistingArticle() throws Exception {
        Map<String, String> changedAttributes = new HashMap();
        ReflectionTestUtils.setField(productDeleteEventHandler, BASE_URL, URL);
        final EventMetaData eventMetaData = productDeleteEventHandler.buildDeleteEvent(buildProduct(), changedAttributes);
        assertNotNull(eventMetaData.getId());
        assertTrue(changedAttributes.isEmpty());
        assertNotNull(eventMetaData.getUrl());
        assertNotNull(eventMetaData.getEventTrigger());
    }

    @Test
    public void testHandlerIfEventAttributesAreValidWhenTheProductIsChanged() throws Exception {
        Map<String, String> changedAttributes = new HashMap();
        changedAttributes.put(UPC, UPC_VALUE);
        ReflectionTestUtils.setField(productDeleteEventHandler, BASE_URL, URL);
        final EventMetaData eventMetaData = productDeleteEventHandler.buildDeleteEvent(PRODUCT_UPDATED, changedAttributes);

        assertTrue(eventMetaData.getChangedAttributes().size() == 1, "Changed Attributes map should have one entry");
        assertTrue(eventMetaData.getChangedAttributes().get(UPC).equals(UPC_VALUE), "Changed Attributes map should have UPC");
        assertEquals(eventMetaData.getEventTrigger().getSourceTriggerId(), PRODUCT_UPDATED.getMessageId());
        assertEquals(eventMetaData.getEventTrigger().getTriggerTimestamp().toString(), PRODUCT_UPDATED.getLastUpdatedSource().toString());
    }

    Product buildProduct() {
        Product product = new Product();
        product.setProductId(DUMMY_PRODUCT_ID);
        product.setStatus(STATUS_08);
        product.setLastUpdatedSource(Instant.now());
        product.setMessageId(DUMMY_MESSAGE_ID);
        product.setOffset(OFFSET);
        return product;
    }
}
