package com.marksandspencer.extractor.handler.referencedata.bulkupdate;

import com.marksandspencer.extractor.domain.referencedata.delta.ColoursDelta;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ColoursBulkUpdater {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	public void update(ColoursDelta delta) {

		//TODO: to be implemented in MFS-1321. Remove delta info log if not needed.

		logger.info("Colours delta: " + delta);
	}

}
