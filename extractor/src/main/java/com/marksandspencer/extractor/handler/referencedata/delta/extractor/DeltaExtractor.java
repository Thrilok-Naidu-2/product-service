package com.marksandspencer.extractor.handler.referencedata.delta.extractor;

import com.marksandspencer.extractor.domain.persistence.referencedata.ProductReferenceData;
import com.marksandspencer.extractor.domain.referencedata.delta.DeltaWithStats;
import com.marksandspencer.extractor.domain.referencedata.delta.ReferenceDataDelta;

import java.util.List;

public interface DeltaExtractor<R extends ReferenceDataDelta, T extends ProductReferenceData> {

	R getDelta(final List<? extends T> currentReferenceData, final List<? extends T> newReferenceData);

	DeltaWithStats<R> getDeltaWithStats(final List<? extends T> currentReferenceData, final List<? extends T> newReferenceData);

}
