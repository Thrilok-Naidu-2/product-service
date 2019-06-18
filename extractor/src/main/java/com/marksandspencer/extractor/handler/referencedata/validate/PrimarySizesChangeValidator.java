package com.marksandspencer.extractor.handler.referencedata.validate;

import com.marksandspencer.extractor.domain.referencedata.delta.DeltaWithStats;
import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class PrimarySizesChangeValidator extends ReferenceDataChangeValidator<SizesDelta> {

	public PrimarySizesChangeValidator(@Value("${referenceDataDelta.maxChangePercentage.primarySize}") int primarySizesMaxChangePercentage) {
		super(primarySizesMaxChangePercentage);
	}

	@Override
	protected int getChangeCount(final DeltaWithStats<SizesDelta> deltaWithStats) {
		return deltaWithStats.getDelta() == null ? 0 : deltaWithStats.getDelta().getSizesAdded().size() + deltaWithStats.getDelta().getSizesRemoved().size();
	}
}