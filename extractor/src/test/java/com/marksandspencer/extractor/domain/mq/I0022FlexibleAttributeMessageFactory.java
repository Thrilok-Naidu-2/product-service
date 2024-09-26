package com.marksandspencer.extractor.domain.mq;

import com.marksandspencer.extractor.domain.persistence.referencedata.ReferenceDataType;

import static com.marksandspencer.extractor.domain.FlexibleAttributeFactoryConstants.ATTRIBUTE_CODE_1;
import static com.marksandspencer.extractor.domain.FlexibleAttributeFactoryConstants.ATTRIBUTE_CODE_2;
import static com.marksandspencer.extractor.domain.FlexibleAttributeFactoryConstants.ATTRIBUTE_DESCRIPTION_1_1;
import static com.marksandspencer.extractor.domain.FlexibleAttributeFactoryConstants.ATTRIBUTE_DESCRIPTION_1_2;
import static com.marksandspencer.extractor.domain.FlexibleAttributeFactoryConstants.ATTRIBUTE_DESCRIPTION_2_1;
import static com.marksandspencer.extractor.domain.FlexibleAttributeFactoryConstants.ATTRIBUTE_DESCRIPTION_2_2;
import static com.marksandspencer.extractor.domain.FlexibleAttributeFactoryConstants.ATTRIBUTE_ID_1;
import static com.marksandspencer.extractor.domain.FlexibleAttributeFactoryConstants.ATTRIBUTE_ID_2;
import static com.marksandspencer.extractor.domain.FlexibleAttributeFactoryConstants.ATTRIBUTE_VALUE_DESCRIPTION_1_1;
import static com.marksandspencer.extractor.domain.FlexibleAttributeFactoryConstants.ATTRIBUTE_VALUE_DESCRIPTION_1_2;
import static com.marksandspencer.extractor.domain.FlexibleAttributeFactoryConstants.ATTRIBUTE_VALUE_DESCRIPTION_2_1;
import static com.marksandspencer.extractor.domain.FlexibleAttributeFactoryConstants.ATTRIBUTE_VALUE_DESCRIPTION_2_2;
import static com.marksandspencer.extractor.domain.FlexibleAttributeFactoryConstants.ATTRIBUTE_VALUE_ID_1;
import static com.marksandspencer.extractor.domain.FlexibleAttributeFactoryConstants.ATTRIBUTE_VALUE_ID_2;
import static com.marksandspencer.extractor.domain.FlexibleAttributeFactoryConstants.FLEX_ATTRIBUTE_NAME_1;
import static com.marksandspencer.extractor.domain.FlexibleAttributeFactoryConstants.FLEX_ATTRIBUTE_NAME_2;
import static com.marksandspencer.extractor.domain.FlexibleAttributeFactoryConstants.MESSAGE_CREATED_AT;
import static com.marksandspencer.extractor.domain.FlexibleAttributeFactoryConstants.MESSAGE_ID;
import static com.marksandspencer.extractor.domain.mq.I0022MessageFactory.i0022_createdAt;
import static com.marksandspencer.extractor.domain.mq.I0022MessageFactory.i0022_idoc;
import static com.marksandspencer.extractor.domain.mq.I0022MessageFactory.i0022_message;
import static com.marksandspencer.extractor.domain.mq.I0022MessageFactory.i0022_messageId;
import static com.marksandspencer.extractor.domain.mq.I0022MessageFactory.i0022_node;
import static com.marksandspencer.extractor.domain.mq.I0022MessageFactory.i0022_nodeDescription;
import static com.marksandspencer.extractor.domain.mq.I0022MessageFactory.i0022_nodeValue;
import static com.marksandspencer.extractor.domain.mq.I0022MessageFactory.i0022_nodeValueDescription;

public class I0022FlexibleAttributeMessageFactory {

    public static final String FLEXIBLE_ATTRIBUTE_MESSAGE = ReferenceDataType.FLEXIBLE_ATTRIBUTE.getcode();

    public static final String LANG_EN = "E";

    public static final String LANG_FR = "F";

    public static final String ATTRIBUTE_NODE_LEVEL = "01";

    public static final String ATTRIBUTE_VALUE_NODE_LEVEL = "02";

    public static I0022Message getDefaultI0022FlexibleAttributeMessage() {
        return i0022_message(
                i0022_createdAt(MESSAGE_CREATED_AT),
                i0022_messageId(MESSAGE_ID),
                i0022_idoc(
                        FLEXIBLE_ATTRIBUTE_MESSAGE,
                        FLEX_ATTRIBUTE_NAME_1,
                        i0022_node(
                                ATTRIBUTE_CODE_1,
                                ATTRIBUTE_ID_1,
                                ATTRIBUTE_NODE_LEVEL,
                                i0022_nodeDescription(
                                        LANG_EN,
                                        ATTRIBUTE_DESCRIPTION_1_1
                                ),
                                i0022_nodeDescription(
                                        LANG_FR,
                                        ATTRIBUTE_DESCRIPTION_1_2
                                )
                        ),
                        i0022_node(
                                ATTRIBUTE_CODE_2,
                                ATTRIBUTE_ID_2,
                                ATTRIBUTE_VALUE_NODE_LEVEL,
                                ATTRIBUTE_CODE_1,
                                i0022_nodeValue(
                                        ATTRIBUTE_VALUE_ID_1,
                                        i0022_nodeValueDescription(
                                                LANG_EN,
                                                ATTRIBUTE_VALUE_DESCRIPTION_1_1
                                        ),
                                        i0022_nodeValueDescription(
                                                LANG_FR,
                                                ATTRIBUTE_VALUE_DESCRIPTION_1_2
                                        )
                                ),
                                i0022_nodeValue(
                                        ATTRIBUTE_VALUE_ID_2,
                                        i0022_nodeValueDescription(
                                                LANG_EN,
                                                ATTRIBUTE_VALUE_DESCRIPTION_2_1
                                        ),
                                        i0022_nodeValueDescription(
                                                LANG_FR,
                                                ATTRIBUTE_VALUE_DESCRIPTION_2_2
                                        )
                                )
                        )
                ),
                i0022_idoc(
                        FLEXIBLE_ATTRIBUTE_MESSAGE,
                        FLEX_ATTRIBUTE_NAME_2,
                        i0022_node(
                                ATTRIBUTE_CODE_2,
                                ATTRIBUTE_ID_2,
                                ATTRIBUTE_NODE_LEVEL,
                                i0022_nodeDescription(
                                        LANG_EN,
                                        ATTRIBUTE_DESCRIPTION_2_1
                                ),
                                i0022_nodeDescription(
                                        LANG_FR,
                                        ATTRIBUTE_DESCRIPTION_2_2
                                )
                        )
                )
        );
    }
}
