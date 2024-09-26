package com.marksandspencer.extractor.handler.referencedata.event;

import com.marksandspencer.extractor.domain.event.ReferenceDataDeltaEvent;
import com.marksandspencer.extractor.domain.referencedata.delta.ReferenceDataDelta;
import com.marksandspencer.extractor.kafka.KafkaMessageSender;
import com.marksandspencer.extractor.repository.referencedata.event.FailedReferenceDataDeltaEventRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static com.marksandspencer.extractor.domain.event.EventEnums.PRODUCT_COLOUR_DELTA;
import static com.marksandspencer.extractor.domain.event.EventEnums.PRODUCT_PRIMARY_SIZE_DELTA;
import static com.marksandspencer.extractor.domain.event.EventEnums.PRODUCT_SECONDARY_SIZE_DELTA;
import static com.marksandspencer.extractor.domain.event.EventTypeEnum.UPDATE;
import static com.marksandspencer.extractor.factory.ReferenceDataDeltaFactory.getDefaultColourDelta;
import static com.marksandspencer.extractor.factory.ReferenceDataDeltaFactory.getDefaultSizeDelta;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.util.ReflectionTestUtils.setField;

@ExtendWith(MockitoExtension.class)
public class ReferenceDataDeltasEventHandlerTest {

    @Mock
    private KafkaMessageSender kafkaMessageSender;

    @Mock
    private FailedReferenceDataDeltaEventRepository failedReferenceDataDeltaEventRepository;

    @InjectMocks
    private ColourDeltasEventHandler colourDeltasEventHandler;

    @InjectMocks
    private PrimarySizeDeltasEventHandler primarySizeDeltasEventHandler;

    @InjectMocks
    private SecondarySizeDeltasEventHandler secondarySizeDeltasEventHandler;

    private static final String REF_DATA_DELTA_EVENT_ENABLED_FIELD_NAME = "refDataDeltaEventEnabled";

    @Test
    public void shouldSendReferenceDataDeltasEventForColourDeltas() throws Exception {
        setField(colourDeltasEventHandler, REF_DATA_DELTA_EVENT_ENABLED_FIELD_NAME, true);
        colourDeltasEventHandler.process(getDefaultColourDelta());
        verify(kafkaMessageSender, times(1)).sendMessage(any(ReferenceDataDeltaEvent.class));

        ReferenceDataDeltaEvent referenceDataDeltaEvent = getReferenceDataDeltaEvent();

        validateReferenceDataDeltaEvent(referenceDataDeltaEvent, PRODUCT_COLOUR_DELTA.value(), getDefaultColourDelta());
    }

    @Test
    public void shouldSendReferenceDataDeltasEventForPrimarySizeDeltas() throws Exception {
        setField(primarySizeDeltasEventHandler, REF_DATA_DELTA_EVENT_ENABLED_FIELD_NAME, true);
        primarySizeDeltasEventHandler.process(getDefaultSizeDelta());
        verify(kafkaMessageSender, times(1)).sendMessage(any(ReferenceDataDeltaEvent.class));

        ReferenceDataDeltaEvent referenceDataDeltaEvent = getReferenceDataDeltaEvent();

        validateReferenceDataDeltaEvent(referenceDataDeltaEvent, PRODUCT_PRIMARY_SIZE_DELTA.value(), getDefaultSizeDelta());
    }

    @Test
    public void shouldSendReferenceDataDeltasEventForSecondarySizeDeltas() throws Exception {
        setField(secondarySizeDeltasEventHandler, REF_DATA_DELTA_EVENT_ENABLED_FIELD_NAME, true);
        secondarySizeDeltasEventHandler.process(getDefaultSizeDelta());
        verify(kafkaMessageSender, times(1)).sendMessage(any(ReferenceDataDeltaEvent.class));

        ReferenceDataDeltaEvent referenceDataDeltaEvent = getReferenceDataDeltaEvent();

        validateReferenceDataDeltaEvent(referenceDataDeltaEvent, PRODUCT_SECONDARY_SIZE_DELTA.value(), getDefaultSizeDelta());
    }

