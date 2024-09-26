package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.event.ReferenceDataDeltaEvent;
import com.marksandspencer.extractor.domain.referencedata.delta.ReferenceDataDelta;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static com.marksandspencer.extractor.domain.event.EventEnums.PRODUCT_COLOUR_DELTA;
import static com.marksandspencer.extractor.domain.event.EventEnums.PRODUCT_PRIMARY_SIZE_DELTA;
import static com.marksandspencer.extractor.domain.event.EventEnums.PRODUCT_SECONDARY_SIZE_DELTA;
import static com.marksandspencer.extractor.domain.event.EventTypeEnum.UPDATE;
import static com.marksandspencer.extractor.factory.ReferenceDataDeltaFactory.getDefaultColourDelta;
import static com.marksandspencer.extractor.factory.ReferenceDataDeltaFactory.getDefaultSizeDelta;

public class ReferenceDataDeltaEventFactory {

    public static ReferenceDataDeltaEvent buildPrimarySizeReferenceDataDeltaEvent() {
        return buildReferenceDataDeltaEvent(PRODUCT_PRIMARY_SIZE_DELTA.value(), getDefaultSizeDelta());
    }

    public static ReferenceDataDeltaEvent buildSecondarySizeReferenceDataDeltaEvent() {
        return buildReferenceDataDeltaEvent(PRODUCT_SECONDARY_SIZE_DELTA.value(), getDefaultSizeDelta());
    }

    public static ReferenceDataDeltaEvent buildColourReferenceDataDeltaEvent() {
        return buildReferenceDataDeltaEvent(PRODUCT_COLOUR_DELTA.value(), getDefaultColourDelta());
    }

    public static ReferenceDataDeltaEvent buildInvalidReferenceDataDeltaEvent() {
        return buildReferenceDataDeltaEvent("", getDefaultSizeDelta());
    }

    private static ReferenceDataDeltaEvent buildReferenceDataDeltaEvent(String eventName, ReferenceDataDelta referenceDataDelta) {
        ReferenceDataDeltaEvent referenceDataDeltaEvent = new ReferenceDataDeltaEvent();
        referenceDataDeltaEvent.setEventId(UUID.randomUUID().toString());
        referenceDataDeltaEvent.setEventName(eventName);
        referenceDataDeltaEvent.setEventType(UPDATE.value());
        referenceDataDeltaEvent.setEventTime(Instant.now());
        List<ReferenceDataDeltaEvent.EventMessage> eventMessages = new ArrayList<>();
        ReferenceDataDeltaEvent.EventMessage eventMessage = new ReferenceDataDeltaEvent.EventMessage();
        eventMessage.setReferenceDataDelta(referenceDataDelta);
        eventMessages.add(eventMessage);
        referenceDataDeltaEvent.setEventMessages(eventMessages);

        return referenceDataDeltaEvent;
    }
}
