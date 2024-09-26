package com.marksandspencer.extractor.handler.referencedata.event;

import com.marksandspencer.extractor.domain.event.Event;
import com.marksandspencer.extractor.domain.event.ReferenceDataDeltaEvent;
import com.marksandspencer.extractor.domain.persistence.referencedata.ReferenceDataType;
import com.marksandspencer.extractor.domain.referencedata.delta.ReferenceDataDelta;
import com.marksandspencer.extractor.kafka.KafkaMessageSender;
import com.marksandspencer.extractor.repository.referencedata.event.FailedReferenceDataDeltaEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static com.marksandspencer.extractor.domain.event.EventEnums.NOT_DEFINED;
import static com.marksandspencer.extractor.domain.event.EventEnums.PRODUCT_COLOUR_DELTA;
import static com.marksandspencer.extractor.domain.event.EventEnums.PRODUCT_PRIMARY_SIZE_DELTA;
import static com.marksandspencer.extractor.domain.event.EventEnums.PRODUCT_SECONDARY_SIZE_DELTA;
import static com.marksandspencer.extractor.domain.event.EventTypeEnum.UPDATE;

public abstract class AbstractReferenceDataDeltasEventHandler implements ReferenceDataDeltasEventHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("${kafka.referenceDataDeltaEvent.enabled}")
    private boolean refDataDeltaEventEnabled;

    private ReferenceDataType referenceDataType;

    private KafkaMessageSender kafkaMessageSender;

    private FailedReferenceDataDeltaEventRepository failedReferenceDataDeltaEventRepository;

    public AbstractReferenceDataDeltasEventHandler(final ReferenceDataType referenceDataType, KafkaMessageSender kafkaMessageSender, FailedReferenceDataDeltaEventRepository failedReferenceDataDeltaEventRepository) {
        this.referenceDataType = referenceDataType;
        this.kafkaMessageSender = kafkaMessageSender;
        this.failedReferenceDataDeltaEventRepository = failedReferenceDataDeltaEventRepository;
    }

    @Override
    public void process(ReferenceDataDelta referenceDataDelta) {
        if (refDataDeltaEventEnabled) {
            final Event referenceDataDeltasEvent = buildEvent(referenceDataType, referenceDataDelta);
            try {
                logger.info("Sending Reference Data Deltas Event to Kafka :" + referenceDataDeltasEvent.toString());
                kafkaMessageSender.sendMessage(referenceDataDeltasEvent);
            } catch (Exception e) {
                pushEventToBackoutCollection((ReferenceDataDeltaEvent) referenceDataDeltasEvent);
                logger.error("Error occurred while sending Reference Data Deltas Event : " + referenceDataDeltasEvent.toString());
                logger.error("Error : " + e.getStackTrace());
            }
        }
    }

    private ReferenceDataDeltaEvent buildEvent(final ReferenceDataType referenceDataType, final ReferenceDataDelta referenceDataDelta) {
        ReferenceDataDeltaEvent referenceDataDeltaEvent = new ReferenceDataDeltaEvent();
        UUID eventId = UUID.randomUUID();
        referenceDataDeltaEvent.setEventId(eventId.toString());
        referenceDataDeltaEvent.setEventName(getEventName(referenceDataType));
        referenceDataDeltaEvent.setEventType(UPDATE.value());
        referenceDataDeltaEvent.setEventTime(Instant.now());

        ReferenceDataDeltaEvent.EventMessage eventMessage = new ReferenceDataDeltaEvent.EventMessage();
        eventMessage.setReferenceDataDelta(referenceDataDelta);

        List<ReferenceDataDeltaEvent.EventMessage> eventMessageList = new ArrayList<>();
        eventMessageList.add(eventMessage);

        referenceDataDeltaEvent.setEventMessages(eventMessageList);

        return referenceDataDeltaEvent;
    }

    private String getEventName(final ReferenceDataType referenceDataType) {
        switch (referenceDataType) {
            case COLOUR:
                return PRODUCT_COLOUR_DELTA.value();
            case PRIMARY_SIZE:
                return PRODUCT_PRIMARY_SIZE_DELTA.value();
            case SECONDARY_SIZE:
                return PRODUCT_SECONDARY_SIZE_DELTA.value();
            default:
                return NOT_DEFINED.value();
        }
    }

    private void pushEventToBackoutCollection(ReferenceDataDeltaEvent referenceDataDeltaEvent) {
        failedReferenceDataDeltaEventRepository.save(referenceDataDeltaEvent);
    }
}