    @Test
    public void shouldNotSendColourReferenceDataDeltasEventWhenDisabled() throws Exception {
        setField(colourDeltasEventHandler, REF_DATA_DELTA_EVENT_ENABLED_FIELD_NAME, false);
        colourDeltasEventHandler.process(getDefaultColourDelta());
        verify(kafkaMessageSender, times(0)).sendMessage(any(ReferenceDataDeltaEvent.class));
    }

    @Test
    public void shouldNotSendPrimarySizeReferenceDataDeltasEventWhenDisabled() throws Exception {
        setField(primarySizeDeltasEventHandler, REF_DATA_DELTA_EVENT_ENABLED_FIELD_NAME, false);
        primarySizeDeltasEventHandler.process(getDefaultSizeDelta());
        verify(kafkaMessageSender, times(0)).sendMessage(any(ReferenceDataDeltaEvent.class));
    }

    @Test
    public void shouldNotSendSecondarySizeReferenceDataDeltasEventWhenDisabled() throws Exception {
        setField(secondarySizeDeltasEventHandler, REF_DATA_DELTA_EVENT_ENABLED_FIELD_NAME, false);
        secondarySizeDeltasEventHandler.process(getDefaultSizeDelta());
        verify(kafkaMessageSender, times(0)).sendMessage(any(ReferenceDataDeltaEvent.class));
    }

    @Test
    public void shouldPushColourReferenceDataDeltasEventToBackoutCollectionWhenSendingToKafkaFails() throws Exception {
        setField(colourDeltasEventHandler, REF_DATA_DELTA_EVENT_ENABLED_FIELD_NAME, true);
        when(kafkaMessageSender.sendMessage(any(ReferenceDataDeltaEvent.class))).thenThrow(new Exception());
        colourDeltasEventHandler.process(getDefaultColourDelta());
        verify(failedReferenceDataDeltaEventRepository, times(1)).save(any(ReferenceDataDeltaEvent.class));
    }

    @Test
    public void shouldPushPrimarySizeReferenceDataDeltasEventToBackoutCollectionWhenSendingToKafkaFails() throws Exception {
        setField(primarySizeDeltasEventHandler, REF_DATA_DELTA_EVENT_ENABLED_FIELD_NAME, true);
        when(kafkaMessageSender.sendMessage(any(ReferenceDataDeltaEvent.class))).thenThrow(new Exception());
        primarySizeDeltasEventHandler.process(getDefaultSizeDelta());
        verify(failedReferenceDataDeltaEventRepository, times(1)).save(any(ReferenceDataDeltaEvent.class));
    }

    @Test
    public void shouldPushSecondarySizeReferenceDataDeltasEventToBackoutCollectionWhenSendingToKafkaFails() throws Exception {
        setField(secondarySizeDeltasEventHandler, REF_DATA_DELTA_EVENT_ENABLED_FIELD_NAME, true);
        when(kafkaMessageSender.sendMessage(any(ReferenceDataDeltaEvent.class))).thenThrow(new Exception());
        secondarySizeDeltasEventHandler.process(getDefaultSizeDelta());
        verify(failedReferenceDataDeltaEventRepository, times(1)).save(any(ReferenceDataDeltaEvent.class));
    }

    private void validateReferenceDataDeltaEvent(final ReferenceDataDeltaEvent referenceDataDeltaEvent, final String eventName, final ReferenceDataDelta referenceDataDelta) {
        assertNotNull(referenceDataDeltaEvent.getEventId());
        assertEquals(eventName, referenceDataDeltaEvent.getEventName());
        assertEquals(UPDATE.value(), referenceDataDeltaEvent.getEventType());
        assertNotNull(referenceDataDeltaEvent.getEventTime());
        assertEquals(referenceDataDelta, referenceDataDeltaEvent.getEventMessages().get(0).getReferenceDataDelta());
    }

    private ReferenceDataDeltaEvent getReferenceDataDeltaEvent() throws Exception {
        final ArgumentCaptor<ReferenceDataDeltaEvent> referenceDataDeltaEventCaptor = ArgumentCaptor.forClass(ReferenceDataDeltaEvent.class);
        verify(kafkaMessageSender).sendMessage(referenceDataDeltaEventCaptor.capture());
        return referenceDataDeltaEventCaptor.getValue();
    }
}