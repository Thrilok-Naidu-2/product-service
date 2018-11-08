package com.marksandspencer.extractor.handler.referencedata.delta;

import com.marksandspencer.extractor.domain.persistence.referencedata.FlexibleAttribute;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class FlexibleAttributesDeltaUpdater implements ReferenceDataDeltaUpdater<FlexibleAttribute> {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Override
	public void updateDelta(final List<FlexibleAttribute> currentReferenceData, final List<FlexibleAttribute> newReferenceData) {
		logger.info("NOP. Flexible attribute Delta Updater are not supported yet.");
	}
}
