package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.ProductStatusEvent;
import com.marksandspencer.extractor.domain.persistence.StatusEventEntity;
import com.marksandspencer.extractor.parser.StatusEventParser;
import com.marksandspencer.extractor.repository.StatusEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


@Component
public class StatusEventHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private StatusEventRepository statusEventRepository;

    @Autowired
    private StatusEventParser statusEventParser;

    public void processEvent(final ProductStatusEvent productStatusEvent) {
        final StatusEventEntity statusEventEntity = statusEventParser.parseEventToStatusEventEntity(productStatusEvent);

        MDC.put("eventId", statusEventEntity.getEventId());
        saveOrRemoveProductStatusEvent(statusEventEntity);

    }

    private void saveOrRemoveProductStatusEvent(StatusEventEntity statusEventEntity) {
        StatusEventEntity firstStatusEventEntity = statusEventRepository.findByProductIdAndStatus(statusEventEntity.getProductId(), statusEventEntity.getStatus());

        if (firstStatusEventEntity == null || firstStatusEventEntity.getLastUpdatedSource().isAfter(statusEventEntity.getLastUpdatedSource())) {
            saveProductStatusEvent(statusEventEntity);
            if (firstStatusEventEntity != null) {
                statusEventRepository.delete(firstStatusEventEntity);
                logger.info("Older date StatusEvent saved, deleting event Id " + firstStatusEventEntity.getEventId());
            }
        } else {
            logger.info("Skipping StatusEvent, existing event date:{} and eventId:{}, current event date:{} and eventId:{}",
                    firstStatusEventEntity.getLastUpdatedSource().toString(),
                    firstStatusEventEntity.getEventId(),
                    statusEventEntity.getLastUpdatedSource(),
                    statusEventEntity.getEventId());
        }
    }

    private void saveProductStatusEvent(final StatusEventEntity statusEventEntity) {
        try {
            statusEventRepository.save(statusEventEntity);
        } catch (Exception e) {
            logger.error("StatusEvent entity could not be saved", e);
        }
    }

    public StatusEventHandler(final StatusEventRepository statusEventRepository, final StatusEventParser statusEventParser) {
        this.statusEventRepository = statusEventRepository;
        this.statusEventParser = statusEventParser;
    }
}
