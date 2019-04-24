package com.marksandspencer.extractor.handler.referencedata.delta.processor;

import java.util.List;

public interface ReferenceDataDeltaProcessor<T> {

	void processDelta(final List<T> currentReferenceData, List<T> newReferenceData);
}