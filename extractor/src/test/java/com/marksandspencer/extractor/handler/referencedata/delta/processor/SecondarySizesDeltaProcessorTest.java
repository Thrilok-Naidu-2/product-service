package com.marksandspencer.extractor.handler.referencedata.delta.processor;

import com.marksandspencer.extractor.handler.referencedata.event.AbstractReferenceDataDeltasEventHandler;
import com.marksandspencer.extractor.handler.referencedata.event.SecondarySizeDeltasEventHandler;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class SecondarySizesDeltaProcessorTest extends SizesDeltaProcessorTest {

    @Mock
    private SecondarySizeDeltasEventHandler sizeDeltasEventHandler;

    @InjectMocks
    private SecondarySizesDeltaProcessor sizesDeltaUpdater;

    @Override
    protected AbstractReferenceDataDeltasEventHandler getSizeDeltasEventHandler() {
        return sizeDeltasEventHandler;
    }

    @Override
    protected AbstractSizesDeltaProcessor getSizesDeltaProcessor() {
        return     sizesDeltaUpdater;
    }
}
