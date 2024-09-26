package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.referencedata.Colour;
import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeLookupKey;
import com.marksandspencer.extractor.domain.referencedata.delta.ColoursDelta;
import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;

import java.util.HashMap;
import java.util.Map;

import static com.marksandspencer.extractor.domain.ColourFactoryConstants.COLOUR_CODE_1_1;
import static com.marksandspencer.extractor.domain.ColourFactoryConstants.COLOUR_DESCRIPTION_1_1_1;
import static com.marksandspencer.extractor.domain.ColourFactoryConstants.COLOUR_DESCRIPTION_1_1_2;
import static com.marksandspencer.extractor.domain.ColourFactoryConstants.COLOUR_ID_1_1_1;
import static com.marksandspencer.extractor.domain.ColourFactoryConstants.COLOUR_ID_1_1_2;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.RANGE_CODE_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.RANGE_CODE_1_2;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_DESCRIPTION_1_1_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_DESCRIPTION_1_1_1_2;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_DESCRIPTION_1_1_3_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_DESCRIPTION_ID_1_1_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_DESCRIPTION_ID_1_1_1_2;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_DESCRIPTION_ID_1_1_3_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_INDEX_1_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_INDEX_1_1_2;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_INDEX_1_1_3;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_POSITION_1_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_POSITION_1_1_2;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_POSITION_1_1_3;
import static com.marksandspencer.extractor.domain.persistence.referencedata.ColourFactory.LANG_FR;
import static com.marksandspencer.extractor.domain.persistence.referencedata.ColourFactory.colour;
import static com.marksandspencer.extractor.domain.persistence.referencedata.ColourFactory.colourDescription;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.LANG_EN;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.size;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.sizeDescription;

public class ReferenceDataDeltaFactory {

    public static SizesDelta getDefaultSizeDelta() {
        Map<SizeLookupKey, Size> sizesAdded = getDefaultSizes();
        Map<SizeLookupKey, Size> sizesRemoved = getDefaultSizes();
        Map<SizeLookupKey, Size> sizesChanged = getDefaultSizes();

        return new SizesDelta(sizesAdded, sizesRemoved, sizesChanged);
    }

    public static SizesDelta getDefaultSizesAdded() {
        Map<SizeLookupKey, Size> sizesAdded = getDefaultSizes();
        return new SizesDelta(sizesAdded, null, null);
    }

    public static Map<SizeLookupKey, Size> getDefaultSizes() {
        Map<SizeLookupKey, Size> sizes = new HashMap<>();
        sizes.put(new SizeLookupKey(RANGE_CODE_1_1, SIZE_INDEX_1_1_1), size(SIZE_INDEX_1_1_1, SIZE_POSITION_1_1_1, sizeDescription(LANG_EN, SIZE_DESCRIPTION_1_1_1_1, SIZE_DESCRIPTION_ID_1_1_1_1)));
        sizes.put(new SizeLookupKey(RANGE_CODE_1_1, SIZE_INDEX_1_1_2), size(SIZE_INDEX_1_1_2, SIZE_POSITION_1_1_2, sizeDescription(LANG_EN, SIZE_DESCRIPTION_1_1_1_2, SIZE_DESCRIPTION_ID_1_1_1_2)));
        sizes.put(new SizeLookupKey(RANGE_CODE_1_2, SIZE_INDEX_1_1_3), size(SIZE_INDEX_1_1_3, SIZE_POSITION_1_1_3, sizeDescription(LANG_EN, SIZE_DESCRIPTION_1_1_3_1, SIZE_DESCRIPTION_ID_1_1_3_1)));

        return sizes;
    }

    public static ColoursDelta getDefaultColourDelta() {
        Map<String, Colour> coloursAdded = getDefaultColours();
        Map<String, Colour> coloursChanged = getDefaultColours();
        Map<String, Colour> coloursRemoved = getDefaultColours();

        return new ColoursDelta(coloursAdded, coloursChanged, coloursRemoved);
    }

    public static Map<String, Colour> getDefaultColours() {
        Colour colour = colour(COLOUR_CODE_1_1,
                colourDescription(LANG_EN, COLOUR_DESCRIPTION_1_1_1, COLOUR_ID_1_1_1),
                colourDescription(LANG_FR, COLOUR_DESCRIPTION_1_1_2, COLOUR_ID_1_1_2));

        Map<String, Colour> colourDelta = new HashMap<>();
        colourDelta.put(colour.getCode(), colour);

        return colourDelta;
    }
}
