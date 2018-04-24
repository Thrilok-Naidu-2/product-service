package com.marksandspencer.extractor.handler.referencedata.dataprocessor;

import com.marksandspencer.extractor.domain.mq.I0022Message;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class FlexibleAttributesDataProcessor implements ReferenceDataProcessor {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Override
	public void processData(final I0022Message i0022Message) {
		logger.info("NOP. Product flexible attributes are not supported yet.");
	}
}
