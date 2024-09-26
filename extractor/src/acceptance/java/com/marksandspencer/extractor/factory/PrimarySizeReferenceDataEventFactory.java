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

import static com.marksandspencer.extractor.domain.event.EventEnums.PRODUCT_PRIMARY_SIZE_DELTA;
import static com.marksandspencer.extractor.domain.event.EventTypeEnum.UPDATE;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.size;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.sizeDescription;

public class PrimarySizeReferenceDataEventFactory {

    private static final String DEFAULT_SIZE_1_DESCRIPTION = "6-12";

    private static final String DEFAULT_SIZE_2_DESCRIPTION = "5FT";

    private static final String DEFAULT_SIZE_3_DESCRIPTION = "1.25";

    private static final String CHANGED_SIZE_1_DESCRIPTION = "6-12-2";

    private static final String CHANGED_SIZE_2_DESCRIPTION = "5FT2";

    private static final String CHANGED_SIZE_3_DESCRIPTION = "1.27";

    private static final String DEFAULT_SIZE_1_POSITION = "114";

    private static final String DEFAULT_SIZE_2_POSITION = "103";

    private static final String DEFAULT_SIZE_3_POSITION = "102";

    private static final String CHANGED_SIZE_1_POSITION = "1142";

    private static final String CHANGED_SIZE_2_POSITION = "1032";

    private static final String CHANGED_SIZE_3_POSITION = "1022";

    private static final String DEFAULT_RANGE_CODE_1 = "ZC";

    private static final String DEFAULT_RANGE_CODE_2 = "ZP";

    private static final String DEFAULT_SIZE_1_INDEX = "14";

    private static final String DEFAULT_SIZE_2_INDEX = "03";

    private static final String DEFAULT_SIZE_3_INDEX = "02";

    private static final String DEFAULT_SIZE_1_DESCRIPTION_ID = "001014";

    private static final String DEFAULT_SIZE_2_DESCRIPTION_ID = "001003";

    private static final String DEFAULT_SIZE_3_DESCRIPTION_ID = "001002";

    private static final String CHANGED_SIZE_1_DESCRIPTION_ID = "0010142";

    private static final String CHANGED_SIZE_2_DESCRIPTION_ID = "0010032";

    private static final String CHANGED_SIZE_3_DESCRIPTION_ID = "0010022";

    private static final String LANG_CODE_EN = "EN";

    public static ReferenceDataDeltaEvent getAddedPrimarySizeReferenceDataEvent() {
        Map<SizeLookupKey, Size> primarySizesAdded = new HashMap<>();
        primarySizesAdded.put(new SizeLookupKey(DEFAULT_RANGE_CODE_1, DEFAULT_SIZE_1_INDEX), size(DEFAULT_SIZE_1_INDEX, DEFAULT_SIZE_1_POSITION, sizeDescription(LANG_CODE_EN, DEFAULT_SIZE_1_DESCRIPTION, DEFAULT_SIZE_1_DESCRIPTION_ID)));
        primarySizesAdded.put(new SizeLookupKey(DEFAULT_RANGE_CODE_1, DEFAULT_SIZE_2_INDEX), size(DEFAULT_SIZE_2_INDEX, DEFAULT_SIZE_2_POSITION, sizeDescription(LANG_CODE_EN, DEFAULT_SIZE_2_DESCRIPTION, DEFAULT_SIZE_2_DESCRIPTION_ID)));
        primarySizesAdded.put(new SizeLookupKey(DEFAULT_RANGE_CODE_2, DEFAULT_SIZE_3_INDEX), size(DEFAULT_SIZE_3_INDEX, DEFAULT_SIZE_3_POSITION, sizeDescription(LANG_CODE_EN, DEFAULT_SIZE_3_DESCRIPTION, DEFAULT_SIZE_3_DESCRIPTION_ID)));

        return getPrimarySizeReferenceDataDeltaEvent(primarySizesAdded, Collections.emptyMap(), Collections.emptyMap());
    }

