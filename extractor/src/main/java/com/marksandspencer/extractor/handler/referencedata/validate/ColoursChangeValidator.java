package com.marksandspencer.extractor.handler.referencedata.validate;

import com.marksandspencer.extractor.domain.referencedata.delta.ColoursDelta;
import com.marksandspencer.extractor.domain.referencedata.delta.DeltaWithStats;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ColoursChangeValidator extends ReferenceDataChangeValidator<ColoursDelta> {

	public ColoursChangeValidator(@Value("${referenceDataDelta.maxChangePercentage.colour}") Integer colourDeltaMaxChangePercentage) {
		super(colourDeltaMaxChangePercentage);
	}

	@Override
	protected int getChangeCount(final DeltaWithStats<ColoursDelta> deltaWithStats) {
		return deltaWithStats.getDelta() == null ? 0 : deltaWithStats.getDelta().getColoursAdded().size() + deltaWithStats.getDelta().getColoursRemoved().size();
	}
}