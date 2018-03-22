package com.marksandspencer.extractor.referencedata.factory;

import com.marksandspencer.extractor.domain.persistence.referencedata.ColourDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.Colour;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroupDescription;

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
            colourDescriptions.add(colourDescription1);
            colourDescription1.setLanguage("FR");
            colourDescription2.setId(COLOUR_DESC_ID2 + i);
            colourDescription2.setDescription(COLOUR_DESC2 + i);
            colourDescriptions.add(colourDescription2);
            colour.setDescriptions(colourDescriptions);
            colourGroup.setColours(asList(colour));
            colourGroups.add(colourGroup);


        }

        return colourGroups;
    }

}
