package com.marksandspencer.extractor.handler.referencedata.delta.processor;

import com.marksandspencer.extractor.domain.persistence.referencedata.FlexibleAttribute;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class FlexibleAttributesDeltaProcessor implements ReferenceDataDeltaProcessor<FlexibleAttribute> {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Override
	public void processDelta(final List<FlexibleAttribute> currentReferenceData, final List<FlexibleAttribute> newReferenceData) {
		logger.info("NOP. Flexible attribute Delta Processor are not supported yet.");
	}

}
