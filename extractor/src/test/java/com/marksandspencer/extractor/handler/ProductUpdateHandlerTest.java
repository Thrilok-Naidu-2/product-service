package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.deletedupc.ProductDeleted;
import com.marksandspencer.extractor.factory.ProductFactory;
import com.marksandspencer.extractor.handler.event.ProductUpdateEventHandler;
import com.marksandspencer.extractor.parser.I0016UpdateParser;
import com.marksandspencer.extractor.repository.ProductDeletedRepository;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.kafkaeventhub.domain.event.CloudEvent;
import com.marksandspencer.kafkaeventhub.service.KafkaCloudEventService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.util.ReflectionTestUtils.setField;

public class ProductUpdateHandlerTest {

    private static final String EVENT_TRIGGER_ATTRIBUTES = "eventTriggerAttributes";

    private static final List<String> EVENT_TRIGGER_VALUES;

    private static final Product PRODUCT = ProductFactory.getProduct_001();

    private static final ProductDeleted EXISTING_DELETED_PRODUCT = ProductFactory.getDefaultProductDeleted();

    private static final Product PRODUCT_OUTDATED = ProductFactory.getDefaultProductOutDated();

    private static final Product PRODUCT_UPDATED = ProductFactory.getProduct_001_Changed();

    private static final Product PRODUCT_TO_DELETE = ProductFactory.getProductToDelete();

    private final ProductRepository productRepository = mock(ProductRepository.class);

    private final ProductDeletedRepository productDeletedRepository = mock(ProductDeletedRepository.class);

    private final KafkaCloudEventService kafkaCloudEventService = mock(KafkaCloudEventService.class);

    private final ProductUpdateEventHandler productUpdateEventHandler = new ProductUpdateEventHandler(kafkaCloudEventService);


    private final I0016UpdateParser i0016UpdateParser = mock(I0016UpdateParser.class);

    private final ProductUpdateHandler productUpdateHandler = new ProductUpdateHandler();

    private static final String SEND_EVENTS_FLAG = "sendEvents";

    private static final String SEND_STATUS_CHANGE_EVENTS_FLAG = "sendStatusChangeEvents";

    private static final String SEND_ATTRIBUTE_CHANGE_EVENTS = "sendAttributeChangeEvents";

    static {
        EVENT_TRIGGER_VALUES = new ArrayList<String>(1);
        EVENT_TRIGGER_VALUES.add("status");
    }

    @BeforeEach
    public void before() {
        productUpdateHandler.setProductRepository(productRepository);
        productUpdateHandler.setProductDeletedRepository(productDeletedRepository);
        productUpdateHandler.setProductUpdateEventHandler(productUpdateEventHandler);
        productUpdateHandler.setI0016UpdateParser(i0016UpdateParser);
        setField(productUpdateHandler, SEND_EVENTS_FLAG, true);
        setField(productUpdateEventHandler, SEND_STATUS_CHANGE_EVENTS_FLAG, true);
    }

    @Test
    public void testHandlerIfProductIsUpdatedInDbAndEventIsEmitted() throws Exception {
        setField(productUpdateEventHandler, EVENT_TRIGGER_ATTRIBUTES, EVENT_TRIGGER_VALUES);

        productUpdateHandler.saveProduct(PRODUCT_UPDATED, PRODUCT);

        verify(kafkaCloudEventService, times(1)).publishCloudEvent(any(CloudEvent.class), any(), anyBoolean());
        verify(productRepository, times(1)).save(PRODUCT_UPDATED);
    }

    @Test
    public void testHandlerIfDeletedProductIsAvailable() throws Exception {
        when(productDeletedRepository.findByProductId(PRODUCT.getProductId())).thenReturn(EXISTING_DELETED_PRODUCT);
        productUpdateHandler.setParentArticlewithDeleteStatus(new ArrayList<>());
        productUpdateHandler.processProduct(PRODUCT);

        verify(productRepository, never()).save(PRODUCT);
    }

    @Test
    public void testHandlerIfDeletedProductIsNotAvailable() throws Exception {
        when(productDeletedRepository.findByProductId(PRODUCT.getProductId())).thenReturn(null);
        productUpdateHandler.processProduct(PRODUCT);

        verify(productRepository, times(1)).save(PRODUCT);
    }

    @Test
    public void testHandlerIfProductIsOutDatedAndDeletedProductIsNotAvailable() throws Exception {
        when(productDeletedRepository.findByProductId(PRODUCT.getProductId())).thenReturn(null);
        when(productRepository.findByProductId(PRODUCT.getProductId())).thenReturn(PRODUCT);

        productUpdateHandler.processProduct(PRODUCT_OUTDATED);

        verify(productRepository, never()).save(PRODUCT);
    }

    @Test
    public void testHandlerIfProductIsUpdatedBeforeDelete() throws Exception {
        when(productDeletedRepository.findByProductId(PRODUCT_TO_DELETE.getProductId())).thenReturn(null);
        when(productRepository.findByProductId(PRODUCT_TO_DELETE.getProductId())).thenReturn(PRODUCT);

        setField(productUpdateEventHandler, EVENT_TRIGGER_ATTRIBUTES, EVENT_TRIGGER_VALUES);

        productUpdateHandler.processProduct(PRODUCT_TO_DELETE);

        verify(productDeletedRepository, times(1)).findByProductId(PRODUCT_TO_DELETE.getProductId());
        verify(productRepository, times(1)).findByProductId(PRODUCT_TO_DELETE.getProductId());
        verify(productRepository, times(1)).save(PRODUCT_TO_DELETE);
    }
}