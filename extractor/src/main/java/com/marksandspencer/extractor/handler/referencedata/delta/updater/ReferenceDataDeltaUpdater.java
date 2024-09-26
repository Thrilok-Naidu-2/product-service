package com.marksandspencer.extractor.handler.referencedata.delta.updater;

import com.marksandspencer.extractor.domain.referencedata.delta.ReferenceDataDelta;

public interface ReferenceDataDeltaUpdater<T extends ReferenceDataDelta> {

    void updateDelta(T delta);
}