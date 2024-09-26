package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.event.ReferenceDataDeltaEvent;
import com.marksandspencer.extractor.domain.referencedata.delta.ReferenceDataDelta;
import com.marksandspencer.extractor.exception.ReferenceDataDeltaEventException;
import com.marksandspencer.extractor.handler.referencedata.delta.updater.ColoursDeltaUpdater;
import com.marksandspencer.extractor.handler.referencedata.delta.updater.PrimarySizesDeltaUpdater;
import com.marksandspencer.extractor.handler.referencedata.delta.updater.ReferenceDataDeltaUpdater;
import com.marksandspencer.extractor.handler.referencedata.delta.updater.SecondarySizesDeltaUpdater;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import static org.springframework.util.CollectionUtils.isEmpty;

@Component
public class ReferenceDataDeltaEventMessageHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private static final String PRODUCT_COLOUR_DELTA = "ProductColourDelta";

    private static final String PRODUCT_PRIMARY_SIZE_DELTA = "ProductPrimarySizeDelta";

    private static final String PRODUCT_SECONDARY_SIZE_DELTA = "ProductSecondarySizeDelta";

    @Autowired
    private KafkaMessageParser kafkaMessageParser;

    @Autowired
    private ColoursDeltaUpdater coloursDeltaUpdater;

    @Autowired
    private PrimarySizesDeltaUpdater primarySizesDeltaUpdater;

    @Autowired
    private SecondarySizesDeltaUpdater secondarySizesDeltaUpdater;

    public void process(final ConsumerRecord<?, ?> record) throws Exception {
        try {
            ReferenceDataDeltaEvent referenceDataDeltaEvent = kafkaMessageParser.parseReferenceDataDeltaEvent(record);
            process(referenceDataDeltaEvent);
        } catch (Exception e) {
            logger.error("Processing ReferenceDataDelta message failed.", e);
            throw e;
        } finally {
            MDC.clear();
        }
    }

    private void process(final ReferenceDataDeltaEvent referenceDataDeltaEvent) throws Exception {
        logWithEventId(referenceDataDeltaEvent);
        ReferenceDataDeltaUpdater referenceDataDeltaUpdater = getReferenceDataDeltaUpdater(referenceDataDeltaEvent.getEventName());
        logger.info("Processing ReferenceDataDelta message. Reference data type : {}", referenceDataDeltaEvent.getEventName());
        referenceDataDeltaUpdater.updateDelta(getReferenceDataDelta(referenceDataDeltaEvent));
    }

    private void logWithEventId(final ReferenceDataDeltaEvent referenceDataDeltaEvent) {
        if (referenceDataDeltaEvent != null) {
            String eventId = referenceDataDeltaEvent.getEventId();
            MDC.put("eventId", eventId);
        }
    }

    private ReferenceDataDeltaUpdater getReferenceDataDeltaUpdater(final String eventName) {
        switch (eventName) {
            case PRODUCT_COLOUR_DELTA:
                return coloursDeltaUpdater;
            case PRODUCT_PRIMARY_SIZE_DELTA:
                return primarySizesDeltaUpdater;
            case PRODUCT_SECONDARY_SIZE_DELTA:
                return secondarySizesDeltaUpdater;
            default:
                throw new ReferenceDataDeltaEventException("Invalid reference data delta event type");
        }
    }

    private ReferenceDataDelta getReferenceDataDelta(final ReferenceDataDeltaEvent referenceDataDeltaEvent) {
        if (isEmpty(referenceDataDeltaEvent.getEventMessages()) || referenceDataDeltaEvent.getEventMessages().get(0).getReferenceDataDelta() == null) {
            throw new ReferenceDataDeltaEventException("No reference data deltas found in reference data delta event message");
        }

        return referenceDataDeltaEvent.getEventMessages().get(0).getReferenceDataDelta();
    }
}