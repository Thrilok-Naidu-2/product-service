package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.referencedata.Colour;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroupDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.PrimarySizeCategory;
import com.marksandspencer.extractor.domain.persistence.referencedata.SecondarySizeCategory;
import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategory;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategoryDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeRange;

import java.util.ArrayList;
import java.util.List;

import static java.util.Arrays.asList;

public class ReferenceDataFactory {

    private static final String COLOUR_GROUP_CODE_1 = "GROUP_CODE_1";

    private static final String COLOUR_GROUP_CODE_2 = "GROUP_CODE_2";

    private static final String COLOUR_GROUP_ID_1 = "GROUP_ID_1";

    private static final String COLOUR_GROUP_ID_2 = "GROUP_ID_2";

    private static final String COLOUR_GROUP_DESC_1_1 = "GROUP_DESC_1_1";

    private static final String COLOUR_GROUP_DESC_1_2 = "GROUP_DESC_1_2";

    private static final String COLOUR_GROUP_DESC_2_1 = "GROUP_DESC_2_1";

    private static final String COLOUR_GROUP_DESC_2_2 = "GROUP_DESC_2_2";

    private static final String COLOUR_CODE_1_1 = "COLOUR_CODE_1_1";

    private static final String COLOUR_CODE_1_2 = "COLOUR_CODE_1_2";

    private static final String COLOUR_CODE_2_1 = "COLOUR_CODE_2_1";

    private static final String COLOUR_CODE_2_2 = "COLOUR_CODE_2_2";

    private static final String COLOUR_DESC_1_1_1 = "COLOUR_DESC_1_1_1";

    private static final String COLOUR_DESC_1_1_2 = "COLOUR_DESC_1_1_2";

    private static final String COLOUR_DESC_1_2_1 = "COLOUR_DESC_1_2_1";

    private static final String COLOUR_DESC_1_2_2 = "COLOUR_DESC_1_2_2";

    private static final String COLOUR_DESC_2_1_1 = "COLOUR_DESC_2_1_1";

    private static final String COLOUR_DESC_2_1_2 = "COLOUR_DESC_2_1_2";

    private static final String COLOUR_DESC_2_2_1 = "COLOUR_DESC_2_2_1";

    private static final String COLOUR_DESC_2_2_2 = "COLOUR_DESC_2_2_2";

    private static final String COLOUR_DESC_ID_1_1_1 = "COLOUR_DESC_ID_1_1_1";

    private static final String COLOUR_DESC_ID_1_1_2 = "COLOUR_DESC_ID_1_1_2";

    private static final String COLOUR_DESC_ID_1_2_1 = "COLOUR_DESC_ID_1_2_1";

    private static final String COLOUR_DESC_ID_1_2_2 = "COLOUR_DESC_ID_1_2_2";

    private static final String COLOUR_DESC_ID_2_1_1 = "COLOUR_DESC_ID_2_1_1";

    private static final String COLOUR_DESC_ID_2_1_2 = "COLOUR_DESC_ID_2_1_2";

    private static final String COLOUR_DESC_ID_2_2_1 = "COLOUR_DESC_ID_2_2_1";

    private static final String COLOUR_DESC_ID_2_2_2 = "COLOUR_DESC_ID_2_2_2";

    private static final String CATEGORY_ID_1 = "CATEGORY_ID_1";

    private static final String CATEGORY_ID_2 = "CATEGORY_ID_2";

    private static final String CATEGORY_NAME_1 = "CATEGORY_NAME_1";

    private static final String CATEGORY_NAME_2 = "CATEGORY_NAME_2";

    private static final String CATEGORY_DESC_1_1 = "CATEGORY_DESC_1_1";

    private static final String CATEGORY_DESC_1_2 = "CATEGORY_DESC_1_2";

    private static final String CATEGORY_DESC_2_1 = "CATEGORY_DESC_2_1";

    private static final String CATEGORY_DESC_2_2 = "CATEGORY_DESC_2_2";

    private static final String RANGE_ID_1_1 = "RANGE_ID_1_1";

    private static final String RANGE_CODE_1_1 = "RANGE_CODE_1_1";

