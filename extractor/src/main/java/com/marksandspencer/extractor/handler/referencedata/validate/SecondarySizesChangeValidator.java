package com.marksandspencer.extractor.handler.referencedata.validate;

import com.marksandspencer.extractor.domain.referencedata.delta.DeltaWithStats;
import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class SecondarySizesChangeValidator extends ReferenceDataChangeValidator<SizesDelta> {

	public SecondarySizesChangeValidator(@Value("${referenceDataDelta.maxChangePercentage.secondarySize}") Integer secondarySizesMaxChangePercentage) {
		super(secondarySizesMaxChangePercentage);
	}

	@Override
	protected int getChangeCount(final DeltaWithStats<SizesDelta> deltaWithStats) {
		return deltaWithStats.getDelta() == null ? 0 : deltaWithStats.getDelta().getSizesAdded().size() + deltaWithStats.getDelta().getSizesRemoved().size();
	}
}