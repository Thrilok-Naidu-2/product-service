package com.marksandspencer.extractor.handler.referencedata.validate;

import com.marksandspencer.extractor.domain.referencedata.delta.ColoursDelta;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ColoursChangeValidator extends ReferenceDataChangeValidator<ColoursDelta> {

	public ColoursChangeValidator(@Value("${referenceDataDelta.maxChangePercentage.colour}") Integer colourDeltaMaxChangePercentage) {
		super(colourDeltaMaxChangePercentage);
	}
}