    private static final String RANGE_ID_1_2 = "RANGE_ID_1_2";

    private static final String RANGE_CODE_1_2 = "RANGE_CODE_1_2";

    private static final String RANGE_ID_2_1 = "RANGE_ID_2_1";

    private static final String RANGE_CODE_2_1 = "RANGE_CODE_2_1";

    private static final String RANGE_ID_2_2 = "RANGE_ID_2_2";

    private static final String RANGE_CODE_2_2 = "RANGE_CODE_2_2";

    private static final String SIZE_INDEX_1_1_1 = "SIZE_INDEX_1_1_1";

    private static final String SIZE_INDEX_1_1_2 = "SIZE_INDEX_1_1_2";

    private static final String SIZE_INDEX_1_2_1 = "SIZE_INDEX_1_2_1";

    private static final String SIZE_INDEX_1_2_2 = "SIZE_INDEX_1_2_2";

    private static final String SIZE_INDEX_2_1_1 = "SIZE_INDEX_2_1_1";

    private static final String SIZE_INDEX_2_1_2 = "SIZE_INDEX_2_1_2";

    private static final String SIZE_INDEX_2_2_1 = "SIZE_INDEX_2_2_1";

    private static final String SIZE_INDEX_2_2_2 = "SIZE_INDEX_2_2_2";

    private static final String SIZE_POSITION_1_1_1 = "SIZE_INDEX_1_1_1";

    private static final String SIZE_POSITION_1_1_2 = "SIZE_INDEX_1_1_2";

    private static final String SIZE_POSITION_1_2_1 = "SIZE_INDEX_1_2_1";

    private static final String SIZE_POSITION_1_2_2 = "SIZE_INDEX_1_2_2";

    private static final String SIZE_POSITION_2_1_1 = "SIZE_INDEX_2_1_1";

    private static final String SIZE_POSITION_2_1_2 = "SIZE_INDEX_2_1_2";

    private static final String SIZE_POSITION_2_2_1 = "SIZE_INDEX_2_2_1";

    private static final String SIZE_POSITION_2_2_2 = "SIZE_INDEX_2_2_2";

    private static final String SIZE_DESCRIPTION_1_1_1_1 = "SIZE_DESCRIPTION_1_1_1_1";

    private static final String SIZE_DESCRIPTION_1_1_1_2 = "SIZE_DESCRIPTION_1_1_1_2";

    private static final String SIZE_DESCRIPTION_1_1_2_1 = "SIZE_DESCRIPTION_1_1_2_1";

    private static final String SIZE_DESCRIPTION_1_1_2_2 = "SIZE_DESCRIPTION_1_1_2_2";

    private static final String SIZE_DESCRIPTION_1_2_1_1 = "SIZE_DESCRIPTION_1_2_1_1";

    private static final String SIZE_DESCRIPTION_1_2_1_2 = "SIZE_DESCRIPTION_1_2_1_2";

    private static final String SIZE_DESCRIPTION_1_2_2_1 = "SIZE_DESCRIPTION_1_2_2_1";

    private static final String SIZE_DESCRIPTION_1_2_2_2 = "SIZE_DESCRIPTION_1_2_2_2";

    private static final String SIZE_DESCRIPTION_2_1_1_1 = "SIZE_DESCRIPTION_2_1_1_1";

    private static final String SIZE_DESCRIPTION_2_1_1_2 = "SIZE_DESCRIPTION_2_1_1_2";

    private static final String SIZE_DESCRIPTION_2_1_2_1 = "SIZE_DESCRIPTION_2_1_2_1";

    private static final String SIZE_DESCRIPTION_2_1_2_2 = "SIZE_DESCRIPTION_2_1_2_2";

    private static final String SIZE_DESCRIPTION_2_2_1_1 = "SIZE_DESCRIPTION_2_2_1_1";

    private static final String SIZE_DESCRIPTION_2_2_1_2 = "SIZE_DESCRIPTION_2_2_1_2";

    private static final String SIZE_DESCRIPTION_2_2_2_1 = "SIZE_DESCRIPTION_2_2_2_1";

