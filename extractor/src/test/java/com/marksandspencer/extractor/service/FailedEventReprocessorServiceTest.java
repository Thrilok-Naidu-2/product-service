package com.marksandspencer.extractor.service;

import com.marksandspencer.extractor.domain.event.Event;
import com.marksandspencer.extractor.domain.event.ReferenceDataDeltaEvent;
import com.marksandspencer.extractor.kafka.KafkaMessageSender;
import com.marksandspencer.extractor.repository.referencedata.event.FailedReferenceDataDeltaEventRepository;
import com.marksandspencer.extractor.service.impl.FailedReferenceDataDeltaEventReprocessorServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static com.marksandspencer.extractor.factory.ReferenceDataDeltaEventFactory.buildColourReferenceDataDeltaEvent;
import static com.marksandspencer.extractor.factory.ReferenceDataDeltaEventFactory.buildPrimarySizeReferenceDataDeltaEvent;
import static com.marksandspencer.extractor.factory.ReferenceDataDeltaEventFactory.buildSecondarySizeReferenceDataDeltaEvent;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class FailedEventReprocessorServiceTest {

    @Mock
    private FailedReferenceDataDeltaEventRepository failedReferenceDataDeltaEventRepository;

    @Mock
    private KafkaMessageSender kafkaMessageSender;

    @InjectMocks
    private FailedReferenceDataDeltaEventReprocessorServiceImpl failedEventReprocessorService;

    private Page<ReferenceDataDeltaEvent> failedReferenceDataDeltaEvents = buildFailedReferenceDataDeltaEvents();

    @Test
    public void shouldReprocessFailedEventsIfAnyAndDeleteFromBackoutCollection() throws Exception {
        when(failedReferenceDataDeltaEventRepository.findAll(any(Pageable.class))).thenReturn(failedReferenceDataDeltaEvents, new PageImpl<>(Collections.emptyList()));
        failedEventReprocessorService.reprocessFailedEvents();
        verify(kafkaMessageSender, times(3)).sendMessage(any(Event.class));
        verify(failedReferenceDataDeltaEventRepository, times(3)).delete(any(ReferenceDataDeltaEvent.class));
    }

    @Test
    public void shouldNotDeleteFromBackoutCollectionWhenSendingToKafkaFails() throws Exception {
        when(failedReferenceDataDeltaEventRepository.findAll(any(Pageable.class))).thenReturn(failedReferenceDataDeltaEvents, new PageImpl<>(Collections.emptyList()));
        when(kafkaMessageSender.sendMessage(any(Event.class))).thenThrow(new Exception("Unable to send message to kafka"));
        failedEventReprocessorService.reprocessFailedEvents();
        verify(kafkaMessageSender, times(3)).sendMessage(any(Event.class));
        verify(failedReferenceDataDeltaEventRepository, times(0)).delete(any(ReferenceDataDeltaEvent.class));
    }

    private static Page<ReferenceDataDeltaEvent> buildFailedReferenceDataDeltaEvents() {
        List<ReferenceDataDeltaEvent> failReferenceDataDeltaEvents = new ArrayList<>();
        failReferenceDataDeltaEvents.add(buildColourReferenceDataDeltaEvent());
        failReferenceDataDeltaEvents.add(buildPrimarySizeReferenceDataDeltaEvent());
        failReferenceDataDeltaEvents.add(buildSecondarySizeReferenceDataDeltaEvent());

        return  new PageImpl<>(failReferenceDataDeltaEvents);
    }
}