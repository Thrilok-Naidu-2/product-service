package com.marksandspencer.extractor.domain.mq;

import com.marksandspencer.extractor.domain.persistence.referencedata.ReferenceDataType;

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
import static com.marksandspencer.extractor.domain.ColourFactoryConstants.MESSAGE_CREATED_AT;
import static com.marksandspencer.extractor.domain.ColourFactoryConstants.MESSAGE_ID;
import static com.marksandspencer.extractor.domain.mq.I0022MessageFactory.i0022_createdAt;
import static com.marksandspencer.extractor.domain.mq.I0022MessageFactory.i0022_idoc;
import static com.marksandspencer.extractor.domain.mq.I0022MessageFactory.i0022_message;
import static com.marksandspencer.extractor.domain.mq.I0022MessageFactory.i0022_messageId;
import static com.marksandspencer.extractor.domain.mq.I0022MessageFactory.i0022_node;
import static com.marksandspencer.extractor.domain.mq.I0022MessageFactory.i0022_nodeDescription;
import static com.marksandspencer.extractor.domain.mq.I0022MessageFactory.i0022_nodeValue;
import static com.marksandspencer.extractor.domain.mq.I0022MessageFactory.i0022_nodeValueDescription;

public class I0022ColourMessageFactory {

    public static final String COLOUR_MESSAGE = ReferenceDataType.COLOUR.getcode();

    public static final String LANG_EN = "E";

    public static final String LANG_FR = "F";

    public static String COLOUR_GROUP_NODE_LEVEL = "02";

    public static I0022Message getDefaultI0022ColourMessage() {
        return i0022_message(
                i0022_createdAt(MESSAGE_CREATED_AT),
                i0022_messageId(MESSAGE_ID),
                i0022_idoc(
                        COLOUR_MESSAGE,
                        i0022_node(
                                COLOUR_GROUP_ID_1,
                                COLOUR_GROUP_CODE_1,
                                COLOUR_GROUP_NODE_LEVEL,
                                newArrayList(
                                        i0022_nodeDescription(
                                                LANG_EN,
                                                COLOUR_GROUP_DESCRIPTION_1_1
                                        ),
                                        i0022_nodeDescription(
                                                LANG_FR,
                                                COLOUR_GROUP_DESCRIPTION_1_2
                                        )
                                ),
                                newArrayList(
                                        i0022_nodeValue(
                                                COLOUR_CODE_1_1,
                                                i0022_nodeValueDescription(
                                                        LANG_EN,
                                                        COLOUR_DESCRIPTION_1_1_1,
                                                        COLOUR_ID_1_1_1
                                                ),
                                                i0022_nodeValueDescription(
                                                        LANG_FR,
                                                        COLOUR_DESCRIPTION_1_1_2,
                                                        COLOUR_ID_1_1_2
                                                )
                                        ),
                                        i0022_nodeValue(
                                                COLOUR_CODE_1_2,
                                                i0022_nodeValueDescription(
                                                        LANG_EN,
                                                        COLOUR_DESCRIPTION_1_2_1,
                                                        COLOUR_ID_1_2_1
                                                ),
                                                i0022_nodeValueDescription(
                                                        LANG_FR,
                                                        COLOUR_DESCRIPTION_1_2_2,
                                                        COLOUR_ID_1_2_2
                                                )
                                        )
                                )
                        )
                ),
                i0022_idoc(
                        COLOUR_MESSAGE,
                        i0022_node(
                                COLOUR_GROUP_ID_2,
                                COLOUR_GROUP_CODE_2,
                                COLOUR_GROUP_NODE_LEVEL,
                                newArrayList(
                                        i0022_nodeDescription(
                                                LANG_EN,
                                                COLOUR_GROUP_DESCRIPTION_2_1
                                        )
                                ),
                                newArrayList(
                                        i0022_nodeValue(
                                                COLOUR_CODE_2_1,
                                                i0022_nodeValueDescription(
                                                        LANG_EN,
                                                        COLOUR_DESCRIPTION_2_1_1,
                                                        COLOUR_ID_2_1_1
                                                )
                                        )
                                )
                        )
                )
        );
    }
}