    public static ReferenceDataDeltaEvent getRemovedPrimarySizeReferenceDataEvent() {
        Map<SizeLookupKey, Size> primarySizesRemoved = new HashMap<>();
        primarySizesRemoved.put(new SizeLookupKey(DEFAULT_RANGE_CODE_1, DEFAULT_SIZE_1_INDEX), size(DEFAULT_SIZE_1_INDEX, DEFAULT_SIZE_1_POSITION, sizeDescription(LANG_CODE_EN, DEFAULT_SIZE_1_DESCRIPTION, DEFAULT_SIZE_1_DESCRIPTION_ID)));
        primarySizesRemoved.put(new SizeLookupKey(DEFAULT_RANGE_CODE_1, DEFAULT_SIZE_2_INDEX), size(DEFAULT_SIZE_2_INDEX, DEFAULT_SIZE_2_POSITION, sizeDescription(LANG_CODE_EN, DEFAULT_SIZE_2_DESCRIPTION, DEFAULT_SIZE_2_DESCRIPTION_ID)));
        primarySizesRemoved.put(new SizeLookupKey(DEFAULT_RANGE_CODE_2, DEFAULT_SIZE_3_INDEX), size(DEFAULT_SIZE_3_INDEX, DEFAULT_SIZE_3_POSITION, sizeDescription(LANG_CODE_EN, DEFAULT_SIZE_3_DESCRIPTION, DEFAULT_SIZE_3_DESCRIPTION_ID)));

        return getPrimarySizeReferenceDataDeltaEvent(Collections.emptyMap(), primarySizesRemoved, Collections.emptyMap());
    }

    public static ReferenceDataDeltaEvent getChangedPrimarySizeReferenceDataEvent() {
        Map<SizeLookupKey, Size> primarySizesChanged = new HashMap<>();
        primarySizesChanged.put(new SizeLookupKey(DEFAULT_RANGE_CODE_1, DEFAULT_SIZE_1_INDEX), size(DEFAULT_SIZE_1_INDEX, CHANGED_SIZE_1_POSITION, sizeDescription(LANG_CODE_EN, CHANGED_SIZE_1_DESCRIPTION, CHANGED_SIZE_1_DESCRIPTION_ID)));
        primarySizesChanged.put(new SizeLookupKey(DEFAULT_RANGE_CODE_1, DEFAULT_SIZE_2_INDEX), size(DEFAULT_SIZE_2_INDEX, CHANGED_SIZE_2_POSITION, sizeDescription(LANG_CODE_EN, CHANGED_SIZE_2_DESCRIPTION, CHANGED_SIZE_2_DESCRIPTION_ID)));
        primarySizesChanged.put(new SizeLookupKey(DEFAULT_RANGE_CODE_2, DEFAULT_SIZE_3_INDEX), size(DEFAULT_SIZE_3_INDEX, CHANGED_SIZE_3_POSITION, sizeDescription(LANG_CODE_EN, CHANGED_SIZE_3_DESCRIPTION, CHANGED_SIZE_3_DESCRIPTION_ID)));

        return getPrimarySizeReferenceDataDeltaEvent(Collections.emptyMap(), Collections.emptyMap(), primarySizesChanged);
    }

    private static ReferenceDataDeltaEvent getPrimarySizeReferenceDataDeltaEvent(final Map<SizeLookupKey, Size> primarySizesAdded, final Map<SizeLookupKey, Size> primarySizesRemoved, final Map<SizeLookupKey, Size> primarySizesChanged) {

        SizesDelta delta = new SizesDelta(primarySizesAdded, primarySizesRemoved, primarySizesChanged);

        ReferenceDataDeltaEvent referenceDataDeltaEvent = new ReferenceDataDeltaEvent();
        referenceDataDeltaEvent.setEventName(PRODUCT_PRIMARY_SIZE_DELTA.value());
        referenceDataDeltaEvent.setEventType(UPDATE.value());

        List<ReferenceDataDeltaEvent.EventMessage> eventMessages = new ArrayList<>();

        ReferenceDataDeltaEvent.EventMessage eventMessage = new ReferenceDataDeltaEvent.EventMessage();
        eventMessage.setReferenceDataDelta(delta);

        eventMessages.add(eventMessage);

        referenceDataDeltaEvent.setEventMessages(eventMessages);

        return referenceDataDeltaEvent;
    }
}