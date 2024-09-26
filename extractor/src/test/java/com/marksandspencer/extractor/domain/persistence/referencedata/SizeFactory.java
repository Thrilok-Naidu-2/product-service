package com.marksandspencer.extractor.domain.persistence.referencedata;

import java.time.Instant;
import java.util.List;

import static com.google.common.collect.Lists.newArrayList;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.CATEGORY_DESCRIPTION_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.CATEGORY_DESCRIPTION_1_2;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.CATEGORY_DESCRIPTION_2_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.CATEGORY_ID_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.CATEGORY_ID_2;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.CATEGORY_NAME_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.CATEGORY_NAME_2;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.LAST_UPDATED_SOURCE;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.MESSAGE_ID;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.RANGE_CODE_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.RANGE_CODE_1_2;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.RANGE_CODE_2_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.RANGE_ID_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.RANGE_ID_1_2;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.RANGE_ID_2_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_DESCRIPTION_1_1_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_DESCRIPTION_1_1_1_2;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_DESCRIPTION_1_1_2_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_DESCRIPTION_1_1_3_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_DESCRIPTION_1_1_4_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_DESCRIPTION_1_2_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_DESCRIPTION_2_1_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_DESCRIPTION_ID_1_1_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_DESCRIPTION_ID_1_1_1_2;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_DESCRIPTION_ID_1_1_2_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_DESCRIPTION_ID_1_1_3_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_DESCRIPTION_ID_1_1_4_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_DESCRIPTION_ID_1_2_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_DESCRIPTION_ID_2_1_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_INDEX_1_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_INDEX_1_1_2;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_INDEX_1_1_3;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_INDEX_1_1_4;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_INDEX_1_2_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_INDEX_2_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_POSITION_1_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_POSITION_1_1_2;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_POSITION_1_1_3;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_POSITION_1_1_4;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_POSITION_1_2_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_POSITION_2_1_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.PrimarySizeFactory.primarySizeCategory;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SecondarySizeFactory.secondarySizeCategory;

public class SizeFactory {

    public static final String LANG_EN = "EN";

    public static final String LANG_FR = "FR";

    public static SizeCategory sizeCategory(Instant lastUpdatedSource, String messageId, String categoryId, String categoryName, List<SizeCategoryDescription> categoryDescriptions, List<SizeRange> ranges) {
        return new SizeCategory(categoryId, categoryName, categoryDescriptions, ranges, lastUpdatedSource, messageId);
    }
    
    public static SizeCategoryDescription categoryDescription(String language, String description) {
        return new SizeCategoryDescription(language, description);
    }
    
    public static SizeRange range(String rangeId, String rangeCode, Size... sizes) {
        return new SizeRange(rangeId, rangeCode, newArrayList(sizes));
    }
    
    public static Size size(String index, String position, SizeDescription... descriptions) {
        return     new Size(index, position, newArrayList(descriptions));
    }
    
    public static SizeDescription sizeDescription(String language, String description, String id) {
        return new SizeDescription(language, description, id);
    }

    public static <T extends SizeCategory> List<T> getDefaultSizes(ReferenceDataType type) {

        return newArrayList(
                category(
                        type,
                        LAST_UPDATED_SOURCE,
                        MESSAGE_ID,
                        CATEGORY_ID_1,
                        CATEGORY_NAME_1,
                        newArrayList(
                                categoryDescription(
                                        LANG_EN,
                                        CATEGORY_DESCRIPTION_1_1
                                ),
                                categoryDescription(
                                        LANG_FR,
                                        CATEGORY_DESCRIPTION_1_2
                                )
                        ),
                        newArrayList(
                                range_1_1(
                                        size_1_1_1(
                                                sizeDescription_1_1_1_1(),
                                                sizeDescription_1_1_1_2()
                                        ),
                                        size_1_1_2(
                                                sizeDescription_1_1_2_1()
                                        )
                                ),
                                range_1_2(
                                        size_1_2_1(
                                                sizeDescription_1_2_1_1()
                                        )
                                )
                        )
                ),
                category(
                        type,
                        LAST_UPDATED_SOURCE,
                        MESSAGE_ID,
                        CATEGORY_ID_2,
                        CATEGORY_NAME_2,
                        newArrayList(
                                categoryDescription(
                                        LANG_EN,
                                        CATEGORY_DESCRIPTION_2_1
                                )
                        ),
                        newArrayList(
                                range_2_1(
                                        size_2_1_1(
                                                sizeDescription_2_1_1_1()
                                        )
                                )
                        )
                )
        );
    }

