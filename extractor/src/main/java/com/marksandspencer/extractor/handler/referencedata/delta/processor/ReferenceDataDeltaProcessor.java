package com.marksandspencer.extractor.handler.referencedata.delta.processor;

import com.marksandspencer.extractor.domain.referencedata.delta.ReferenceDataDelta;

public interface ReferenceDataDeltaProcessor<R extends ReferenceDataDelta> {

    void processDelta(final R delta);
}