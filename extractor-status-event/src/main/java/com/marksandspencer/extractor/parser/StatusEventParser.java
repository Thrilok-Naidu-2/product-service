package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.ProductStatusEvent;
import com.marksandspencer.extractor.domain.persistence.StatusEventEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

@Component
public class StatusEventParser {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public StatusEventEntity parseEventToStatusEventEntity(final ProductStatusEvent productStatusEvent) {
        try {
            final ProductStatusEvent.EventMessage eventMessage = productStatusEvent.getEventMessages().get(0);
            StatusEventEntity statusEventEntity = new StatusEventEntity();
            statusEventEntity.setEventId(productStatusEvent.getEventId());
            statusEventEntity.setProductId(eventMessage.getProductId());
            statusEventEntity.setAssortmentListType(eventMessage.getAssortmentListType());
            statusEventEntity.setStatus(eventMessage.getStatus());
            statusEventEntity.setVersion(eventMessage.getVersion());
            statusEventEntity.setLastUpdatedSource(eventMessage.getLastUpdatedSource());
            statusEventEntity.setEventTime(productStatusEvent.getEventTime());
            statusEventEntity.setOffset(MDC.get("offset"));
            return statusEventEntity;
        } catch (Exception e) {
            logger.error("Event could not be parsed to entity", e);
            throw e;
        }
    }

}