    private static final String SIZE_DESCRIPTION_2_2_2_2 = "SIZE_DESCRIPTION_2_2_2_2";

    private static final String SIZE_DESCRIPTION_ID_1_1_1_1 = "000000";

    private static final String SIZE_DESCRIPTION_ID_1_1_1_2 = "000001";

    private static final String SIZE_DESCRIPTION_ID_1_1_2_1 = "000002";

    private static final String SIZE_DESCRIPTION_ID_1_1_2_2 = "000003";

    private static final String SIZE_DESCRIPTION_ID_1_2_1_1 = "000004";

    private static final String SIZE_DESCRIPTION_ID_1_2_1_2 = "000005";

    private static final String SIZE_DESCRIPTION_ID_1_2_2_1 = "000006";

    private static final String SIZE_DESCRIPTION_ID_1_2_2_2 = "000007";

    private static final String SIZE_DESCRIPTION_ID_2_1_1_1 = "000008";

    private static final String SIZE_DESCRIPTION_ID_2_1_1_2 = "000009";

    private static final String SIZE_DESCRIPTION_ID_2_1_2_1 = "000010";

    private static final String SIZE_DESCRIPTION_ID_2_1_2_2 = "000011";

    private static final String SIZE_DESCRIPTION_ID_2_2_1_1 = "000012";

    private static final String SIZE_DESCRIPTION_ID_2_2_1_2 = "000013";

    private static final String SIZE_DESCRIPTION_ID_2_2_2_1 = "111111";

    private static final String SIZE_DESCRIPTION_ID_2_2_2_2 = "001234";


    private static final String LANGUAGE1 = "EN";

    private static final String LANGUAGE2 = "FR";


    public  static List<ColourGroup> getDefaultColourGroups() {

        final List<ColourGroup> colourGroups = new ArrayList<>();

        final ColourGroup colourGroup1 = new ColourGroup();
        final ColourGroup colourGroup2 = new ColourGroup();
        colourGroup1.setGroupId(COLOUR_GROUP_ID_1);
        colourGroup1.setGroupCode(COLOUR_GROUP_CODE_1);
        colourGroup2.setGroupId(COLOUR_GROUP_ID_2);
        colourGroup2.setGroupCode(COLOUR_GROUP_CODE_2);
        final List<ColourGroupDescription> colourGroupDescriptions1 = new ArrayList<>();
        final List<ColourGroupDescription> colourGroupDescriptions2 = new ArrayList<>();
        colourGroupDescriptions1.addAll(asList(new ColourGroupDescription(LANGUAGE1, COLOUR_GROUP_DESC_1_1), new ColourGroupDescription(LANGUAGE2, COLOUR_GROUP_DESC_1_2 )));
        colourGroupDescriptions2.addAll(asList(new ColourGroupDescription(LANGUAGE1, COLOUR_GROUP_DESC_2_1), new ColourGroupDescription(LANGUAGE2, COLOUR_GROUP_DESC_2_2 )));
        colourGroup1.setGroupDescriptions(colourGroupDescriptions1);
        colourGroup2.setGroupDescriptions(colourGroupDescriptions2);
        final Colour colour1 = new Colour(COLOUR_CODE_1_1, new ArrayList<>(asList(new ColourDescription(LANGUAGE1, COLOUR_DESC_1_1_1, COLOUR_DESC_ID_1_1_1), new ColourDescription(LANGUAGE2, COLOUR_DESC_1_1_2, COLOUR_DESC_ID_1_1_2))));
        final Colour colour2 = new Colour(COLOUR_CODE_1_2, new ArrayList<>(asList(new ColourDescription(LANGUAGE1, COLOUR_DESC_1_2_1, COLOUR_DESC_ID_1_2_1), new ColourDescription(LANGUAGE2, COLOUR_DESC_1_2_2, COLOUR_DESC_ID_1_2_2))));
        final Colour colour3 = new Colour(COLOUR_CODE_2_1, new ArrayList<>(asList(new ColourDescription(LANGUAGE1, COLOUR_DESC_2_1_1, COLOUR_DESC_ID_2_1_1), new ColourDescription(LANGUAGE2, COLOUR_DESC_2_1_2, COLOUR_DESC_ID_2_1_2))));
        final Colour colour4 = new Colour(COLOUR_CODE_2_2, new ArrayList<>(asList(new ColourDescription(LANGUAGE1, COLOUR_DESC_2_2_1, COLOUR_DESC_ID_2_2_1), new ColourDescription(LANGUAGE2, COLOUR_DESC_2_2_2, COLOUR_DESC_ID_2_2_2))));
        colourGroup1.setColours(new ArrayList<>(asList(colour1, colour2)));
        colourGroup2.setColours(new ArrayList<>(asList(colour3, colour4)));
        colourGroups.addAll(asList(colourGroup1, colourGroup2));

        return colourGroups;
    }

