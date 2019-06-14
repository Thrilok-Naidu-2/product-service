package com.marksandspencer.extractor.handler.referencedata.validate;

import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class SecondarySizesChangeValidator extends ReferenceDataChangeValidator<SizesDelta> {

	public SecondarySizesChangeValidator(@Value("${referenceDataDeltaThreshold.secondarySize}") Integer secondarySizeReferenceDataDeltaThreshold) {
		super(secondarySizeReferenceDataDeltaThreshold);
	}
}