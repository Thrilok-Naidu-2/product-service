package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.event.ReferenceDataDeltaEvent;
import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeLookupKey;
import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.marksandspencer.extractor.domain.event.EventEnums.PRODUCT_SECONDARY_SIZE_DELTA;
import static com.marksandspencer.extractor.domain.event.EventTypeEnum.UPDATE;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.size;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.sizeDescription;

public class SecondarySizeReferenceDataEventFactory {

    private static final String DEFAULT_RANGE_CODE_1 = "ZC";

    private static final String DEFAULT_RANGE_CODE_2 = "ZP";

    private static final String DEFAULT_SIZE_1_INDEX = "01";

    private static final String DEFAULT_SIZE_2_INDEX = "02";

    private static final String DEFAULT_SIZE_3_INDEX = "03";

    private static final String DEFAULT_SIZE_1_POSITION = "101";

    private static final String DEFAULT_SIZE_2_POSITION = "102";

    private static final String DEFAULT_SIZE_3_POSITION = "103";

    private static final String CHANGED_SIZE_1_POSITION = "1011";

    private static final String CHANGED_SIZE_2_POSITION = "1022";

    private static final String CHANGED_SIZE_3_POSITION = "1032";

    private static final String LANG_CODE_EN = "EN";

    private static final String DEFAULT_SIZE_1_DESCRIPTION_ID = "001001";

    private static final String DEFAULT_SIZE_2_DESCRIPTION_ID = "001002";

    private static final String DEFAULT_SIZE_3_DESCRIPTION_ID = "001003";

    private static final String CHANGED_SIZE_1_DESCRIPTION_ID = "0010011";

    private static final String CHANGED_SIZE_2_DESCRIPTION_ID = "0010022";

    private static final String CHANGED_SIZE_3_DESCRIPTION_ID = "0010032";

    private static final String DEFAULT_SIZE_1_DESCRIPTION = "5FT";

    private static final String DEFAULT_SIZE_2_DESCRIPTION = "1.25";

    private static final String DEFAULT_SIZE_3_DESCRIPTION = "1";

    private static final String CHANGED_SIZE_1_DESCRIPTION = "5FT2";

    private static final String CHANGED_SIZE_2_DESCRIPTION = "1.27";

    private static final String CHANGED_SIZE_3_DESCRIPTION = "11";

    public static ReferenceDataDeltaEvent getAddedSecondarySizeReferenceDataEvent() {
        Map<SizeLookupKey, Size> secondarySizesAdded = new HashMap<>();
        secondarySizesAdded.put(new SizeLookupKey(DEFAULT_RANGE_CODE_1, DEFAULT_SIZE_3_INDEX), size(DEFAULT_SIZE_3_INDEX, DEFAULT_SIZE_3_POSITION, sizeDescription(LANG_CODE_EN, DEFAULT_SIZE_1_DESCRIPTION, DEFAULT_SIZE_3_DESCRIPTION_ID)));
        secondarySizesAdded.put(new SizeLookupKey(DEFAULT_RANGE_CODE_2, DEFAULT_SIZE_2_INDEX), size(DEFAULT_SIZE_2_INDEX, DEFAULT_SIZE_2_POSITION, sizeDescription(LANG_CODE_EN, DEFAULT_SIZE_2_DESCRIPTION, DEFAULT_SIZE_2_DESCRIPTION_ID)));
        secondarySizesAdded.put(new SizeLookupKey(DEFAULT_RANGE_CODE_2, DEFAULT_SIZE_1_INDEX), size(DEFAULT_SIZE_1_INDEX, DEFAULT_SIZE_1_POSITION, sizeDescription(LANG_CODE_EN, DEFAULT_SIZE_3_DESCRIPTION, DEFAULT_SIZE_1_DESCRIPTION_ID)));

        return getSecondarySizeReferenceDataDeltaEvent(secondarySizesAdded, Collections.emptyMap(), Collections.emptyMap());
    }