    public  static List<PrimarySizeCategory> getDefaultPrimarySizeCategories() {

        final List<PrimarySizeCategory> primarySizeCategories = new ArrayList<>();
        final PrimarySizeCategory primarySizeCategory1 = new PrimarySizeCategory();
        final PrimarySizeCategory primarySizeCategory2 = new PrimarySizeCategory();

        buildCategoryList(primarySizeCategory1, primarySizeCategory2);

        primarySizeCategories.addAll(asList(primarySizeCategory1, primarySizeCategory2));

        return primarySizeCategories;

    }

    public  static List<SecondarySizeCategory> getDefaultSecondarySizeCategories() {

        final List<SecondarySizeCategory> secondarySizeCategories = new ArrayList<>();
        final SecondarySizeCategory secondarySizeCategory1 = new SecondarySizeCategory();
        final SecondarySizeCategory secondarySizeCategory2 = new SecondarySizeCategory();

        buildCategoryList(secondarySizeCategory1, secondarySizeCategory2);

        secondarySizeCategories.addAll(asList(secondarySizeCategory1, secondarySizeCategory2));

        return secondarySizeCategories;

    }

    private static void buildCategoryList(SizeCategory sizeCategory1, SizeCategory sizeCategory2) {
        sizeCategory1.setCategoryName(CATEGORY_NAME_1);
        sizeCategory1.setCategoryId(CATEGORY_ID_1);
        sizeCategory2.setCategoryName(CATEGORY_NAME_2);
        sizeCategory2.setCategoryId(CATEGORY_ID_2);

        final SizeCategoryDescription sizeCategoryDescription1 = buildSizeCategoryDescriptions(LANGUAGE1, CATEGORY_DESC_1_1);
        final SizeCategoryDescription sizeCategoryDescription2 = buildSizeCategoryDescriptions(LANGUAGE2, CATEGORY_DESC_1_2);
        final SizeCategoryDescription sizeCategoryDescription3 = buildSizeCategoryDescriptions(LANGUAGE1, CATEGORY_DESC_2_1);
        final SizeCategoryDescription sizeCategoryDescription4 = buildSizeCategoryDescriptions(LANGUAGE2, CATEGORY_DESC_2_2);

        final SizeRange range1 = buildSizeRange(RANGE_ID_1_1, RANGE_CODE_1_1);
        final SizeRange range2 = buildSizeRange(RANGE_ID_1_2, RANGE_CODE_1_2);
        final SizeRange range3 = buildSizeRange(RANGE_ID_2_1, RANGE_CODE_2_1);
        final SizeRange range4 = buildSizeRange(RANGE_ID_2_2, RANGE_CODE_2_2);

        final Size size1 = buildSizeAndDescriptions(SIZE_INDEX_1_1_1, SIZE_POSITION_1_1_1, LANGUAGE1, SIZE_DESCRIPTION_1_1_1_1, SIZE_DESCRIPTION_ID_1_1_1_1, LANGUAGE2, SIZE_DESCRIPTION_1_1_1_2, SIZE_DESCRIPTION_ID_1_1_1_2);
        final Size size2 = buildSizeAndDescriptions(SIZE_INDEX_1_1_2, SIZE_POSITION_1_1_2, LANGUAGE1, SIZE_DESCRIPTION_1_1_2_1, SIZE_DESCRIPTION_ID_1_1_2_1, LANGUAGE2, SIZE_DESCRIPTION_1_1_2_2, SIZE_DESCRIPTION_ID_1_1_2_2);
        final Size size3 = buildSizeAndDescriptions(SIZE_INDEX_1_2_1, SIZE_POSITION_1_2_1, LANGUAGE1, SIZE_DESCRIPTION_1_2_1_1, SIZE_DESCRIPTION_ID_1_2_1_1, LANGUAGE2, SIZE_DESCRIPTION_1_2_1_2, SIZE_DESCRIPTION_ID_1_2_1_2);
        final Size size4 = buildSizeAndDescriptions(SIZE_INDEX_1_2_2, SIZE_POSITION_1_2_2, LANGUAGE1, SIZE_DESCRIPTION_1_2_2_1, SIZE_DESCRIPTION_ID_1_2_2_1, LANGUAGE2, SIZE_DESCRIPTION_1_2_2_2, SIZE_DESCRIPTION_ID_1_2_2_2);
        final Size size5 = buildSizeAndDescriptions(SIZE_INDEX_2_1_1, SIZE_POSITION_2_1_1, LANGUAGE1, SIZE_DESCRIPTION_2_1_1_1, SIZE_DESCRIPTION_ID_2_1_1_1, LANGUAGE2, SIZE_DESCRIPTION_2_1_1_2, SIZE_DESCRIPTION_ID_2_1_1_2);
        final Size size6 = buildSizeAndDescriptions(SIZE_INDEX_2_1_2, SIZE_POSITION_2_1_2, LANGUAGE1, SIZE_DESCRIPTION_2_1_2_1, SIZE_DESCRIPTION_ID_2_1_2_1, LANGUAGE2, SIZE_DESCRIPTION_2_1_2_2, SIZE_DESCRIPTION_ID_2_1_2_2);
        final Size size7 = buildSizeAndDescriptions(SIZE_INDEX_2_2_1, SIZE_POSITION_2_2_1, LANGUAGE1, SIZE_DESCRIPTION_2_2_1_1, SIZE_DESCRIPTION_ID_2_2_1_1, LANGUAGE2, SIZE_DESCRIPTION_2_2_1_2, SIZE_DESCRIPTION_ID_2_2_1_2);
        final Size size8 = buildSizeAndDescriptions(SIZE_INDEX_2_2_2, SIZE_POSITION_2_2_2, LANGUAGE1, SIZE_DESCRIPTION_2_2_2_1, SIZE_DESCRIPTION_ID_2_2_2_1, LANGUAGE2, SIZE_DESCRIPTION_2_2_2_2, SIZE_DESCRIPTION_ID_2_2_2_2);

        sizeCategory1.setCategoryDescriptions(asList(sizeCategoryDescription1, sizeCategoryDescription2));
        sizeCategory2.setCategoryDescriptions(asList(sizeCategoryDescription3, sizeCategoryDescription4));

        range1.setSizes(new ArrayList<>(asList(size1, size2)));
        range2.setSizes(new ArrayList<>(asList(size3, size4)));
        range3.setSizes(new ArrayList<>(asList(size5, size6)));
        range4.setSizes(new ArrayList<>(asList(size7, size8)));

        sizeCategory1.setRanges(new ArrayList<>(asList(range1, range2)));
        sizeCategory2.setRanges(new ArrayList<>(asList(range3, range4)));
    }

    private static SizeCategoryDescription buildSizeCategoryDescriptions(String language, String categoryDesc) {
        return new SizeCategoryDescription(language, categoryDesc);

    }

    private static SizeRange buildSizeRange(String rangeId, String rangeCode) {

        return new SizeRange(rangeId, rangeCode, null);

    }

    private static Size buildSizeAndDescriptions(String index, String position, String language1, String description1, String descriptionId1, String language2, String description2, String descriptionId2) {

        return new Size(index , position, asList(new SizeDescription(language1, description1, descriptionId1), new SizeDescription(language2, description2, descriptionId2)));

    }

}
