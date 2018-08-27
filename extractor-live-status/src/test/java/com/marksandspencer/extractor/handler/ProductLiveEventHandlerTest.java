package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.ProductLiveEvent;
import com.marksandspencer.extractor.domain.persistence.LiveProduct;
import com.marksandspencer.extractor.factory.LiveProductResultFactory;
import com.marksandspencer.extractor.parser.ProductLiveEventParser;
import com.marksandspencer.extractor.repository.ProductLiveEventRepository;
import org.junit.BeforeClass;
import org.junit.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;


public class ProductLiveEventHandlerTest {

    private final ProductLiveEventRepository productLiveRepository = mock(ProductLiveEventRepository.class);

    private final ProductLiveEventParser productLiveEventParser = mock(ProductLiveEventParser.class);

    private final ProductLiveEventHandler productLiveEventHandler = new ProductLiveEventHandler(productLiveRepository, productLiveEventParser);

    final LiveProduct defaultLiveProduct = LiveProductResultFactory.createLiveProductResult("05", "ClothingAndHome", "000000021200085999");

    private static ProductLiveEvent productLiveEvent;


    @BeforeClass
    public static void getMessage() {
        productLiveEvent = new ProductLiveEvent();
    }

    @Test
    public void testProcessEvent() throws Exception {
        when(productLiveEventParser.parseEventToLiveProductEntity(productLiveEvent)).thenReturn(defaultLiveProduct);
        productLiveEventHandler.processEvent(productLiveEvent);
        verify(productLiveRepository, times(1)).save(defaultLiveProduct);
    }

}
