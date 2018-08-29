package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.ProductStatusChangeEvent;
import com.marksandspencer.extractor.domain.persistence.StatusChangeEntity;
import com.marksandspencer.extractor.factory.StatusChangeResultFactory;
import com.marksandspencer.extractor.parser.StatusChangeParser;
import com.marksandspencer.extractor.repository.StatusChangeRepository;
import org.junit.BeforeClass;
import org.junit.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;


public class StatusChangeEventHandlerTest {

    private final StatusChangeRepository statusChangeRepository = mock(StatusChangeRepository.class);

    private final StatusChangeParser statusChangeParser = mock(StatusChangeParser.class);

    private final StatusChangeEventHandler statusChangeEventHandler = new StatusChangeEventHandler(statusChangeRepository, statusChangeParser);

    final StatusChangeEntity defaultStatusChange = StatusChangeResultFactory.createProductStatusChangeEntity("05", "ClothingAndHome", "000000021200085999");

    private static ProductStatusChangeEvent productStatusChangeEvent;


    @BeforeClass
    public static void getMessage() {
        productStatusChangeEvent = new ProductStatusChangeEvent();
    }

    @Test
    public void testProcessEvent() throws Exception {
        when(statusChangeParser.parseEventToStatusChangeEntity(productStatusChangeEvent)).thenReturn(defaultStatusChange);
        statusChangeEventHandler.processEvent(productStatusChangeEvent);
        verify(statusChangeRepository, times(1)).save(defaultStatusChange);
    }

}
