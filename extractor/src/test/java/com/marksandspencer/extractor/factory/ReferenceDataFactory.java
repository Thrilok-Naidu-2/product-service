package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.referencedata.Colour;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroupDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.PrimarySizeCategory;
import com.marksandspencer.extractor.domain.persistence.referencedata.SecondarySizeCategory;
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

    private static final String RANGE_CODE_DUPLICATE = "RANGE_CODE";

    private static final String SIZE_INDEX1 = "SIZE_INDEX1_";

    private static final String SIZE_POSITION1 = "SIZE_POSITION1_";

    private static final String SIZE_INDEX2 = "SIZE_INDEX2_";

    private static final String SIZE_POSITION2 = "SIZE_POSITION2_";

    private static final String LANGUAGE1 = "EN";

    private static final String LANGUAGE2 = "FR";

    private static final String SIZE_DESC_ID1 = "0000";

    private static final String SIZE_DESC1 = "SIZE_DESC1_";

    private static final String SIZE_DESC_ID2 = "0001";

    private static final String SIZE_DESC2 = "SIZE_DESC2_";

    private static final String SIZE_DESC_ID_DUPLICATE = "000009";

    public  static List<ColourGroup> getDefaultColourGroups(int groupSize ) {

        List<ColourGroup> colourGroups = new ArrayList<>();

        for (int i = 0; i < groupSize; i++) {
            final ColourGroup colourGroup = new ColourGroup();
            colourGroup.setGroupId(COLOUR_GROUP_ID +  i);
            colourGroup.setGroupCode(COLOUR_GROUP_CODE + i);
            final List<ColourGroupDescription> colourGroupDescriptions = new ArrayList<>();
            final ColourGroupDescription colourGroupDescription = new ColourGroupDescription();
            colourGroupDescription.setDescription(COLOUR_GROUP_DESC + i);
            colourGroupDescription.setLanguage(LANGUAGE1);
            colourGroupDescriptions.add(colourGroupDescription);
            colourGroup.setGroupDescriptions(colourGroupDescriptions);
            final Colour colour = new Colour();
            final ColourDescription colourDescription1 = new ColourDescription();
            final ColourDescription colourDescription2 = new ColourDescription();
            final List<ColourDescription> colourDescriptions = new ArrayList<>();
            colour.setCode(COLOUR_CODE + i);
            colourDescription1.setLanguage(LANGUAGE1);
            colourDescription1.setId(COLOUR_DESC_ID1 + i);
            colourDescription1.setDescription(COLOUR_DESC1 + i);
            colourDescription2.setLanguage(LANGUAGE2);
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
            sizeCategoryDescription.setLanguage(LANGUAGE1);
            sizeCategoryDescriptions.add(sizeCategoryDescription);
            final List<SizeRange> ranges = new ArrayList<>();
            final SizeRange range = new SizeRange();
            range.setRangeCode(RANGE_CODE +  i);
            range.setRangeId(RANGE_ID + i);
            final List<Size> sizes = buildSizeAndSizeDescriptions(i);
            range.setSizes(sizes);
            ranges.add(range);
            primarySizeCategory.setRanges(ranges);
            primarySizeCategory.setCategoryDescriptions(sizeCategoryDescriptions);
            primarySizeCategories.add(primarySizeCategory);
        }

        return primarySizeCategories;
    }

    public  static List<SecondarySizeCategory> getDefaultSecondarySizeCategories(int groupSize ) {

        final List<SecondarySizeCategory> secondarySizeCategories = new ArrayList<>();

        for (int i = 0; i < groupSize; i++) {
            final SecondarySizeCategory secondarySizeCategory = new SecondarySizeCategory();
            secondarySizeCategory.setCategoryName(CATEGORY_NAME +  i);
            secondarySizeCategory.setCategoryId(CATEGORY_ID + i);
            final List<SizeCategoryDescription> sizeCategoryDescriptions = new ArrayList<>();
            final SizeCategoryDescription sizeCategoryDescription = new SizeCategoryDescription();
            sizeCategoryDescription.setDescription(CATEGORY_DESC + i);
            sizeCategoryDescription.setLanguage(LANGUAGE1);
            sizeCategoryDescriptions.add(sizeCategoryDescription);
            final List<SizeRange> ranges = new ArrayList<>();
            final SizeRange range = new SizeRange();
            range.setRangeCode(RANGE_CODE +  i);
            range.setRangeId(RANGE_ID + i);
            final List<Size> sizes = buildSizeAndSizeDescriptions(i);
            range.setSizes(sizes);
            ranges.add(range);
            secondarySizeCategory.setRanges(ranges);
            secondarySizeCategory.setCategoryDescriptions(sizeCategoryDescriptions);
            secondarySizeCategories.add(secondarySizeCategory);
        }

        return secondarySizeCategories;
    }

    public  static List<PrimarySizeCategory> getDefaultPrimarySizeCategoriesWithDuplicateRangeCodeAndDescId() {

        final List<PrimarySizeCategory> primarySizeCategories = new ArrayList<>();

        for (int i = 0; i < 3; i++) {
            final PrimarySizeCategory primarySizeCategory = new PrimarySizeCategory();
            primarySizeCategory.setCategoryName(CATEGORY_NAME +  i);
            primarySizeCategory.setCategoryId(CATEGORY_ID + i);
            final List<SizeCategoryDescription> sizeCategoryDescriptions = new ArrayList<>();
            final SizeCategoryDescription sizeCategoryDescription = new SizeCategoryDescription();
            sizeCategoryDescription.setDescription(CATEGORY_DESC + i);
            sizeCategoryDescription.setLanguage(LANGUAGE1);
            sizeCategoryDescriptions.add(sizeCategoryDescription);
            final List<SizeRange> ranges = new ArrayList<>();
            final SizeRange range = new SizeRange();
            range.setRangeCode(RANGE_CODE_DUPLICATE);
            range.setRangeId(RANGE_ID + i);
            final List<Size> sizes = buildDuplicateSizeAndSizeDescriptions(i);
            range.setSizes(sizes);
            ranges.add(range);
            primarySizeCategory.setRanges(ranges);
            primarySizeCategory.setCategoryDescriptions(sizeCategoryDescriptions);
            primarySizeCategories.add(primarySizeCategory);
        }

        return primarySizeCategories;
    }

    public  static List<SecondarySizeCategory> getDefaultSecondarySizeCategoriesWithDuplicateRangeCodeAndDescId() {

        final List<SecondarySizeCategory> secondarySizeCategories = new ArrayList<>();

        for (int i = 0; i < 3; i++) {
            final SecondarySizeCategory secondarySizeCategory = new SecondarySizeCategory();
            secondarySizeCategory.setCategoryName(CATEGORY_NAME +  i);
            secondarySizeCategory.setCategoryId(CATEGORY_ID + i);
            final List<SizeCategoryDescription> sizeCategoryDescriptions = new ArrayList<>();
            final SizeCategoryDescription sizeCategoryDescription = new SizeCategoryDescription();
            sizeCategoryDescription.setDescription(CATEGORY_DESC + i);
            sizeCategoryDescription.setLanguage(LANGUAGE1);
            sizeCategoryDescriptions.add(sizeCategoryDescription);
            final List<SizeRange> ranges = new ArrayList<>();
            final SizeRange range = new SizeRange();
            range.setRangeCode(RANGE_CODE_DUPLICATE);
            range.setRangeId(RANGE_ID + i);
            final List<Size> sizes = buildDuplicateSizeAndSizeDescriptions(i);
            range.setSizes(sizes);
            ranges.add(range);
            secondarySizeCategory.setRanges(ranges);
            secondarySizeCategory.setCategoryDescriptions(sizeCategoryDescriptions);
            secondarySizeCategories.add(secondarySizeCategory);
        }

        return secondarySizeCategories;
    }




    public static List<Size> buildSizeAndSizeDescriptions(int i) {
        final List<Size> sizes = new ArrayList<>();
        final Size size1 = new Size();
        final Size size2 = new Size();
        size1.setIndex(SIZE_INDEX1 +  i);
        size1.setPosition(SIZE_POSITION1 +  i);
        size2.setIndex(SIZE_INDEX2 +  i);
        size2.setPosition(SIZE_POSITION2 +  i);
        final List<SizeDescription> sizeDescriptions1 = new ArrayList<>();
        final List<SizeDescription> sizeDescriptions2 = new ArrayList<>();
        final SizeDescription sizeDescription1 = new SizeDescription();
        final SizeDescription sizeDescription2 = new SizeDescription();
        sizeDescription1.setLanguage(LANGUAGE1);
        sizeDescription1.setId(SIZE_DESC_ID1 + i);
        sizeDescription1.setDescription(SIZE_DESC1 + i);
        sizeDescription2.setLanguage(LANGUAGE1);
        sizeDescription2.setId(SIZE_DESC_ID2 + i);
        sizeDescription2.setDescription(SIZE_DESC2 + i);
        sizeDescriptions1.add(sizeDescription1);
        sizeDescriptions2.add(sizeDescription2);
        size1.setDescriptions(sizeDescriptions1);
        size2.setDescriptions(sizeDescriptions2);

        sizes.add(size1);
        sizes.add(size2);

        return sizes;
    }


    public static List<Size> buildDuplicateSizeAndSizeDescriptions(int i) {
        final List<Size> sizes = new ArrayList<>();
        final Size size = new Size();
        size.setIndex(SIZE_INDEX1 +  i);
        size.setPosition(SIZE_POSITION1 +  i);
        final List<SizeDescription> sizeDescriptions = new ArrayList<>();
        final SizeDescription sizeDescription = new SizeDescription();
        sizeDescription.setLanguage(LANGUAGE1);
        sizeDescription.setId(SIZE_DESC_ID_DUPLICATE);
        sizeDescription.setDescription(SIZE_DESC1 + i);
        sizeDescriptions.add(sizeDescription);
        size.setDescriptions(sizeDescriptions);
        sizes.add(size);

        return sizes;
    }


}
