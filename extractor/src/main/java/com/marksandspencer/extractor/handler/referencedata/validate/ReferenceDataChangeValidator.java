package com.marksandspencer.extractor.handler.referencedata.validate;

import com.marksandspencer.extractor.domain.referencedata.delta.DeltaWithStats;
import com.marksandspencer.extractor.domain.referencedata.delta.ReferenceDataDelta;
import com.marksandspencer.extractor.exception.ReferenceDataProcessingException;

//TODO this is just a pseudo implementation to indicate the purpose of the class
//TODO May be suitable to plug in here the check of the num of updatable product threashold as well
public class ReferenceDataChangeValidator<T extends ReferenceDataDelta> {

	//TODO this should be configurable, may be per subclass
	private int maxChangePercentage;

	public ReferenceDataChangeValidator() {
	}

	public ReferenceDataChangeValidator(final int maxChangePercentage) {
		this.maxChangePercentage = maxChangePercentage;
	}

	public void validate(DeltaWithStats<T> deltaWithStats) {

		if (deltaWithStats.getOrigCount() == 0) {
			//Pass it to enable initial load of reference data
			return;
		}

		if (exceededMaxChangePercentage(deltaWithStats)) {
			throw new ReferenceDataProcessingException("Reference data delta has exceeded the threshold percentage ");
		}
	}

	private boolean exceededMaxChangePercentage(DeltaWithStats<T> deltaWithStats) {
		return ((deltaWithStats.getTotalChangeCount() / deltaWithStats.getOrigCount()) * 100) > maxChangePercentage;
	}

}