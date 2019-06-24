package com.marksandspencer.extractor.handler.referencedata.validate;

import com.marksandspencer.extractor.domain.referencedata.delta.DeltaWithStats;
import com.marksandspencer.extractor.domain.referencedata.delta.FlexibleAttributesDelta;
import org.springframework.stereotype.Component;

@Component
public class FlexibleAttributesChangeValidator extends ReferenceDataChangeValidator<FlexibleAttributesDelta> {

	public FlexibleAttributesChangeValidator() {
		super(0, 0, null, null, null);
	}

	@Override
	public void validate(DeltaWithStats<FlexibleAttributesDelta> deltaWithStats) {
		//NOP. We do not validate flexible attributes atm, because we do not update them either.
	}

	@Override
	protected int getChangeCount(final DeltaWithStats<FlexibleAttributesDelta> deltaWithStats) {
		//NOP. We do not validate flexible attributes atm, because we do not update them either.
		return 0;
	}
}