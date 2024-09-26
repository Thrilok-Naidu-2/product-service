package com.marksandspencer.extractor.handler.referencedata.delta.processor;

import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import com.marksandspencer.extractor.handler.referencedata.event.AbstractReferenceDataDeltasEventHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static com.marksandspencer.extractor.factory.ReferenceDataDeltaFactory.getDefaultSizes;
import static java.util.Collections.emptyMap;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public abstract class SizesDeltaProcessorTest {

    private AbstractReferenceDataDeltasEventHandler sizeDeltasEventHandler;

    private AbstractSizesDeltaProcessor sizesDeltaProcessor;

    protected abstract AbstractReferenceDataDeltasEventHandler getSizeDeltasEventHandler();

    protected abstract AbstractSizesDeltaProcessor getSizesDeltaProcessor();

    @BeforeEach
    public void update() {

        sizeDeltasEventHandler = getSizeDeltasEventHandler();
        sizesDeltaProcessor = getSizesDeltaProcessor();
    }

    @Test
    public void shouldProcessProductSizeReferenceDataDeltaEventForAddedSizeDelta() {

        SizesDelta addedSizeDelta = new SizesDelta(getDefaultSizes(), emptyMap(), emptyMap());

        sizesDeltaProcessor.processDelta(addedSizeDelta);

        verify(sizeDeltasEventHandler, times(1)).process(addedSizeDelta);
    }

    @Test
    public void shouldProcessProductSizeReferenceDataDeltaEventForRemovedSizeDelta() {

        SizesDelta removedSizeDelta = new SizesDelta(emptyMap(), getDefaultSizes(), emptyMap());

        sizesDeltaProcessor.processDelta(removedSizeDelta);

        verify(sizeDeltasEventHandler, times(1)).process(removedSizeDelta);
    }

    @Test
    public void shouldProcessProductSizeReferenceDataDeltaEventForChangedSizeDelta() {

        SizesDelta changedSizeDelta = new SizesDelta(emptyMap(), emptyMap(), getDefaultSizes());

        sizesDeltaProcessor.processDelta(changedSizeDelta);

        verify(sizeDeltasEventHandler, times(1)).process(changedSizeDelta);
    }

    @Test
    public void shouldNotProcessProductSizeReferenceDataDeltaEventForNoSizeDelta() {

        SizesDelta changedSizeDelta = new SizesDelta(emptyMap(), emptyMap(), emptyMap());

        sizesDeltaProcessor.processDelta(changedSizeDelta);

        verify(sizeDeltasEventHandler, times(0)).process(changedSizeDelta);
    }

}
