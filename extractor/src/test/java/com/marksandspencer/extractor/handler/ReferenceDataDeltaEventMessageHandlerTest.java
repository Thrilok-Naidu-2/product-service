package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.event.ReferenceDataDeltaEvent;
import com.marksandspencer.extractor.domain.referencedata.delta.ColoursDelta;
import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import com.marksandspencer.extractor.exception.ReferenceDataDeltaEventException;
import com.marksandspencer.extractor.handler.referencedata.delta.updater.ColoursDeltaUpdater;
import com.marksandspencer.extractor.handler.referencedata.delta.updater.PrimarySizesDeltaUpdater;
import com.marksandspencer.extractor.handler.referencedata.delta.updater.SecondarySizesDeltaUpdater;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static com.marksandspencer.extractor.factory.ReferenceDataDeltaEventFactory.buildColourReferenceDataDeltaEvent;
import static com.marksandspencer.extractor.factory.ReferenceDataDeltaEventFactory.buildInvalidReferenceDataDeltaEvent;
import static com.marksandspencer.extractor.factory.ReferenceDataDeltaEventFactory.buildPrimarySizeReferenceDataDeltaEvent;
import static com.marksandspencer.extractor.factory.ReferenceDataDeltaEventFactory.buildSecondarySizeReferenceDataDeltaEvent;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ReferenceDataDeltaEventMessageHandlerTest {
    @Mock
    private KafkaMessageParser kafkaMessageParser;

    @Mock
    private ColoursDeltaUpdater coloursDeltaUpdater;

    @Mock
    private PrimarySizesDeltaUpdater primarySizesDeltaUpdater;

    @Mock
    private SecondarySizesDeltaUpdater secondarySizesDeltaUpdater;

    @InjectMocks
    private ReferenceDataDeltaEventMessageHandler referenceDataDeltaEventMessageHandler;

    @Mock
    private ConsumerRecord<?, ?> record;

    @Test
    public void testProcessMessageForColourDeltaEventMessage() throws Exception {
        final ReferenceDataDeltaEvent colourReferenceDataDeltaEvent = buildColourReferenceDataDeltaEvent();
        when(kafkaMessageParser.parseReferenceDataDeltaEvent(record)).thenReturn(colourReferenceDataDeltaEvent);
        referenceDataDeltaEventMessageHandler.process(record);
        verify(coloursDeltaUpdater, times(1)).updateDelta((ColoursDelta) colourReferenceDataDeltaEvent.getEventMessages().get(0).getReferenceDataDelta());
    }

    @Test
    public void testProcessMessageForPrimarySizeDeltaEventMessage() throws Exception {
        final ReferenceDataDeltaEvent primarySizeReferenceDataDeltaEvent = buildPrimarySizeReferenceDataDeltaEvent();
        when(kafkaMessageParser.parseReferenceDataDeltaEvent(record)).thenReturn(primarySizeReferenceDataDeltaEvent);
        referenceDataDeltaEventMessageHandler.process(record);
        verify(primarySizesDeltaUpdater, times(1)).updateDelta((SizesDelta) primarySizeReferenceDataDeltaEvent.getEventMessages().get(0).getReferenceDataDelta());
    }

    @Test
    public void testProcessMessageForSecondarySizeDeltaEventMessage() throws Exception {
        final ReferenceDataDeltaEvent secondarySizeReferenceDataDeltaEvent = buildSecondarySizeReferenceDataDeltaEvent();
        when(kafkaMessageParser.parseReferenceDataDeltaEvent(record)).thenReturn(secondarySizeReferenceDataDeltaEvent);
        referenceDataDeltaEventMessageHandler.process(record);
        verify(secondarySizesDeltaUpdater, times(1)).updateDelta((SizesDelta) secondarySizeReferenceDataDeltaEvent.getEventMessages().get(0).getReferenceDataDelta());
    }

    @Test
    public void testProcessMessageHandlesException() throws Exception {
        final ReferenceDataDeltaEvent invalidReferenceDataDeltaEvent = buildInvalidReferenceDataDeltaEvent();
        when(kafkaMessageParser.parseReferenceDataDeltaEvent(record)).thenReturn(invalidReferenceDataDeltaEvent);
        assertThrows(ReferenceDataDeltaEventException.class, () -> referenceDataDeltaEventMessageHandler.process(record));
        verify(coloursDeltaUpdater, times(0)).updateDelta(any());
        verify(primarySizesDeltaUpdater, times(0)).updateDelta(any());
        verify(secondarySizesDeltaUpdater, times(0)).updateDelta(any());
    }
}