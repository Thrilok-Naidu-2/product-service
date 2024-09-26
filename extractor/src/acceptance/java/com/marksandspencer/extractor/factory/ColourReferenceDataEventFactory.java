package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.event.ReferenceDataDeltaEvent;
import com.marksandspencer.extractor.domain.persistence.referencedata.Colour;
import com.marksandspencer.extractor.domain.referencedata.delta.ColoursDelta;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.marksandspencer.extractor.domain.event.EventEnums.PRODUCT_COLOUR_DELTA;
import static com.marksandspencer.extractor.domain.event.EventTypeEnum.UPDATE;
import static com.marksandspencer.extractor.domain.persistence.referencedata.ColourFactory.colour;
import static com.marksandspencer.extractor.domain.persistence.referencedata.ColourFactory.colourDescription;

public class ColourReferenceDataEventFactory {

    private static final String COLOUR_1_CODE = "G3";

    private static final String COLOUR_2_CODE = "JG";

    private static final String DEFAULT_COLOUR_1_DESCRIPTION = "DARK LILAC";

    private static final String DEFAULT_COLOUR_2_DESCRIPTION = "DARK AQUA";

    private static final String CHANGED_COLOUR_1_DESCRIPTION = "DARK LILAC 2";

    private static final String CHANGED_COLOUR_2_DESCRIPTION = "DARK AQUA 2";

    private static final String DEFAULT_COLOUR_1_DESCRIPTION_ID = "000584";

    private static final String DEFAULT_COLOUR_2_DESCRIPTION_ID = "000002";

    private static final String LANG_CODE_EN = "EN";

    public static ReferenceDataDeltaEvent getAddedColourReferenceDataEvent() {
        Map<String, Colour> coloursAdded = new HashMap<>();
        coloursAdded.put(COLOUR_1_CODE, colour(COLOUR_1_CODE, colourDescription(LANG_CODE_EN, DEFAULT_COLOUR_1_DESCRIPTION, DEFAULT_COLOUR_1_DESCRIPTION_ID)));
        coloursAdded.put(COLOUR_2_CODE, colour(COLOUR_2_CODE, colourDescription(LANG_CODE_EN, DEFAULT_COLOUR_2_DESCRIPTION, DEFAULT_COLOUR_2_DESCRIPTION_ID)));

        return getColourReferenceDataDeltaEvent(coloursAdded, Collections.emptyMap(), Collections.emptyMap());
    }

    public static ReferenceDataDeltaEvent getRemovedColourReferenceDataEvent() {
        Map<String, Colour> coloursRemoved = new HashMap<>();
        coloursRemoved.put(COLOUR_1_CODE, colour(COLOUR_1_CODE, colourDescription(LANG_CODE_EN, DEFAULT_COLOUR_1_DESCRIPTION, DEFAULT_COLOUR_1_DESCRIPTION_ID)));
        coloursRemoved.put(COLOUR_2_CODE, colour(COLOUR_2_CODE, colourDescription(LANG_CODE_EN, DEFAULT_COLOUR_2_DESCRIPTION, DEFAULT_COLOUR_2_DESCRIPTION_ID)));

        return getColourReferenceDataDeltaEvent(Collections.emptyMap(), coloursRemoved, Collections.emptyMap());
    }

    public static ReferenceDataDeltaEvent getChangedColourReferenceDataEvent() {
        Map<String, Colour> coloursChanged = new HashMap<>();
        coloursChanged.put(COLOUR_1_CODE, colour(COLOUR_1_CODE, colourDescription(LANG_CODE_EN, CHANGED_COLOUR_1_DESCRIPTION, DEFAULT_COLOUR_1_DESCRIPTION_ID)));
        coloursChanged.put(COLOUR_2_CODE, colour(COLOUR_2_CODE, colourDescription(LANG_CODE_EN, CHANGED_COLOUR_2_DESCRIPTION, DEFAULT_COLOUR_2_DESCRIPTION_ID)));

        return getColourReferenceDataDeltaEvent(Collections.emptyMap(), Collections.emptyMap(), coloursChanged);
    }

    private static ReferenceDataDeltaEvent getColourReferenceDataDeltaEvent(final Map<String, Colour> coloursAdded, final Map<String, Colour> coloursRemoved, final Map<String, Colour> coloursChanged) {

        ColoursDelta delta = new ColoursDelta(coloursAdded, coloursRemoved, coloursChanged);

        ReferenceDataDeltaEvent referenceDataDeltaEvent = new ReferenceDataDeltaEvent();
        referenceDataDeltaEvent.setEventName(PRODUCT_COLOUR_DELTA.value());
        referenceDataDeltaEvent.setEventType(UPDATE.value());

        List<ReferenceDataDeltaEvent.EventMessage> eventMessages = new ArrayList<>();

        ReferenceDataDeltaEvent.EventMessage eventMessage = new ReferenceDataDeltaEvent.EventMessage();
        eventMessage.setReferenceDataDelta(delta);

        eventMessages.add(eventMessage);

        referenceDataDeltaEvent.setEventMessages(eventMessages);

        return referenceDataDeltaEvent;
    }
}
