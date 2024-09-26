package com.marksandspencer.extractor.handler.referencedata.delta.processor;

import com.marksandspencer.extractor.domain.referencedata.delta.ColoursDelta;
import com.marksandspencer.extractor.handler.referencedata.event.ColourDeltasEventHandler;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static com.marksandspencer.extractor.factory.ReferenceDataDeltaFactory.getDefaultColours;
import static java.util.Collections.emptyMap;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class ColoursDeltaProcessorTest {

    @Mock
    private ColourDeltasEventHandler colourDeltasEventHandler;

    @InjectMocks
    private ColoursDeltaProcessor coloursDeltaProcessor;

    @Test
    public void shouldProcessReferenceDataDeltaEvent() {

        ColoursDelta addedColourDelta = new ColoursDelta(getDefaultColours(), emptyMap(), emptyMap());

        coloursDeltaProcessor.processDelta(addedColourDelta);

        verify(colourDeltasEventHandler, times(1)).process(addedColourDelta);
    }

    @Test
    public void shouldProcessReferenceDataDeltaEventForRemovedColourDelta() {

        ColoursDelta removedColourDelta = new ColoursDelta(emptyMap(), getDefaultColours(), emptyMap());

        coloursDeltaProcessor.processDelta(removedColourDelta);

        verify(colourDeltasEventHandler, times(1)).process(removedColourDelta);
    }

    @Test
    public void shouldProcessReferenceDataDeltaEventForChangedColourDelta() {

        ColoursDelta changedColourDelta = new ColoursDelta(emptyMap(), emptyMap(), getDefaultColours());

        coloursDeltaProcessor.processDelta(changedColourDelta);

        verify(colourDeltasEventHandler, times(1)).process(changedColourDelta);
    }

    @Test
    public void shouldNotProcessReferenceDataDeltaEventForNoColourDelta() {

        ColoursDelta changedColourDelta = new ColoursDelta(emptyMap(), emptyMap(), emptyMap());

        coloursDeltaProcessor.processDelta(changedColourDelta);

        verify(colourDeltasEventHandler, times(0)).process(changedColourDelta);
    }
}
