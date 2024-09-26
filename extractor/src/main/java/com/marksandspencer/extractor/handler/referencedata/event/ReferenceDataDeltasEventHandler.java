package com.marksandspencer.extractor.handler.referencedata.event;

import com.marksandspencer.extractor.domain.referencedata.delta.ReferenceDataDelta;

public interface ReferenceDataDeltasEventHandler {

    void process(ReferenceDataDelta referenceDataDelta);
}
