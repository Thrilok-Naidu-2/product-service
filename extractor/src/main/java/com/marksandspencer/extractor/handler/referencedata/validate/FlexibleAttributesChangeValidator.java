package com.marksandspencer.extractor.handler.referencedata.validate;

import com.marksandspencer.extractor.domain.referencedata.delta.DeltaWithStats;
import com.marksandspencer.extractor.domain.referencedata.delta.FlexibleAttributesDelta;
import com.marksandspencer.extractor.exception.ReferenceDataValidationException;
import org.springframework.stereotype.Component;

@Component
public class FlexibleAttributesChangeValidator extends ReferenceDataChangeValidator<FlexibleAttributesDelta> {

    public FlexibleAttributesChangeValidator() {
        super(0, 0, null, null, "Flexible Attributes");
    }

    @Override
    public void validate(DeltaWithStats<FlexibleAttributesDelta> deltaWithStats) {
        if (deltaWithStats == null  || deltaWithStats.getNewCount() == 0) {
            throw new ReferenceDataValidationException("No reference data to process");
        }
    }

    @Override
    protected int getChangeCount(final DeltaWithStats<FlexibleAttributesDelta> deltaWithStats) {
        //NOP. We do not validate flexible attributes atm, because we do not update them either.
        return 0;
    }
}