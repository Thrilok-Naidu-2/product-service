package com.marksandspencer.extractor.referencedata.factory;

import com.marksandspencer.extractor.domain.persistence.referencedata.ColourDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.Colour;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroupDescription;

import java.util.ArrayList;
import java.util.List;

import static org.codehaus.groovy.runtime.InvokerHelper.asList;

public class ReferenceDataFactory {

    private static final String COLOUR_GROUP_CODE = "GROUP_CODE_";

    private static final String COLOUR_GROUP_ID = "GROUP_ID_";

    private static final String COLOUR_GROUP_DESC = "GROUP_DESC_";

    private static final String COLOUR_CODE = "COLOUR_";

    private static final String COLOUR_DESC = "COLOUR_DESC_";

    private static final String COLOUR_DESC_ID = "COLOUR_DESC_ID_";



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
            ColourDescription colourDescription = new ColourDescription();
            List<ColourDescription> colourDescriptions = new ArrayList<>();
            colour.setCode(COLOUR_CODE + i);
            colourDescription.setLanguage("EN");
            colourDescription.setId(COLOUR_DESC_ID + i);
            colourDescription.setDescription(COLOUR_DESC + i);
            colourDescriptions.add(colourDescription);
            colour.setDescriptions(colourDescriptions);
            colourGroup.setColours(asList(colour));
            colourGroups.add(colourGroup);


        }

        return colourGroups;
    }

   /* public  static Colour getColour(final String colourCode, final String colourDesc) {

        final Colour colour = new Colour();
        colour.setCode(colourCode);
        final ColourDescription colourDescription = new ColourDescription();
        final List<ColourDescription> colourDescriptions = new ArrayList<>();
        colourDescription.setDescription(colourDesc);
        colourDescription.setLanguage("EN");
        colourDescriptions.add(colourDescription);
        colour.setDescriptions(colourDescriptions);

        return colour;
    }*/

}
