package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.ProductStatusChangeEvent;
import com.marksandspencer.extractor.domain.persistence.StatusChangeEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class StatusChangeParser {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public StatusChangeEntity parseEventToLiveProductEntity(final ProductStatusChangeEvent productStatusChangeEvent) {
        try {
            final ProductStatusChangeEvent.EventMessage eventMessage = productStatusChangeEvent.getEventMessages().get(0);
            final StatusChangeEntity statusChangeEntity = new StatusChangeEntity();
            statusChangeEntity.setEventId(productStatusChangeEvent.getEventId());
            statusChangeEntity.setProductId(eventMessage.getProductId());
            statusChangeEntity.setAssortmentListType(eventMessage.getAssortmentListType());
            statusChangeEntity.setStatus(eventMessage.getStatus());
            statusChangeEntity.setVersion(eventMessage.getVersion());
            statusChangeEntity.setLastUpdatedSource(eventMessage.getLastUpdatedSource());
            statusChangeEntity.setEventTime(productStatusChangeEvent.getEventTime());
            return statusChangeEntity;
        } catch (Exception e) {
            logger.error("Event could not be parsed to entity", e);
            throw e;
        }
    }

}