package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.ProductStatusEvent;
import com.marksandspencer.extractor.domain.persistence.StatusEventEntity;
import com.marksandspencer.extractor.factory.StatusEventResultFactory;
import com.marksandspencer.extractor.parser.StatusEventParser;
import com.marksandspencer.extractor.repository.StatusEventRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


public class StatusEventHandlerTest {

    private final StatusEventRepository statusEventRepository = mock(StatusEventRepository.class);

    private final StatusEventParser statusEventParser = mock(StatusEventParser.class);

    private final StatusEventHandler statusEventHandler = new StatusEventHandler(statusEventRepository, statusEventParser);

    private final String productId = "000000021200085999";

    private final String status = "05";

    final StatusEventEntity defaultStatusEvent = StatusEventResultFactory.createProductStatusEventEntity(status, "ClothingAndHome", productId);

    final StatusEventEntity existingStatusEvent = StatusEventResultFactory.createProductStatusEventEntity(status, "ClothingAndHome", productId);

    private static ProductStatusEvent productStatusEvent;


    @BeforeAll
    public static void getMessage() {
        productStatusEvent = new ProductStatusEvent();
    }

    @Test
    public void testSaveOrRemoveProductStatusEventForNull() throws Exception {
        when(statusEventParser.parseEventToStatusEventEntity(productStatusEvent)).thenReturn(defaultStatusEvent);
        when(statusEventRepository.findByProductIdAndStatus(productId, status)).thenReturn(null);
        statusEventHandler.processEvent(productStatusEvent);
        verify(statusEventRepository, times(1)).save(defaultStatusEvent);
        verify(statusEventRepository, times(0)).delete(isNull(StatusEventEntity.class));
    }

    @Test
    public void shouldSaveProductStatusEventAndDeleteOldOnOldDate() throws Exception {
        defaultStatusEvent.setLastUpdatedSource(Instant.parse("2017-03-14T13:23:03Z"));
        when(statusEventParser.parseEventToStatusEventEntity(productStatusEvent)).thenReturn(defaultStatusEvent);

        existingStatusEvent.setLastUpdatedSource(Instant.parse("2017-03-16T13:23:03Z"));
        when(statusEventRepository.findByProductIdAndStatus(productId, status)).thenReturn(existingStatusEvent);

        statusEventHandler.processEvent(productStatusEvent);
        verify(statusEventRepository, times(1)).save(defaultStatusEvent);
        verify(statusEventRepository, times(1)).delete(existingStatusEvent);
    }

    @Test
    public void shouldNotSaveProductStatusEventForNewDate() throws Exception {
        defaultStatusEvent.setLastUpdatedSource(Instant.parse("2017-03-16T13:23:03Z"));
        when(statusEventParser.parseEventToStatusEventEntity(productStatusEvent)).thenReturn(defaultStatusEvent);

        existingStatusEvent.setLastUpdatedSource(Instant.parse("2017-03-14T13:23:03Z"));
        when(statusEventRepository.findByProductIdAndStatus(productId, status)).thenReturn(existingStatusEvent);

        statusEventHandler.processEvent(productStatusEvent);
        verify(statusEventRepository, times(0)).save(defaultStatusEvent);
        verify(statusEventRepository, times(0)).delete(existingStatusEvent);
    }

}
