package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.referencedata.Colour;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroupDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.PrimarySizeCategory;
import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategoryDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeRange;

import java.util.ArrayList;
import java.util.List;

import static java.util.Arrays.asList;

public class ReferenceDataFactory {

    private static final String COLOUR_GROUP_CODE = "GROUP_CODE_";

    private static final String COLOUR_GROUP_ID = "GROUP_ID_";

    private static final String COLOUR_GROUP_DESC = "GROUP_DESC_";

    private static final String COLOUR_CODE = "COLOUR_";

    private static final String COLOUR_DESC1 = "COLOUR_DESC1_";

    private static final String COLOUR_DESC2 = "COLOUR_DESC2_";

    private static final String COLOUR_DESC_ID1 = "COLOUR_DESC_ID1_";

    private static final String COLOUR_DESC_ID2 = "COLOUR_DESC_ID2_";

    private static final String CATEGORY_ID = "CATEGORY_ID_";

    private static final String CATEGORY_NAME = "CATEGORY_NAME_";

    private static final String CATEGORY_DESC = "CATEGORY_DESC_";

    private static final String RANGE_ID = "RANGE_ID_";

    private static final String RANGE_CODE = "RANGE_CODE_";

    private static final String SIZE_INDEX1 = "SIZE_INDEX1_";

    private static final String SIZE_POSITION1 = "SIZE_POSITION1_";

    private static final String SIZE_INDEX2 = "SIZE_INDEX2_";

    private static final String SIZE_POSITION2 = "SIZE_POSITION2_";

    private static final String LANGUAGE_1 = "EN";

    private static final String LANGUAGE_2 = "FR";

    private static final String SIZE_DESC_ID1 = "0001";

    private static final String SIZE_DESC_ID2 = "0002";

    private static final String SIZE_DESC_ID3 = "0003";

    private static final String SIZE_DESC_ID4 = "0004";

    private static final String SIZE_DESC1 = "SIZE_DESC1_";

    private static final String SIZE_DESC2 = "SIZE_DESC2_";

    private static final String SIZE_DESC3 = "SIZE_DESC3_";

    private static final String SIZE_DESC4 = "SIZE_DESC4_";

    public  static List<ColourGroup> getDefaultColourGroups(int groupSize ) {

        List<ColourGroup> colourGroups = new ArrayList<>();

        for (int i = 0; i < groupSize; i++) {
            final ColourGroup colourGroup = new ColourGroup();
            colourGroup.setGroupId(COLOUR_GROUP_ID +  i);
            colourGroup.setGroupCode(COLOUR_GROUP_CODE + i);
            final List<ColourGroupDescription> colourGroupDescriptions = new ArrayList<>();
            final ColourGroupDescription colourGroupDescription = new ColourGroupDescription();
            colourGroupDescription.setDescription(COLOUR_GROUP_DESC + i);
            colourGroupDescription.setLanguage("EN");
            colourGroupDescriptions.add(colourGroupDescription);
            colourGroup.setGroupDescriptions(colourGroupDescriptions);
            final Colour colour = new Colour();
            final ColourDescription colourDescription1 = new ColourDescription();
            final ColourDescription colourDescription2 = new ColourDescription();
            final List<ColourDescription> colourDescriptions = new ArrayList<>();
            colour.setCode(COLOUR_CODE + i);
            colourDescription1.setLanguage("EN");
            colourDescription1.setId(COLOUR_DESC_ID1 + i);
            colourDescription1.setDescription(COLOUR_DESC1 + i);
            colourDescription2.setLanguage("FR");
            colourDescription2.setId(COLOUR_DESC_ID2 + i);
            colourDescription2.setDescription(COLOUR_DESC2 + i);
            colourDescriptions.add(colourDescription1);
            colourDescriptions.add(colourDescription2);
            colour.setDescriptions(colourDescriptions);
            colourGroup.setColours(asList(colour));
            colourGroups.add(colourGroup);


        }

        return colourGroups;
    }

    public  static List<PrimarySizeCategory> getDefaultPrimarySizeCategories(int groupSize ) {

        final List<PrimarySizeCategory> primarySizeCategories = new ArrayList<>();

        for (int i = 0; i < groupSize; i++) {
            final PrimarySizeCategory primarySizeCategory = new PrimarySizeCategory();
            primarySizeCategory.setCategoryName(CATEGORY_NAME +  i);
            primarySizeCategory.setCategoryId(CATEGORY_ID + i);
            final List<SizeCategoryDescription> sizeCategoryDescriptions = new ArrayList<>();
            final SizeCategoryDescription sizeCategoryDescription = new SizeCategoryDescription();
            sizeCategoryDescription.setDescription(CATEGORY_DESC + i);
            sizeCategoryDescription.setLanguage(LANGUAGE_1);
            sizeCategoryDescriptions.add(sizeCategoryDescription);
            final List<SizeRange> ranges = new ArrayList<>();
            final SizeRange range = new SizeRange();
            range.setRangeCode(RANGE_CODE +  i);
            range.setRangeId(RANGE_ID + i);
            range.setRangeCode(RANGE_CODE +  i);
            range.setRangeId(RANGE_ID + i);
            final List<Size> sizes = buildSizeAndSizeDescriptions(i);
            range.setSizes(sizes);
            ranges.add(range);
            }

            return primarySizeCategories;
    }

    public static List<Size> buildSizeAndSizeDescriptions(int i) {
        final List<Size> sizes = new ArrayList<>();
        final Size size1 = new Size();
        size1.setIndex(SIZE_INDEX1 +  i);
        size1.setPosition(SIZE_POSITION1 +  i);
        final Size size2 = new Size();
        size2.setIndex(SIZE_INDEX2 +  i);
        size2.setPosition(SIZE_POSITION2 +  i);
        final List<SizeDescription> sizeDescriptions1 = new ArrayList<>();
        final List<SizeDescription> sizeDescriptions2 = new ArrayList<>();
        final SizeDescription sizeDescription1 = new SizeDescription();
        sizeDescription1.setLanguage(LANGUAGE_1);
        sizeDescription1.setId(SIZE_DESC_ID1 + i);
        sizeDescription1.setDescription(SIZE_DESC1 + i);
        final SizeDescription sizeDescription2 = new SizeDescription();
        sizeDescription2.setId(SIZE_DESC_ID2 + i);
        sizeDescription2.setLanguage(LANGUAGE_2);
        sizeDescription2.setDescription(SIZE_DESC2 + i);
        final SizeDescription sizeDescription3 = new SizeDescription();
        sizeDescription3.setLanguage(LANGUAGE_1);
        sizeDescription3.setId(SIZE_DESC_ID3 + i);
        sizeDescription3.setDescription(SIZE_DESC3 + i);
        final SizeDescription sizeDescription4 = new SizeDescription();
        sizeDescription4.setId(SIZE_DESC_ID4 + i);
        sizeDescription4.setLanguage(LANGUAGE_2);
        sizeDescription4.setDescription(SIZE_DESC4 + i);
        sizeDescriptions1.add(sizeDescription1);
        sizeDescriptions1.add(sizeDescription2);
        sizeDescriptions2.add(sizeDescription3);
        sizeDescriptions2.add(sizeDescription4);
        size1.setDescriptions(sizeDescriptions1);
        size2.setDescriptions(sizeDescriptions2);
        sizes.add(size1);
        sizes.add(size2);
        return sizes;
    }


}