    public static SizeRange range_1_1(Size... sizes) {
        return range(
                RANGE_ID_1_1,
                RANGE_CODE_1_1,
                sizes
        );
    }

    public static SizeRange range_1_2(Size... sizes) {
        return range(
                RANGE_ID_1_2,
                RANGE_CODE_1_2,
                sizes
        );
    }

    public static SizeRange range_2_1(Size... sizes) {
        return range(
                RANGE_ID_2_1,
                RANGE_CODE_2_1,
                sizes
        );
    }

    public static Size size_1_1_1(SizeDescription... descriptions) {
        return size(
                SIZE_INDEX_1_1_1,
                SIZE_POSITION_1_1_1,
                descriptions
        );
    }

    public static Size size_1_1_2(SizeDescription... descriptions) {
        return size(
                SIZE_INDEX_1_1_2,
                SIZE_POSITION_1_1_2,
                descriptions
        );
    }

    public static Size size_1_1_3(SizeDescription... descriptions) {
        return size(
                SIZE_INDEX_1_1_3,
                SIZE_POSITION_1_1_3,
                descriptions
        );
    }

    public static Size size_1_1_4(SizeDescription... descriptions) {
        return size(
                SIZE_INDEX_1_1_4,
                SIZE_POSITION_1_1_4,
                descriptions
        );
    }

    public static Size size_1_2_1(SizeDescription... descriptions) {
        return size(
                SIZE_INDEX_1_2_1,
                SIZE_POSITION_1_2_1,
                descriptions
        );
    }

    public static Size size_2_1_1(SizeDescription... descriptions) {
        return size(
                SIZE_INDEX_2_1_1,
                SIZE_POSITION_2_1_1,
                descriptions
        );
    }

    public static SizeDescription sizeDescription_1_1_1_1() {
        return sizeDescription(
                LANG_EN,
                SIZE_DESCRIPTION_1_1_1_1,
                SIZE_DESCRIPTION_ID_1_1_1_1
        );
    }

    public static SizeDescription sizeDescription_1_1_1_2() {
        return sizeDescription(
                LANG_FR,
                SIZE_DESCRIPTION_1_1_1_2,
                SIZE_DESCRIPTION_ID_1_1_1_2
        );
    }

    public static SizeDescription sizeDescription_1_1_2_1() {
        return sizeDescription(
                LANG_EN,
                SIZE_DESCRIPTION_1_1_2_1,
                SIZE_DESCRIPTION_ID_1_1_2_1
        );
    }

    public static SizeDescription sizeDescription_1_1_3_1() {
        return sizeDescription(
                LANG_EN,
                SIZE_DESCRIPTION_1_1_3_1,
                SIZE_DESCRIPTION_ID_1_1_3_1
        );
    }

    public static SizeDescription sizeDescription_1_1_4_1() {
        return sizeDescription(
                LANG_EN,
                SIZE_DESCRIPTION_1_1_4_1,
                SIZE_DESCRIPTION_ID_1_1_4_1
        );
    }

    public static SizeDescription sizeDescription_1_2_1_1() {
        return sizeDescription(
                LANG_EN,
                SIZE_DESCRIPTION_1_2_1_1,
                SIZE_DESCRIPTION_ID_1_2_1_1
        );
    }

    public static SizeDescription sizeDescription_2_1_1_1() {
        return sizeDescription(
                LANG_EN,
                SIZE_DESCRIPTION_2_1_1_1,
                SIZE_DESCRIPTION_ID_2_1_1_1
        );
    }

    private static <T extends SizeCategory> T category(ReferenceDataType type, Instant lastUpdatedSource, String messageId, String categoryId, String categoryName, List<SizeCategoryDescription> categoryDescriptions, List<SizeRange> ranges) {

        switch (type) {
            case PRIMARY_SIZE: {
                return (T) primarySizeCategory(lastUpdatedSource, messageId, categoryId, categoryName, categoryDescriptions, ranges);
            }

            case SECONDARY_SIZE: {
                return (T) secondarySizeCategory(lastUpdatedSource, messageId, categoryId, categoryName, categoryDescriptions, ranges);
            }

            default: {
                throw new IllegalArgumentException("Unexpected reference data type in this factory: " + type);
            }
        }
    }

}
