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

    private static final String SIZE_INDEX = "INDEX_";

    private static final String SIZE_POSITION = "POSITION_";

    private static final String SIZE_DESC_ID = "0001";

    private static final String LANGUAGE_1 = "EN";

    private static final String LANGUAGE_2 = "FR";

    private static final String SIZE_DESC1 = "SIZE_DESC1";

    private static final String SIZE_DESC2 = "SIZE_DESC2";

    private static final String SEPARATOR_STR = "_";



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
            Colour colour = new Colour();
            ColourDescription colourDescription1 = new ColourDescription();
            ColourDescription colourDescription2 = new ColourDescription();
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
            List<SizeRange> ranges = new ArrayList<>();
            for (int j = 0; j < 5 ; j++) {
                final SizeRange range = new SizeRange();
                range.setRangeCode(RANGE_CODE +  i + SEPARATOR_STR +  j);
                range.setRangeId(RANGE_ID + i + "_" +  j);
                List<Size> sizes = new ArrayList<>();
                Size size = new Size();
                size.setIndex(SIZE_INDEX +  i + SEPARATOR_STR +  j);
                size.setPosition(SIZE_POSITION +  i + SEPARATOR_STR +  j);
                List<SizeDescription> descs = new ArrayList<>();
                SizeDescription desc1 = new SizeDescription();
                desc1.setLanguage(LANGUAGE_1);
                desc1.setDescription(SIZE_DESC1 + i + SEPARATOR_STR +  j);
                SizeDescription desc2 = new SizeDescription();
                desc1.setLanguage(LANGUAGE_2);
                desc1.setDescription(SIZE_DESC2 + i + SEPARATOR_STR +  j);
                descs.add(desc1);
                descs.add(desc2);
                size.setDescriptions(descs);
                sizes.add(size);
                ranges.add(range);
            }




        }

        return primarySizeCategories;
    }


}
