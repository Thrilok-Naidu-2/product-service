package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.ProductStatusEvent;
import com.marksandspencer.extractor.domain.persistence.StatusEventEntity;
import com.marksandspencer.extractor.factory.StatusEventResultFactory;
import com.marksandspencer.extractor.parser.StatusEventParser;
import com.marksandspencer.extractor.repository.StatusEventRepository;
import org.junit.BeforeClass;
import org.junit.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;


public class StatusEventHandlerTest {

    private final StatusEventRepository statusEventRepository = mock(StatusEventRepository.class);

    private final StatusEventParser statusEventParser = mock(StatusEventParser.class);

    private final StatusEventHandler statusEventHandler = new StatusEventHandler(statusEventRepository, statusEventParser);

    final StatusEventEntity defaultStatusEvent = StatusEventResultFactory.createProductStatusEventEntity("05", "ClothingAndHome", "000000021200085999");

    private static ProductStatusEvent productStatusEvent;


    @BeforeClass
    public static void getMessage() {
        productStatusEvent = new ProductStatusEvent();
    }

    @Test
    public void testProcessEvent() throws Exception {
        when(statusEventParser.parseEventToStatusEventEntity(productStatusEvent)).thenReturn(defaultStatusEvent);
        statusEventHandler.processEvent(productStatusEvent);
        verify(statusEventRepository, times(1)).save(defaultStatusEvent);
    }

}
