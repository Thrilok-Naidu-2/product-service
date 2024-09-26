package com.marksandspencer.extractor.handler.referencedata.delta.extractor;

import com.marksandspencer.extractor.domain.persistence.referencedata.FlexibleAttribute;
import com.marksandspencer.extractor.domain.referencedata.delta.DeltaWithStats;
import com.marksandspencer.extractor.domain.referencedata.delta.FlexibleAttributesDelta;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class FlexibleAttributesDeltaExtractor implements DeltaExtractor<FlexibleAttributesDelta, FlexibleAttribute> {

    @Override
    public DeltaWithStats<FlexibleAttributesDelta> getDeltaWithStats(final List<? extends FlexibleAttribute> currentReferenceData, final List<? extends FlexibleAttribute> newReferenceData) {
        return new DeltaWithStats<>(currentReferenceData.size(), newReferenceData.size(), null);
    }

}