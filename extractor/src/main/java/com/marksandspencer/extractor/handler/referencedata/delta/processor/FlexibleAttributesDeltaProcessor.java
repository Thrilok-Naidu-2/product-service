package com.marksandspencer.extractor.handler.referencedata.delta.processor;

import com.marksandspencer.extractor.domain.referencedata.delta.FlexibleAttributesDelta;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class FlexibleAttributesDeltaProcessor implements ReferenceDataDeltaProcessor<FlexibleAttributesDelta> {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public void processDelta(final FlexibleAttributesDelta delta) {
        logger.info("NOP. Flexible attribute Delta Processor are not supported yet.");
    }

}
