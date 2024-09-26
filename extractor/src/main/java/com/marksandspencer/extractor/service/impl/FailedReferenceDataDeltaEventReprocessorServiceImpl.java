package com.marksandspencer.extractor.service.impl;

import com.marksandspencer.extractor.domain.event.ReferenceDataDeltaEvent;
import com.marksandspencer.extractor.kafka.KafkaMessageSender;
import com.marksandspencer.extractor.repository.referencedata.event.FailedReferenceDataDeltaEventRepository;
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
public class FailedReferenceDataDeltaEventReprocessorServiceImpl implements FailedEventReprocessorService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final FailedReferenceDataDeltaEventRepository failedReferenceDataDeltaEventRepository;

    private final KafkaMessageSender kafkaMessageSender;

    @Autowired
    public FailedReferenceDataDeltaEventReprocessorServiceImpl(FailedReferenceDataDeltaEventRepository failedReferenceDataDeltaEventRepository, KafkaMessageSender kafkaMessageSender) {
        this.failedReferenceDataDeltaEventRepository = failedReferenceDataDeltaEventRepository;
        this.kafkaMessageSender = kafkaMessageSender;
    }

    @Override
    public void reprocessFailedEvents() {
        logger.info("Start job - FailedReferenceDataDeltaEventReprocessor");
        Pageable pageable = PageRequest.of(0, 100);
        Page<ReferenceDataDeltaEvent> failedReferenceDataDeltaEvents;
        do {
            failedReferenceDataDeltaEvents = failedReferenceDataDeltaEventRepository.findAll(pageable);
            if (hasMoreEventsToBeReprocessed(failedReferenceDataDeltaEvents)) {
                failedReferenceDataDeltaEvents.getContent().forEach(this::resendReferenceDataDeltaEventToKafka);
            }
        } while (hasMoreEventsToBeReprocessed(failedReferenceDataDeltaEvents));
        logger.info("End job - FailedReferenceDataDeltaEventReprocessor");
    }

    private void resendReferenceDataDeltaEventToKafka(ReferenceDataDeltaEvent failedReferenceDataDeltaEvent) {
        MDC.put("eventId", failedReferenceDataDeltaEvent.getEventId());
        try {
            kafkaMessageSender.sendMessage(failedReferenceDataDeltaEvent);
            failedReferenceDataDeltaEventRepository.delete(failedReferenceDataDeltaEvent);
        } catch (Exception e) {
            logger.error("Re-processing event failed.", e);
        } finally {
            MDC.remove("eventId");
        }
    }

    private boolean hasMoreEventsToBeReprocessed(Page<ReferenceDataDeltaEvent> failedReferenceDataDeltaEvents) {
        return failedReferenceDataDeltaEvents != null && failedReferenceDataDeltaEvents.getTotalElements() > 0;
    }
}