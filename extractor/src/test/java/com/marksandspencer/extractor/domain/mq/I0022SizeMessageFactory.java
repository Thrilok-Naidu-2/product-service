package com.marksandspencer.extractor.domain.mq;

import static com.marksandspencer.extractor.domain.SizeFactoryConstants.CATEGORY_DESCRIPTION_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.CATEGORY_DESCRIPTION_1_2;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.CATEGORY_DESCRIPTION_2_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.CATEGORY_ID_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.CATEGORY_ID_2;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.CATEGORY_NAME_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.CATEGORY_NAME_2;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.MESSAGE_CREATED_AT;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.MESSAGE_ID;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.RANGE_CODE_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.RANGE_CODE_1_2;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.RANGE_CODE_2_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.RANGE_ID_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.RANGE_ID_1_2;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.RANGE_ID_2_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.RANGE_NODE_LEVEL;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_CATEGORY_NODE_LEVEL;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_DESCRIPTION_1_1_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_DESCRIPTION_1_1_1_2;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_DESCRIPTION_1_1_2_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_DESCRIPTION_1_2_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_DESCRIPTION_2_1_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_DESCRIPTION_ID_1_1_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_DESCRIPTION_ID_1_1_1_2;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_DESCRIPTION_ID_1_1_2_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_DESCRIPTION_ID_1_2_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_DESCRIPTION_ID_2_1_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_INDEX_1_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_INDEX_1_1_2;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_INDEX_1_2_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_INDEX_2_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_POSITION_1_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_POSITION_1_1_2;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_POSITION_1_2_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_POSITION_2_1_1;
import static com.marksandspencer.extractor.domain.mq.I0022MessageFactory.i0022_createdAt;
import static com.marksandspencer.extractor.domain.mq.I0022MessageFactory.i0022_idoc;
import static com.marksandspencer.extractor.domain.mq.I0022MessageFactory.i0022_message;
import static com.marksandspencer.extractor.domain.mq.I0022MessageFactory.i0022_messageId;
import static com.marksandspencer.extractor.domain.mq.I0022MessageFactory.i0022_node;
import static com.marksandspencer.extractor.domain.mq.I0022MessageFactory.i0022_nodeDescription;
import static com.marksandspencer.extractor.domain.mq.I0022MessageFactory.i0022_nodeValue;
import static com.marksandspencer.extractor.domain.mq.I0022MessageFactory.i0022_nodeValueDescription;

public class I0022SizeMessageFactory {

    public static final String LANG_EN = "E";

    public static final String LANG_FR = "F";

    public static I0022Message getDefaultI0022SizeMessage(String messageTypeCode) {
        return i0022_message(
                i0022_createdAt(MESSAGE_CREATED_AT),
                i0022_messageId(MESSAGE_ID),
                i0022_idoc(
                        messageTypeCode,
                        i0022_node(
                                CATEGORY_ID_1,
                                CATEGORY_NAME_1,
                                SIZE_CATEGORY_NODE_LEVEL,
                                i0022_nodeDescription(
                                        LANG_EN,
                                        CATEGORY_DESCRIPTION_1_1
                                ),
                                i0022_nodeDescription(
                                        LANG_FR,
                                        CATEGORY_DESCRIPTION_1_2
                                )
                        ),
                        i0022_node(
                                RANGE_ID_1_1,
                                RANGE_CODE_1_1,
                                RANGE_NODE_LEVEL,
                                CATEGORY_ID_1,
                                i0022_nodeValue(
                                        SIZE_INDEX_1_1_1,
                                        SIZE_POSITION_1_1_1,
                                        i0022_nodeValueDescription(
                                                LANG_EN,
                                                SIZE_DESCRIPTION_1_1_1_1,
                                                SIZE_DESCRIPTION_ID_1_1_1_1
                                        ),
                                        i0022_nodeValueDescription(
                                                LANG_FR,
                                                SIZE_DESCRIPTION_1_1_1_2,
                                                SIZE_DESCRIPTION_ID_1_1_1_2
                                        )
                                ),
                                i0022_nodeValue(
                                        SIZE_INDEX_1_1_2,
                                        SIZE_POSITION_1_1_2,
                                        i0022_nodeValueDescription(
                                                LANG_EN,
                                                SIZE_DESCRIPTION_1_1_2_1,
                                                SIZE_DESCRIPTION_ID_1_1_2_1
                                        )
                                )
                        ),
                        i0022_node(
                                RANGE_ID_1_2,
                                RANGE_CODE_1_2,
                                RANGE_NODE_LEVEL,
                                CATEGORY_ID_1,
                                i0022_nodeValue(
                                        SIZE_INDEX_1_2_1,
                                        SIZE_POSITION_1_2_1,
                                        i0022_nodeValueDescription(
                                                LANG_EN,
                                                SIZE_DESCRIPTION_1_2_1_1,
                                                SIZE_DESCRIPTION_ID_1_2_1_1
                                        )
                                )
                        )
                ),
                i0022_idoc(
                        messageTypeCode,
                        i0022_node(
                                CATEGORY_ID_2,
                                CATEGORY_NAME_2,
                                SIZE_CATEGORY_NODE_LEVEL,
                                i0022_nodeDescription(
                                        LANG_EN,
                                        CATEGORY_DESCRIPTION_2_1
                                )
                        ),
                        i0022_node(
                                RANGE_ID_2_1,
                                RANGE_CODE_2_1,
                                RANGE_NODE_LEVEL,
                                CATEGORY_ID_2,
                                i0022_nodeValue(
                                        SIZE_INDEX_2_1_1,
                                        SIZE_POSITION_2_1_1,
                                        i0022_nodeValueDescription(
                                                LANG_EN,
                                                SIZE_DESCRIPTION_2_1_1_1,
                                                SIZE_DESCRIPTION_ID_2_1_1_1
                                        )
                                )
                        )
                )
        );
    }

}