    public static ReferenceDataDeltaEvent getRemovedSecondarySizeReferenceDataEvent() {
        Map<SizeLookupKey, Size> secondarySizesRemoved = new HashMap<>();
        secondarySizesRemoved.put(new SizeLookupKey(DEFAULT_RANGE_CODE_1, DEFAULT_SIZE_3_INDEX), size(DEFAULT_SIZE_3_INDEX, DEFAULT_SIZE_3_POSITION, sizeDescription(LANG_CODE_EN, DEFAULT_SIZE_1_DESCRIPTION, DEFAULT_SIZE_3_DESCRIPTION_ID)));
        secondarySizesRemoved.put(new SizeLookupKey(DEFAULT_RANGE_CODE_2, DEFAULT_SIZE_2_INDEX), size(DEFAULT_SIZE_2_INDEX, DEFAULT_SIZE_2_POSITION, sizeDescription(LANG_CODE_EN, DEFAULT_SIZE_2_DESCRIPTION, DEFAULT_SIZE_2_DESCRIPTION_ID)));
        secondarySizesRemoved.put(new SizeLookupKey(DEFAULT_RANGE_CODE_2, DEFAULT_SIZE_1_INDEX), size(DEFAULT_SIZE_1_INDEX, DEFAULT_SIZE_1_POSITION, sizeDescription(LANG_CODE_EN, DEFAULT_SIZE_3_DESCRIPTION, DEFAULT_SIZE_1_DESCRIPTION_ID)));

        return getSecondarySizeReferenceDataDeltaEvent(Collections.emptyMap(), secondarySizesRemoved, Collections.emptyMap());
    }

    public static ReferenceDataDeltaEvent getChangedSecondarySizeReferenceDataEvent() {
        Map<SizeLookupKey, Size> secondarySizesChanged = new HashMap<>();
        secondarySizesChanged.put(new SizeLookupKey(DEFAULT_RANGE_CODE_1, DEFAULT_SIZE_3_INDEX), size(DEFAULT_SIZE_3_INDEX, CHANGED_SIZE_3_POSITION, sizeDescription(LANG_CODE_EN, CHANGED_SIZE_1_DESCRIPTION, CHANGED_SIZE_3_DESCRIPTION_ID)));
        secondarySizesChanged.put(new SizeLookupKey(DEFAULT_RANGE_CODE_2, DEFAULT_SIZE_2_INDEX), size(DEFAULT_SIZE_2_INDEX, CHANGED_SIZE_2_POSITION, sizeDescription(LANG_CODE_EN, CHANGED_SIZE_2_DESCRIPTION, CHANGED_SIZE_2_DESCRIPTION_ID)));
        secondarySizesChanged.put(new SizeLookupKey(DEFAULT_RANGE_CODE_2, DEFAULT_SIZE_1_INDEX), size(DEFAULT_SIZE_1_INDEX, CHANGED_SIZE_1_POSITION, sizeDescription(LANG_CODE_EN, CHANGED_SIZE_3_DESCRIPTION, CHANGED_SIZE_1_DESCRIPTION_ID)));

        return getSecondarySizeReferenceDataDeltaEvent(Collections.emptyMap(), Collections.emptyMap(), secondarySizesChanged);
    }

    private static ReferenceDataDeltaEvent getSecondarySizeReferenceDataDeltaEvent(final Map<SizeLookupKey, Size> secondarySizesAdded, final Map<SizeLookupKey, Size> secondarySizesRemoved, final Map<SizeLookupKey, Size> secondarySizesChanged) {

        SizesDelta delta = new SizesDelta(secondarySizesAdded, secondarySizesRemoved, secondarySizesChanged);

        ReferenceDataDeltaEvent referenceDataDeltaEvent = new ReferenceDataDeltaEvent();
        referenceDataDeltaEvent.setEventName(PRODUCT_SECONDARY_SIZE_DELTA.value());
        referenceDataDeltaEvent.setEventType(UPDATE.value());

        List<ReferenceDataDeltaEvent.EventMessage> eventMessages = new ArrayList<>();

        ReferenceDataDeltaEvent.EventMessage eventMessage = new ReferenceDataDeltaEvent.EventMessage();
        eventMessage.setReferenceDataDelta(delta);

        eventMessages.add(eventMessage);

        referenceDataDeltaEvent.setEventMessages(eventMessages);

        return referenceDataDeltaEvent;
    }
}