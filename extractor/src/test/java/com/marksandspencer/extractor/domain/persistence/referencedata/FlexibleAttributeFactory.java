package com.marksandspencer.extractor.domain.persistence.referencedata;

import java.time.Instant;
import java.util.List;

import static com.google.common.collect.Lists.newArrayList;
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
import static com.marksandspencer.extractor.domain.FlexibleAttributeFactoryConstants.LAST_UPDATED_SOURCE;
import static com.marksandspencer.extractor.domain.FlexibleAttributeFactoryConstants.MESSAGE_ID;
import static java.util.Arrays.asList;

public class FlexibleAttributeFactory {

    public static final String LANG_EN = "EN";

    public static final String LANG_FR = "FR";

    public static FlexibleAttribute flexibleAttribute(Instant lastUpdatedSource, String messageId, String flexAttribute, Attribute attribute) {
        return new FlexibleAttribute(flexAttribute, attribute, lastUpdatedSource, messageId);
    }

    public static Attribute attribute(String id, String code, List<AttributeDescription> descriptions, List<AttributeValue> values) {
        return new Attribute(id, code, descriptions, values);
    }

    public static Attribute attribute(String id, String code, List<AttributeDescription> descriptions) {
        return attribute(id, code, descriptions, newArrayList());
    }
    
    public static AttributeDescription attributeDescription(String language, String description) {
        return new AttributeDescription(language, description);
    }

    public static AttributeValue attributeValue(String id, AttributeValueDescription... descriptions) {
        return new AttributeValue(id, asList(descriptions));
    }

    public static AttributeValueDescription attributeValueDescription(String language, String description) {
        return new AttributeValueDescription(language, description);
    }
    
    public static List<FlexibleAttribute> getDefaultFlexibleAttributes() {
        return newArrayList(
                flexibleAttribute(
                        LAST_UPDATED_SOURCE,
                        MESSAGE_ID,
                        FLEX_ATTRIBUTE_NAME_1,
                        attribute(
                            ATTRIBUTE_ID_1,
                            ATTRIBUTE_CODE_1,
                            newArrayList(
                                attributeDescription(
                                    LANG_EN,
                                    ATTRIBUTE_DESCRIPTION_1_1
                                ),
                                attributeDescription(
                                    LANG_FR,
                                    ATTRIBUTE_DESCRIPTION_1_2
                                )
                            ),
                            newArrayList(
                                attributeValue_1_1(),
                                attributeValue_1_2()
                            )
                        )
                ),
                flexibleAttribute(
                        LAST_UPDATED_SOURCE,
                        MESSAGE_ID,
                        FLEX_ATTRIBUTE_NAME_2,
                        attribute(
                                ATTRIBUTE_ID_2,
                                ATTRIBUTE_CODE_2,
                                newArrayList(
                                        attributeDescription(
                                                LANG_EN,
                                                ATTRIBUTE_DESCRIPTION_2_1
                                        ),
                                        attributeDescription(
                                                LANG_FR,
                                                ATTRIBUTE_DESCRIPTION_2_2
                                        )
                                )
                        )
                )
        );
    }

    public static AttributeValue attributeValue_1_1() {
        return attributeValue(
                ATTRIBUTE_VALUE_ID_1,
                attributeValueDescription(
                        LANG_EN,
                        ATTRIBUTE_VALUE_DESCRIPTION_1_1
                ),
                attributeValueDescription(
                        LANG_FR,
                        ATTRIBUTE_VALUE_DESCRIPTION_1_2
                )
        );
    }

    public static AttributeValue attributeValue_1_2() {
        return attributeValue(
                ATTRIBUTE_VALUE_ID_2,
                attributeValueDescription(
                        LANG_EN,
                        ATTRIBUTE_VALUE_DESCRIPTION_2_1
                ),
                attributeValueDescription(
                        LANG_FR,
                        ATTRIBUTE_VALUE_DESCRIPTION_2_2
                )
        );
    }
}