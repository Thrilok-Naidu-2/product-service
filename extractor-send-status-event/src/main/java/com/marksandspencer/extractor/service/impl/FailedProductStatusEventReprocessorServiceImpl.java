package com.marksandspencer.extractor.service.impl;

import com.marksandspencer.extractor.domain.event.EventEnums;
import com.marksandspencer.extractor.domain.event.ProductStatusEvent;
import com.marksandspencer.extractor.kafka.KafkaMessageSender;
import com.marksandspencer.extractor.logging.ProductLoggingConstants;
import com.marksandspencer.extractor.repository.FailedProductStatusEventRepository;
import com.marksandspencer.extractor.service.FailedEventReprocessorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class FailedProductStatusEventReprocessorServiceImpl implements FailedEventReprocessorService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final FailedProductStatusEventRepository failedProductStatusEventRepository;

    private final KafkaMessageSender kafkaMessageSender;

    @Autowired
    public FailedProductStatusEventReprocessorServiceImpl(FailedProductStatusEventRepository failedProductStatusEventRepository, KafkaMessageSender kafkaMessageSender) {
        this.failedProductStatusEventRepository = failedProductStatusEventRepository;
        this.kafkaMessageSender = kafkaMessageSender;
    }

    @Override
    public void reprocessFailedEvents() {
        logger.info("Start job - FailedProductStatusEventReprocessor");
        Pageable pageable = PageRequest.of(0, 100);
        Page<ProductStatusEvent> failedProductStatusEvents;
        do {
            failedProductStatusEvents = failedProductStatusEventRepository.findByEventName(EventEnums.PRODUCT_STATUS_EVENT.value(), pageable);
            if (hasMoreEventsToBeReprocessed(failedProductStatusEvents)) {
                failedProductStatusEvents.getContent().forEach(this::resendProductStatusEventToKafka);
            }
        } while (hasMoreEventsToBeReprocessed(failedProductStatusEvents));
        logger.info("End job - FailedProductStatusEventReprocessor");
    }

    private void resendProductStatusEventToKafka(ProductStatusEvent failedProductStatusEvent) {
        MDC.put(ProductLoggingConstants.LOGGING_FIELD_EVENTID, failedProductStatusEvent.getEventId());
        try {
            kafkaMessageSender.sendMessage(failedProductStatusEvent);
            failedProductStatusEventRepository.delete(failedProductStatusEvent);
        } catch (Exception e) {
            logger.error("Re-processing event failed.", e);
        } finally {
            MDC.remove(ProductLoggingConstants.LOGGING_FIELD_EVENTID);
        }
    }

    private boolean hasMoreEventsToBeReprocessed(Page<ProductStatusEvent> failedProductStatusEvents) {
        return failedProductStatusEvents != null && failedProductStatusEvents.getTotalElements() > 0;
    }
}