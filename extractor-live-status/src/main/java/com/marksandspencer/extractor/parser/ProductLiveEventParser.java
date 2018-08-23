package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.ProductLiveEvent;
import com.marksandspencer.extractor.domain.persistence.LiveProduct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ProductLiveEventParser {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public LiveProduct parseEventToLiveProductEntity(final ProductLiveEvent productLiveEvent) {
        try {
            final ProductLiveEvent.EventMessage eventMessage = productLiveEvent.getEventMessages().get(0);
            final LiveProduct liveProduct = new LiveProduct();
            liveProduct.setProductId(eventMessage.getProductId());
            liveProduct.setAssortmentListType(eventMessage.getAssortmentListType());
            liveProduct.setStatus(eventMessage.getStatus());
            liveProduct.setVersion(eventMessage.getVersion());
            liveProduct.setLastUpdatedSource(eventMessage.getLastUpdatedSource());
            liveProduct.setEventTime(productLiveEvent.getEventTime());
            return liveProduct;
        } catch (Exception e) {
            logger.error("Event could not be parsed to entity", e);
            throw e;
        }
    }

}