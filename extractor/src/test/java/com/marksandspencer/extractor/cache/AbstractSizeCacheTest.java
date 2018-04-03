package com.marksandspencer.extractor.cache;

import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCacheKey;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategory;
import org.junit.Before;
import org.junit.Test;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.ArrayList;
import java.util.List;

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

    private static final String SIZE_DESCRIPTION_ID_2_2_2_2 = "ABCDEF";

    private static final String SIZE_DESCRIPTION_ID_2_1_2_1 = "10";

    private MongoRepository<T, String> repository;

    protected abstract MongoRepository<T, String> getRepository();

    private SizeCache<T> sizeCache;

    private List<T> sizeCategories;

    protected abstract List<T>   getCategories();

    protected abstract SizeCache getCache();

    @Before
    public void setup() {
        repository = getRepository();
        sizeCache = getCache();
        sizeCategories = getCategories();
    }

    @Test
    public void shouldNotHaveSizeFromCacheWithEmptyDBData() {
        sizeCategories = new ArrayList<>();
        when(repository.findAll()).thenReturn(sizeCategories);
        assertNull(sizeCache.getSize(new SizeCacheKey(RANGE_CODE_1_2, SIZE_DESCRIPTION_ID_1_2_1_1)));

    }

    @Test
    public void shouldHaveSizeFromCacheWithValidDataAvailable() {
        when(repository.findAll()).thenReturn(sizeCategories);
        Size sizeFromCache = sizeCache.getSize(new SizeCacheKey(RANGE_CODE_1_2, SIZE_DESCRIPTION_ID_1_2_1_1));
        Size sizeFromDb = sizeCategories.get(0).getRanges().get(1).getSizes().get(0);
        assertSize(sizeFromCache, sizeFromDb);

    }

    @Test
    public void shouldNotHaveSizeForUnMatchingRangeCodeAndMatchingSizeDescriptionId() {
        when(repository.findAll()).thenReturn(sizeCategories);
        Size size = sizeCache.getSize(new SizeCacheKey(RANGE_CODE_NO_MATCH, SIZE_DESCRIPTION_ID_1_2_1_1));
        assertNull(size);
    }

    @Test
    public void shouldNotHaveSizeMatchingRangeCodeAndUnMatchingSizeDescriptionId() {
        when(repository.findAll()).thenReturn(sizeCategories);
        assertNull(sizeCache.getSize(new SizeCacheKey(RANGE_CODE_1_2, SIZE_DESC_ID_NO_MATCH)));
    }

    @Test
    public void testSizeForSizeDescriptionIdHavingOnlyZerosForGivenRangeCode() {
        when(repository.findAll()).thenReturn(sizeCategories);
        Size sizeFromCache = sizeCache.getSize(new SizeCacheKey(RANGE_CODE_1_1, SIZE_DESCRIPTION_ID_1_1_1_1));
        Size sizeFromDb = sizeCategories.get(0).getRanges().get(0).getSizes().get(0);
        assertSize(sizeFromCache, sizeFromDb);
    }

    @Test
    public void testSizeForSizeDescriptionIdHavingOnlyCharactersForGivenRangeCode() {
        when(repository.findAll()).thenReturn(sizeCategories);
        Size sizeFromCache = sizeCache.getSize(new SizeCacheKey(RANGE_CODE_2_2, SIZE_DESCRIPTION_ID_2_2_2_2));
        Size sizeFromDb = sizeCategories.get(1).getRanges().get(1).getSizes().get(1);
        assertSize(sizeFromCache, sizeFromDb);

    }

    @Test
    public void testSizeForSizeDescriptionIdHavingNoLeadingZerosForGivenRangeCode() {
        when(repository.findAll()).thenReturn(sizeCategories);
        Size sizeFromCache = sizeCache.getSize(new SizeCacheKey(RANGE_CODE_2_2, SIZE_DESCRIPTION_ID_2_2_2_1));
        Size sizeFromDb = sizeCategories.get(1).getRanges().get(1).getSizes().get(1);
        assertSize(sizeFromCache, sizeFromDb);
    }

    @Test
    public void shouldNotGetSizeForDuplicateRangeCode() {
        when(repository.findAll()).thenReturn(sizeCategories);
        Size sizeFromCache = sizeCache.getSize(new SizeCacheKey(RANGE_CODE_1_1, SIZE_DESCRIPTION_ID_1_1_1_1));
        assertNotNull(sizeFromCache);
        String rangeCode = sizeCategories.get(0).getRanges().get(1).getRangeCode();
        sizeCategories.get(0).getRanges().get(0).setRangeCode(rangeCode);
        when(repository.findAll()).thenReturn(sizeCategories);
        sizeFromCache = sizeCache.getSize(new SizeCacheKey(RANGE_CODE_1_1, SIZE_DESCRIPTION_ID_1_1_1_1));
        assertNotNull(sizeFromCache);

    }

    @Test
    public void shouldNotHaveSizeIfNoSizeAvailableForaSpecificRange() {
        when(repository.findAll()).thenReturn(sizeCategories);
        Size sizeFromCache = sizeCache.getSize(new SizeCacheKey(RANGE_CODE_2_1, SIZE_DESCRIPTION_ID_2_1_2_1));
        assertNotNull(sizeFromCache);
        sizeCategories.get(1).getRanges().get(0).getSizes().remove(1);
        when(repository.findAll()).thenReturn(sizeCategories);
        sizeCache.refresh();
        sizeFromCache = sizeCache.getSize(new SizeCacheKey(RANGE_CODE_2_1, SIZE_DESCRIPTION_ID_2_1_2_1));
        assertNull(sizeFromCache);

    }

    @Test
    public void shouldNotContainSizeIfNoRangeCodeAvailable() {
        sizeCategories.get(0).setRanges(null);
        when(repository.findAll()).thenReturn(sizeCategories);
        Size size = sizeCache.getSize(new SizeCacheKey(RANGE_CODE_1_2, SIZE_DESCRIPTION_ID_1_2_1_1));
        assertNull(size);

    }

    private void assertSize(Size sizeFromCache, Size sizeFromDb) {
        assertNotNull(sizeFromCache);
        assertEquals(sizeFromCache, sizeFromDb);
    }

}
