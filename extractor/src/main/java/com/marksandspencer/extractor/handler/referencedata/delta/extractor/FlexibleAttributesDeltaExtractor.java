package com.marksandspencer.extractor.handler.referencedata.delta.extractor;

import com.marksandspencer.extractor.domain.persistence.referencedata.FlexibleAttribute;
import com.marksandspencer.extractor.domain.referencedata.delta.DeltaWithStats;
import com.marksandspencer.extractor.domain.referencedata.delta.FlexibleAttributesDelta;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class FlexibleAttributesDeltaExtractor implements DeltaExtractor<FlexibleAttributesDelta, FlexibleAttribute> {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Override
	public FlexibleAttributesDelta getDelta(final List<? extends FlexibleAttribute> currentReferenceData, final List<? extends FlexibleAttribute> newReferenceData) {

		logger.info("NOP. Flexible attribute Delta Extractor is not supported yet.");

		return null;
	}

	@Override
	public DeltaWithStats<FlexibleAttributesDelta> getDeltaWithStats(final List<? extends FlexibleAttribute> currentReferenceData, final List<? extends FlexibleAttribute> newReferenceData) {
		logger.info("NOP. Flexible attribute Delta Extractor is not supported yet.");

		return null;
	}

}
