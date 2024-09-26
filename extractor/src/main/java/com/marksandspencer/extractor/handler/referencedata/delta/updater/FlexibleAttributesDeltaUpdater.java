package com.marksandspencer.extractor.handler.referencedata.delta.updater;

import com.marksandspencer.extractor.domain.referencedata.delta.ReferenceDataDelta;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class FlexibleAttributesDeltaUpdater implements ReferenceDataDeltaUpdater {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public void updateDelta(final ReferenceDataDelta delta) {
        logger.info("NOP. Flexible attribute Delta Updater are not supported yet.");
    }
}