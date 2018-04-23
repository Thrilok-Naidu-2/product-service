package com.marksandspencer.extractor.handler.referencedata.bulkupdate;

import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class AbstractSizesBulkUpdater implements SizesBulkUpdater {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Override
	public void update(SizesDelta delta) {

		//TODO: to be implemented in MFS-1321. Remove delta info log if not needed.

		logger.info("Sizes delta: " + delta);
	}

}
