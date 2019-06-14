package com.marksandspencer.extractor.handler.referencedata.validate;

import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class PrimarySizesChangeValidator extends ReferenceDataChangeValidator<SizesDelta> {

	public PrimarySizesChangeValidator(@Value("${referenceDataDeltaThreshold.primarySize}") int primarySizeReferenceDataDeltaThreshold) {
		super(primarySizeReferenceDataDeltaThreshold);
	}
}