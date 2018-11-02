package com.marksandspencer.extractor.cache;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

@Component
public class FlexibleAttributeCache  implements ApplicationListener<ApplicationReadyEvent>, ReferenceDataCache {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public void refresh() {
        logger.info("NOP. Flexible attribute cache are not supported yet.");
    }

    @Override
    public void clear() {
        logger.info("NOP. Flexible attribute cache are not supported yet.");
    }

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        logger.info("NOP. Flexible attribute cache are not supported yet.");
    }

}
