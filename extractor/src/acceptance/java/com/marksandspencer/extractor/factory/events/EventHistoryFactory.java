package com.marksandspencer.extractor.factory.events;

import com.marksandspencer.kafkaeventhub.domain.enums.ChangeTypeEnums;
import com.marksandspencer.kafkaeventhub.domain.eventintegrity.ChangeEventSummary;
import com.marksandspencer.kafkaeventhub.domain.eventintegrity.EventHistory;

public class EventHistoryFactory {

    public static final String EVENT_TYPE = "ProductFoods";

    public static final int LAST_PROCESSED_OFFSET = 50;

    public static final String ELEMENT_ID = "12345";

    public static final ChangeTypeEnums CHANGE_TYPE = ChangeTypeEnums.UPDATE;

    private static final ChangeEventSummary EVENT_SUMMARY = new ChangeEventSummary(ELEMENT_ID, CHANGE_TYPE);

    public static EventHistory buildEventHistory() {
        final EventHistory eventHistory = new EventHistory(EVENT_TYPE, LAST_PROCESSED_OFFSET);
        eventHistory.addEventSummary(EVENT_SUMMARY);

        return eventHistory;
    }

}
