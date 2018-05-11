package com.marksandspencer.extractor.cache;

import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeLookupKey;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategory;
import org.junit.Before;
import org.junit.Test;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.ArrayList;
import java.util.List;

import static com.marksandspencer.extractor.handler.referencedata.ReferenceDataConstants.LANGUAGE_EN;
import static java.util.stream.Collectors.toList;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.when;

public abstract class AbstractSizeCacheTest<T extends SizeCategory> {

    private static final String RANGE_CODE_1_1 = "RANGE_CODE_1_1";

    private static final String RANGE_CODE_1_2 = "RANGE_CODE_1_2";

    private static final String RANGE_CODE_2_1 = "RANGE_CODE_2_1";

    private static final String RANGE_CODE_2_2 = "RANGE_CODE_2_2";

    private static final String RANGE_CODE_NO_MATCH = "RANGE_CODE_1_10";

    private static final String SIZE_DESC_ID_NO_MATCH = "0000XX";

    private static final String SIZE_DESCRIPTION_ID_1_2_1_1 = "04";

    private static final String SIZE_DESCRIPTION_ID_1_1_1_1 = "00";

    private static final String SIZE_DESCRIPTION_ID_2_2_2_1 = "111111";

    private static final String SIZE_DESCRIPTION_ID_2_1_2_1 = "10";

    private MongoRepository<T, String> repository;

    private SizeCache<T> sizeCache;

    private List<T> sizeCategories;

    protected abstract MongoRepository<T, String> getRepository();

    protected abstract SizeCache<T> createCache();

    protected abstract List<T> getCategories();

    @Before
    public void setup() {
        repository = getRepository();
        sizeCache = createCache();
        sizeCategories = getCategories();
    }

    @Test
    public void shouldNotHaveSizeFromCacheWithEmptyDBData() {
        sizeCategories = new ArrayList<>();
        when(repository.findAll()).thenReturn(sizeCategories);
        assertNull(sizeCache.getSize(new SizeLookupKey(RANGE_CODE_1_2, SIZE_DESCRIPTION_ID_1_2_1_1)));
    }

    @Test
    public void shouldHaveSizeFromCacheWithValidDataAvailable() {
        when(repository.findAll()).thenReturn(sizeCategories);
        Size sizeFromCache = sizeCache.getSize(new SizeLookupKey(RANGE_CODE_1_2, SIZE_DESCRIPTION_ID_1_2_1_1));
        Size expectedSize = withEnglishDescriptionOnly(sizeCategories.get(0).getRanges().get(1).getSizes().get(0));
        assertSize(expectedSize, sizeFromCache);
    }

    @Test
    public void shouldNotHaveSizeForUnMatchingRangeCodeAndMatchingSizeDescriptionId() {
        when(repository.findAll()).thenReturn(sizeCategories);
        Size size = sizeCache.getSize(new SizeLookupKey(RANGE_CODE_NO_MATCH, SIZE_DESCRIPTION_ID_1_2_1_1));
        assertNull(size);
    }

    @Test
    public void shouldNotHaveSizeMatchingRangeCodeAndUnMatchingSizeDescriptionId() {
        when(repository.findAll()).thenReturn(sizeCategories);
        assertNull(sizeCache.getSize(new SizeLookupKey(RANGE_CODE_1_2, SIZE_DESC_ID_NO_MATCH)));
    }

    @Test
    public void testSizeForSizeDescriptionIdHavingOnlyZerosForGivenRangeCode() {
        when(repository.findAll()).thenReturn(sizeCategories);
        Size sizeFromCache = sizeCache.getSize(new SizeLookupKey(RANGE_CODE_1_1, SIZE_DESCRIPTION_ID_1_1_1_1));
        Size expectedSize = withEnglishDescriptionOnly(sizeCategories.get(0).getRanges().get(0).getSizes().get(0));
        assertSize(expectedSize, sizeFromCache);
    }

    @Test
    public void testSizeForSizeDescriptionIdHavingNoLeadingZerosForGivenRangeCode() {
        when(repository.findAll()).thenReturn(sizeCategories);
        Size sizeFromCache = sizeCache.getSize(new SizeLookupKey(RANGE_CODE_2_2, SIZE_DESCRIPTION_ID_2_2_2_1));
        Size expectedSize = withEnglishDescriptionOnly(sizeCategories.get(1).getRanges().get(1).getSizes().get(1));
        assertSize(expectedSize, sizeFromCache);
    }

    @Test
    public void shouldNotGetSizeForDuplicateRangeCode() {
        when(repository.findAll()).thenReturn(sizeCategories);
        Size sizeFromCache = sizeCache.getSize(new SizeLookupKey(RANGE_CODE_1_1, SIZE_DESCRIPTION_ID_1_1_1_1));
        assertNotNull(sizeFromCache);
        String rangeCode = sizeCategories.get(0).getRanges().get(1).getRangeCode();
        sizeCategories.get(0).getRanges().get(0).setRangeCode(rangeCode);
        when(repository.findAll()).thenReturn(sizeCategories);
        sizeFromCache = sizeCache.getSize(new SizeLookupKey(RANGE_CODE_1_1, SIZE_DESCRIPTION_ID_1_1_1_1));
        assertNotNull(sizeFromCache);
    }

    @Test
    public void shouldNotHaveSizeIfNoSizesAvailableForaSpecificRange() {
        when(repository.findAll()).thenReturn(sizeCategories);
        Size sizeFromCache = sizeCache.getSize(new SizeLookupKey(RANGE_CODE_2_1, SIZE_DESCRIPTION_ID_2_1_2_1));
        assertNotNull(sizeFromCache);
        sizeCategories.get(1).getRanges().get(0).setSizes(null);
        when(repository.findAll()).thenReturn(sizeCategories);
        sizeCache.refresh();
        sizeFromCache = sizeCache.getSize(new SizeLookupKey(RANGE_CODE_2_1, SIZE_DESCRIPTION_ID_2_1_2_1));
        assertNull(sizeFromCache);
    }

    @Test
    public void shouldNotContainSizeIfNoRangeCodeAvailable() {
        sizeCategories.get(0).setRanges(null);
        when(repository.findAll()).thenReturn(sizeCategories);
        Size size = sizeCache.getSize(new SizeLookupKey(RANGE_CODE_1_2, SIZE_DESCRIPTION_ID_1_2_1_1));
        assertNull(size);
    }

    private void assertSize(Size sizeFromCache, Size sizeFromDb) {
        assertNotNull(sizeFromCache);
        assertEquals(sizeFromCache, sizeFromDb);
    }

    private Size withEnglishDescriptionOnly(Size size) {
        return new Size(
                size.getIndex(),
                size.getPosition(),
                size.getDescriptions().stream().filter(desc -> LANGUAGE_EN.equals(desc.getLanguage())).collect(toList())
        );
    }

}
