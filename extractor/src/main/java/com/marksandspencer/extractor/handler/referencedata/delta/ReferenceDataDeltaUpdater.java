package com.marksandspencer.extractor.handler.referencedata.delta;

import java.util.List;

public interface ReferenceDataDeltaUpdater<T> {

	void updateDelta(final List<T> currentReferenceData, List<T> newReferenceData);
}
