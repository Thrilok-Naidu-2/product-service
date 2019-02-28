package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.ProductStatusEvent;
import com.marksandspencer.extractor.domain.persistence.StatusEventEntity;
import com.marksandspencer.extractor.domain.persistence.StatusEventEntityDeletedProduct;
import com.marksandspencer.extractor.factory.StatusEventResultFactory;
import com.marksandspencer.extractor.parser.StatusEventParser;
import com.marksandspencer.extractor.repository.StatusEventDeletedProductRepository;
import com.marksandspencer.extractor.repository.StatusEventRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


public class StatusEventDeletedProductHandlerTest {

    private final StatusEventRepository statusEventRepository = mock(StatusEventRepository.class);

    private StatusEventDeletedProductRepository statusEventDeletedProductRepository = mock(StatusEventDeletedProductRepository.class);

    private final StatusEventParser statusEventParser = mock(StatusEventParser.class);

    private final StatusEventDeletedProductHandler deletedProductHandler = new StatusEventDeletedProductHandler(statusEventRepository, statusEventDeletedProductRepository, statusEventParser);

    final StatusEventEntity defaultStatusEvent = StatusEventResultFactory.createProductStatusEventEntity("05", "ClothingAndHome", "000000021200085999");

    private static ProductStatusEvent productStatusEvent;


    @BeforeAll
    public static void getMessage() {
        productStatusEvent = new ProductStatusEvent();
    }

    @Test
    public void shouldNotSaveDeletedProduct() throws Exception {
        when(statusEventParser.parseEventToStatusEventEntity(productStatusEvent)).thenReturn(defaultStatusEvent);
        when(statusEventDeletedProductRepository.existsById(any(String.class))).thenReturn(true);
        deletedProductHandler.processEvent(productStatusEvent);
        verify(statusEventDeletedProductRepository, times(0)).save(any(StatusEventEntityDeletedProduct.class));
    }

    @Test
    public void shouldSaveDeletedProductAndDeleteFromStatusEventEntity() throws Exception {
        when(statusEventParser.parseEventToStatusEventEntity(productStatusEvent)).thenReturn(defaultStatusEvent);
        when(statusEventDeletedProductRepository.existsById(any(String.class))).thenReturn(false);
        deletedProductHandler.processEvent(productStatusEvent);
        verify(statusEventDeletedProductRepository, times(1)).save(any(StatusEventEntityDeletedProduct.class));
        verify(statusEventRepository, times(1)).deleteByProductId(defaultStatusEvent.getProductId());
    }


}
