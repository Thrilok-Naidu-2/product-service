package com.marksandspencer.extractor.handler.referencedata.delta.processor;

import com.marksandspencer.extractor.handler.referencedata.event.SecondarySizeDeltasEventHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class SecondarySizesDeltaProcessor extends AbstractSizesDeltaProcessor {

    @Autowired
    public SecondarySizesDeltaProcessor(final SecondarySizeDeltasEventHandler secondarySizeDeltasEventHandler) {
        super(secondarySizeDeltasEventHandler);
    }
}