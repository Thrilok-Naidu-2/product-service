package com.marksandspencer.extractor.handler.referencedata.lookup.extractor;

import com.marksandspencer.extractor.domain.persistence.referencedata.ReferenceDataType;
import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategory;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeLookupKey;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeRange;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.marksandspencer.extractor.domain.SizeFactoryConstants.CATEGORY_NAME_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.CATEGORY_NAME_2;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.RANGE_CODE_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.RANGE_CODE_1_2;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.RANGE_CODE_2_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_INDEX_1_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_INDEX_1_1_2;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_INDEX_1_1_3;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_INDEX_PADDED_1_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_INDEX_PADDED_1_1_2;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_INDEX_PADDED_1_1_4;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_INDEX_PADDED_1_2_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_INDEX_PADDED_2_1_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.getDefaultSizes;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.sizeDescription_1_1_1_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.sizeDescription_1_1_2_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.sizeDescription_1_1_3_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.sizeDescription_1_1_4_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.sizeDescription_1_2_1_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.sizeDescription_2_1_1_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.size_1_1_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.size_1_1_2;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.size_1_1_3;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.size_1_1_4;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.size_1_2_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.size_2_1_1;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class SizesLookupDataExtractorTest {

    private SizesLookupDataExtractor lookupDataExtractor = new SizesLookupDataExtractor();

    @Test
    public void extractPrimarySizes() {
        extractSizes(ReferenceDataType.PRIMARY_SIZE);
    }

    @Test
    public void extractSecondarySizes() {
        extractSizes(ReferenceDataType.SECONDARY_SIZE);
    }

    private void extractSizes(ReferenceDataType type) {
        List<SizeCategory> defaultSizes = getDefaultSizes(type);

        final Map<SizeLookupKey, Size> extractedSizes = lookupDataExtractor.extractLookupData(defaultSizes);

        Map<SizeLookupKey, Size> expectedExtractedSizes = new HashMap<>();
        expectedExtractedSizes.put(key(RANGE_CODE_1_1, SIZE_INDEX_PADDED_1_1_1), size_1_1_1(sizeDescription_1_1_1_1()));
        expectedExtractedSizes.put(key(RANGE_CODE_1_1, SIZE_INDEX_PADDED_1_1_2), size_1_1_2(sizeDescription_1_1_2_1()));
        expectedExtractedSizes.put(key(RANGE_CODE_1_2, SIZE_INDEX_PADDED_1_2_1), size_1_2_1(sizeDescription_1_2_1_1()));
        expectedExtractedSizes.put(key(RANGE_CODE_2_1, SIZE_INDEX_PADDED_2_1_1), size_2_1_1(sizeDescription_2_1_1_1()));
        //Please note that the non-English size description is excluded: sizeDescription_1_1_1_2

        assertEquals(expectedExtractedSizes, extractedSizes);
    }

    @Test
    public void extractPrimarySizesWhenCategoryHasNoRange() {
        extractSizesWhenCategoryHasNoRange(ReferenceDataType.PRIMARY_SIZE);
    }

    @Test
    public void extractSecondarySizesWhenCategoryHasNoRange() {
        extractSizesWhenCategoryHasNoRange(ReferenceDataType.SECONDARY_SIZE);
    }

    private void extractSizesWhenCategoryHasNoRange(ReferenceDataType type) {

        List<SizeCategory> defaultSizes = getDefaultSizes(type);
        getCategory(defaultSizes, CATEGORY_NAME_2).setRanges(null);

        final Map<SizeLookupKey, Size> extractedSizes = lookupDataExtractor.extractLookupData(defaultSizes);

        Map<SizeLookupKey, Size> expectedExtractedSizes = new HashMap<>();
        expectedExtractedSizes.put(key(RANGE_CODE_1_1, SIZE_INDEX_PADDED_1_1_1), size_1_1_1(sizeDescription_1_1_1_1()));
        expectedExtractedSizes.put(key(RANGE_CODE_1_1, SIZE_INDEX_PADDED_1_1_2), size_1_1_2(sizeDescription_1_1_2_1()));
        expectedExtractedSizes.put(key(RANGE_CODE_1_2, SIZE_INDEX_PADDED_1_2_1), size_1_2_1(sizeDescription_1_2_1_1()));

        assertEquals(expectedExtractedSizes, extractedSizes);
    }

    @Test
    public void extractPrimarySizesWhenRangeHasNoSize() {
        extractSizesWhenRangeHasNoSize(ReferenceDataType.PRIMARY_SIZE);
    }

    @Test
    public void extractSecondarySizesWhenRangeHasNoSize() {
        extractSizesWhenRangeHasNoSize(ReferenceDataType.SECONDARY_SIZE);
    }

    private void extractSizesWhenRangeHasNoSize(ReferenceDataType type) {

        List<SizeCategory> defaultSizes = getDefaultSizes(type);
        getRange(getCategory(defaultSizes, CATEGORY_NAME_1), RANGE_CODE_1_2).setSizes(null);

        final Map<SizeLookupKey, Size> extractedSizes = lookupDataExtractor.extractLookupData(defaultSizes);

        Map<SizeLookupKey, Size> expectedExtractedSizes = new HashMap<>();
        expectedExtractedSizes.put(key(RANGE_CODE_1_1, SIZE_INDEX_PADDED_1_1_1), size_1_1_1(sizeDescription_1_1_1_1()));
        expectedExtractedSizes.put(key(RANGE_CODE_1_1, SIZE_INDEX_PADDED_1_1_2), size_1_1_2(sizeDescription_1_1_2_1()));
        expectedExtractedSizes.put(key(RANGE_CODE_2_1, SIZE_INDEX_PADDED_2_1_1), size_2_1_1(sizeDescription_2_1_1_1()));

        assertEquals(expectedExtractedSizes, extractedSizes);
    }

    @Test
    public void shouldRemovePrimarySizeEntriesHaveSameKeyForSameCategory() {
        shouldRemoveSizeEntriesHaveSameKeyForSameCategory(ReferenceDataType.PRIMARY_SIZE);
    }

    @Test
    public void shouldRemoveSecondarySizeEntriesHaveSameKeyForSameCategory() {
        shouldRemoveSizeEntriesHaveSameKeyForSameCategory(ReferenceDataType.SECONDARY_SIZE);
    }

    private void shouldRemoveSizeEntriesHaveSameKeyForSameCategory(ReferenceDataType type) {
        //Having odd number of sizes with the same indexes is a better test for the algorithm than even numbers
        //Therefore additional sizes are added in this test

        List<SizeCategory> defaultSizes = getDefaultSizes(type);
        SizeRange range = getRange(getCategory(defaultSizes, CATEGORY_NAME_1), RANGE_CODE_1_1);
        range.getSizes().add(size_1_1_3(sizeDescription_1_1_3_1()));
        range.getSizes().add(size_1_1_4(sizeDescription_1_1_4_1()));

        getSize(range, SIZE_INDEX_1_1_2).setIndex(SIZE_INDEX_1_1_1);
        getSize(range, SIZE_INDEX_1_1_3).setIndex(SIZE_INDEX_1_1_1);

        final Map<SizeLookupKey, Size> extractedSizes = lookupDataExtractor.extractLookupData(defaultSizes);

        Map<SizeLookupKey, Size> expectedExtractedSizes = new HashMap<>();
        expectedExtractedSizes.put(key(RANGE_CODE_1_1, SIZE_INDEX_PADDED_1_1_4), size_1_1_4(sizeDescription_1_1_4_1()));
        expectedExtractedSizes.put(key(RANGE_CODE_1_2, SIZE_INDEX_PADDED_1_2_1), size_1_2_1(sizeDescription_1_2_1_1()));
        expectedExtractedSizes.put(key(RANGE_CODE_2_1, SIZE_INDEX_PADDED_2_1_1), size_2_1_1(sizeDescription_2_1_1_1()));

        assertEquals(expectedExtractedSizes, extractedSizes);
    }

    @Test
    public void shouldRemovePrimarySizeEntriesHaveSameKeyForDifferentCategories() {
        shouldRemoveSizeEntriesHaveSameKeyForDifferentCategories(ReferenceDataType.PRIMARY_SIZE);
    }

    @Test
    public void shouldRemoveSecondarySizeEntriesHaveSameKeyForDifferentCategories() {
        shouldRemoveSizeEntriesHaveSameKeyForDifferentCategories(ReferenceDataType.SECONDARY_SIZE);
    }

    private void shouldRemoveSizeEntriesHaveSameKeyForDifferentCategories(ReferenceDataType type) {

        List<SizeCategory> defaultSizes = getDefaultSizes(type);
        SizeRange rangeToDuplicate = getRange(getCategory(defaultSizes, CATEGORY_NAME_1), RANGE_CODE_1_2);
        getCategory(defaultSizes, CATEGORY_NAME_2).getRanges().add(rangeToDuplicate);

        final Map<SizeLookupKey, Size> extractedSizes = lookupDataExtractor.extractLookupData(defaultSizes);

        Map<SizeLookupKey, Size> expectedExtractedSizes = new HashMap<>();
        expectedExtractedSizes.put(key(RANGE_CODE_1_1, SIZE_INDEX_PADDED_1_1_1), size_1_1_1(sizeDescription_1_1_1_1()));
        expectedExtractedSizes.put(key(RANGE_CODE_1_1, SIZE_INDEX_PADDED_1_1_2), size_1_1_2(sizeDescription_1_1_2_1()));
        expectedExtractedSizes.put(key(RANGE_CODE_2_1, SIZE_INDEX_PADDED_2_1_1), size_2_1_1(sizeDescription_2_1_1_1()));

        assertEquals(expectedExtractedSizes, extractedSizes);
    }

    private SizeLookupKey key(String rangeCode, String sizeIndex) {
        return new SizeLookupKey(rangeCode, sizeIndex);
    }

    private SizeCategory getCategory(List<SizeCategory> sizes, String categoryName) {
        return sizes.stream().filter(sc -> sc.getCategoryName().equals(categoryName)).findFirst().get();
    }

    private SizeRange getRange(SizeCategory category, String rangeCode) {
        return category.getRanges().stream().filter(range -> range.getRangeCode().equals(rangeCode)).findFirst().get();
    }

    private Size getSize(SizeRange range, String index) {
        return range.getSizes().stream().filter(size -> size.getIndex().equals(index)).findFirst().get();
    }
}