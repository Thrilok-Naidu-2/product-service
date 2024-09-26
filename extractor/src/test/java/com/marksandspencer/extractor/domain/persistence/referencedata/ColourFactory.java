package com.marksandspencer.extractor.domain.persistence.referencedata;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

import static com.google.common.collect.Lists.newArrayList;
import static com.marksandspencer.extractor.domain.ColourFactoryConstants.COLOUR_CODE_1_1;
import static com.marksandspencer.extractor.domain.ColourFactoryConstants.COLOUR_CODE_1_2;
import static com.marksandspencer.extractor.domain.ColourFactoryConstants.COLOUR_CODE_2_1;
import static com.marksandspencer.extractor.domain.ColourFactoryConstants.COLOUR_DESCRIPTION_1_1_1;
import static com.marksandspencer.extractor.domain.ColourFactoryConstants.COLOUR_DESCRIPTION_1_1_2;
import static com.marksandspencer.extractor.domain.ColourFactoryConstants.COLOUR_DESCRIPTION_1_2_1;
import static com.marksandspencer.extractor.domain.ColourFactoryConstants.COLOUR_DESCRIPTION_1_2_2;
import static com.marksandspencer.extractor.domain.ColourFactoryConstants.COLOUR_DESCRIPTION_2_1_1;
import static com.marksandspencer.extractor.domain.ColourFactoryConstants.COLOUR_GROUP_CODE_1;
import static com.marksandspencer.extractor.domain.ColourFactoryConstants.COLOUR_GROUP_CODE_2;
import static com.marksandspencer.extractor.domain.ColourFactoryConstants.COLOUR_GROUP_DESCRIPTION_1_1;
import static com.marksandspencer.extractor.domain.ColourFactoryConstants.COLOUR_GROUP_DESCRIPTION_1_2;
import static com.marksandspencer.extractor.domain.ColourFactoryConstants.COLOUR_GROUP_DESCRIPTION_2_1;
import static com.marksandspencer.extractor.domain.ColourFactoryConstants.COLOUR_GROUP_ID_1;
import static com.marksandspencer.extractor.domain.ColourFactoryConstants.COLOUR_GROUP_ID_2;
import static com.marksandspencer.extractor.domain.ColourFactoryConstants.COLOUR_ID_1_1_1;
import static com.marksandspencer.extractor.domain.ColourFactoryConstants.COLOUR_ID_1_1_2;
import static com.marksandspencer.extractor.domain.ColourFactoryConstants.COLOUR_ID_1_2_1;
import static com.marksandspencer.extractor.domain.ColourFactoryConstants.COLOUR_ID_1_2_2;
import static com.marksandspencer.extractor.domain.ColourFactoryConstants.COLOUR_ID_2_1_1;
import static com.marksandspencer.extractor.domain.ColourFactoryConstants.LAST_UPDATED_SOURCE;
import static com.marksandspencer.extractor.domain.ColourFactoryConstants.MESSAGE_ID;
import static java.util.Arrays.asList;

public class ColourFactory {

    public static final String LANG_EN = "EN";

    public static final String LANG_FR = "FR";

    public static ColourGroup colourGroup(Instant lastUpdatedSource, String messageId, String groupId, String groupCode, List<ColourGroupDescription> groupDescriptions, List<Colour> colours) {
        return new ColourGroup(groupId, groupCode, groupDescriptions, colours, lastUpdatedSource, messageId);
    }
    
    public static ColourGroupDescription groupDescription(String language, String description) {
        return new ColourGroupDescription(language, description);
    }
    
    public static Colour colour(String code, ColourDescription... descriptions) {
        return new Colour(code, asList(descriptions));
    }
    
    public static ColourDescription colourDescription(String language, String description, String id) {
        return new ColourDescription(language, description, id);
    }

    public static List<ColourGroup> getDefaultColourGroups() {
        return newArrayList(
                colourGroup(
                        LAST_UPDATED_SOURCE,
                        MESSAGE_ID,
                        COLOUR_GROUP_ID_1,
                        COLOUR_GROUP_CODE_1,
                        newArrayList(
                                groupDescription(
                                        LANG_EN,
                                        COLOUR_GROUP_DESCRIPTION_1_1
                                ),
                                groupDescription(
                                        LANG_FR,
                                        COLOUR_GROUP_DESCRIPTION_1_2
                                )
                        ),
                        newArrayList(
                                colour_1_1(),
                                colour_1_2()
                        )
                ),
                colourGroup(
                        LAST_UPDATED_SOURCE,
                        MESSAGE_ID,
                        COLOUR_GROUP_ID_2,
                        COLOUR_GROUP_CODE_2,
                        newArrayList(
                                groupDescription(
                                        LANG_EN,
                                        COLOUR_GROUP_DESCRIPTION_2_1
                                )
                        ),
                        newArrayList(
                                colour_2_1()
                        )
                )
        );
    }

    public static Colour colour_1_1() {
        return colour(
                COLOUR_CODE_1_1,
                colourDescription(
                        LANG_EN,
                        COLOUR_DESCRIPTION_1_1_1,
                        COLOUR_ID_1_1_1
                ),
                colourDescription(
                        LANG_FR,
                        COLOUR_DESCRIPTION_1_1_2,
                        COLOUR_ID_1_1_2
                )
        );
    }

    public static Colour colour_1_2() {
        return colour(
                COLOUR_CODE_1_2,
                colourDescription(
                        LANG_EN,
                        COLOUR_DESCRIPTION_1_2_1,
                        COLOUR_ID_1_2_1
                ),
                colourDescription(
                        LANG_FR,
                        COLOUR_DESCRIPTION_1_2_2,
                        COLOUR_ID_1_2_2
                )
        );
    }

    public static Colour colour_2_1() {
        return colour(
                COLOUR_CODE_2_1,
                colourDescription(
                        LANG_EN,
                        COLOUR_DESCRIPTION_2_1_1,
                        COLOUR_ID_2_1_1
                )
        );
    }

    public static Collection<Colour> getDefaultColoursForAllGroups() {
        return asList(colour_1_1(), colour_1_2(), colour_2_1());
    }

}