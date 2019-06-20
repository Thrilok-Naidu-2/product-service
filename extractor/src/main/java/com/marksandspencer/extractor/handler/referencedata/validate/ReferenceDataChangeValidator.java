package com.marksandspencer.extractor.handler.referencedata.validate;

import com.marksandspencer.extractor.domain.referencedata.delta.DeltaWithStats;
import com.marksandspencer.extractor.domain.referencedata.delta.ReferenceDataDelta;
import com.marksandspencer.extractor.exception.ReferenceDataProcessingException;

public abstract class ReferenceDataChangeValidator<T extends ReferenceDataDelta> {

	/*Keeping maxChangePercentage as a public member because we need to set it using ReflectionUtils in the acceptance tests*/
	public int maxChangePercentage;

	public ReferenceDataChangeValidator() {
	}

	public ReferenceDataChangeValidator(final int maxChangePercentage) {
		this.maxChangePercentage = maxChangePercentage;
	}

	public void validate(DeltaWithStats<T> deltaWithStats) {
		if (deltaWithStats == null || deltaWithStats.getDelta() == null || deltaWithStats.getNewCount() == 0) {
			throw new ReferenceDataProcessingException("No change in reference data to process");
		}
		if (deltaWithStats.getOrigCount() == 0) {
			return;
		}
		if (exceededMaxChangePercentage(deltaWithStats)) {
			throw new ReferenceDataProcessingException("Reference data delta has exceeded the threshold percentage");
		}
	}

	private boolean exceededMaxChangePercentage(DeltaWithStats<T> deltaWithStats) {
		return ((getChangeCount(deltaWithStats) * 100) / deltaWithStats.getOrigCount()) >= maxChangePercentage;
	}

	protected abstract int getChangeCount(DeltaWithStats<T> deltaWithStats);
}