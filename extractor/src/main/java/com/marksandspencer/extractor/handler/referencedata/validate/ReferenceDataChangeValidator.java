package com.marksandspencer.extractor.handler.referencedata.validate;

import com.marksandspencer.extractor.domain.referencedata.delta.DeltaWithStats;
import com.marksandspencer.extractor.domain.referencedata.delta.ReferenceDataDelta;

//TODO this is just a pseudo implementation to indicate the purpose of the class
//TODO May be suitable to plug in here the check of the num of updatable product threashold as well
public class ReferenceDataChangeValidator<T extends ReferenceDataDelta> {

	//TODO this should be configurable, may be per subclass
	private int maxChangePercentage;

	public void validate(DeltaWithStats<T> deltaWithStats) {

		if (deltaWithStats != null && deltaWithStats.getOrigCount() == 0) {
			//Pass it to enable initial load of reference data
			return;
		}

		if (exceededMaxChangePercentage(deltaWithStats)) {
			//throw exception
		}

	}

	private boolean exceededMaxChangePercentage(DeltaWithStats<T> deltaWithStats) {
		//TODO implement
		return false;
	}

}
