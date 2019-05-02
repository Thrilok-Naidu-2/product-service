package com.marksandspencer.extractor.cache;

import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategory;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeLookupKey;
import com.marksandspencer.extractor.handler.referencedata.lookup.extractor.SizesLookupDataExtractor;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.marksandspencer.extractor.domain.SizeFactoryConstants.RANGE_CODE_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.RANGE_CODE_1_2;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.RANGE_CODE_2_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_INDEX_PADDED_1_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_INDEX_PADDED_1_1_2;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_INDEX_PADDED_1_2_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_INDEX_PADDED_2_1_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.sizeDescription_1_1_1_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.sizeDescription_1_1_2_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.sizeDescription_1_2_1_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.sizeDescription_2_1_1_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.size_1_1_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.size_1_1_2;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.size_1_2_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.size_2_1_1;
import static java.util.Collections.emptyList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public abstract class AbstractSizeCacheTest<T extends SizeCategory> {

    private static final String RANGE_CODE_NO_MATCH = "RANGE_CODE_1_10";

    private static final String SIZE_INDEX_NO_MATCH = "000099";

    @Mock
    private SizesLookupDataExtractor lookupDataExtractor;

    @Mock
    private List<T> sizeCategories;

    private MongoRepository<T, String> repository;

    private SizeCache<T> sizeCache;

    protected abstract MongoRepository<T, String> getRepository();

    protected abstract SizeCache<T> createCache(SizesLookupDataExtractor lookupDataExtractor);

    @BeforeEach
    public void setup() {
        repository = getRepository();
        sizeCache = createCache(lookupDataExtractor);
    }

    @Test
    public void shouldRefreshCacheForLookupIfCacheIsEmpty() {

        //Nothing is in cache
        Map<SizeLookupKey, Size> cachedData = sizeCache.getCachedData();
        assertNull(cachedData);

        //Should refresh for first lookup
        Map<SizeLookupKey, Size> lookupData = getDefaultSizesLookupData();

        when(repository.findAll()).thenReturn(sizeCategories);
        when(lookupDataExtractor.extractLookupData(sizeCategories)).thenReturn(lookupData);

        sizeCache.getSize(key(RANGE_CODE_1_1, SIZE_INDEX_PADDED_1_1_1));

        verify(repository, times(1)).findAll();
        verify(lookupDataExtractor, times(1)).extractLookupData(sizeCategories);

        cachedData = sizeCache.getCachedData();
        assertEquals(lookupData, cachedData);

        //Should not refresh for second lookup
        sizeCache.getSize(key(RANGE_CODE_1_1, SIZE_INDEX_PADDED_1_1_2));

        verify(repository, times(1)).findAll();
        verify(lookupDataExtractor, times(1)).extractLookupData(sizeCategories);

        cachedData = sizeCache.getCachedData();
        assertEquals(lookupData, cachedData);
    }

    @Test
    public void shouldNotRefreshCacheIfNoReferenceData() {

        //Nothing is in cache
        Map<SizeLookupKey, Size> cachedData = sizeCache.getCachedData();
        assertNull(cachedData);

        //Should try to refresh for first lookup
        when(repository.findAll()).thenReturn(emptyList());

        sizeCache.getSize(key(RANGE_CODE_1_1, SIZE_INDEX_PADDED_1_1_1));

        verify(repository, times(1)).findAll();
        verify(lookupDataExtractor, never()).extractLookupData(anyList());

        //But nothing is in cache
        cachedData = sizeCache.getCachedData();
        assertNull(cachedData);
    }

    @Test
    public void shouldHaveSizeFromCacheWithValidDataAvailable() {
        Map<SizeLookupKey, Size> lookupData = getDefaultSizesLookupData();

        when(repository.findAll()).thenReturn(sizeCategories);
        when(lookupDataExtractor.extractLookupData(sizeCategories)).thenReturn(lookupData);

        Size sizeFromCache = sizeCache.getSize(key(RANGE_CODE_1_1, SIZE_INDEX_PADDED_1_1_1));

        Size expectedSize = size_1_1_1(sizeDescription_1_1_1_1());
        assertEquals(expectedSize, sizeFromCache);
    }

    @Test
    public void shouldNotHaveSizeFromCacheIfCacheIsEmpty() {

        when(repository.findAll()).thenReturn(emptyList());

        Size sizeFromCache = sizeCache.getSize(key(RANGE_CODE_1_1, SIZE_INDEX_PADDED_1_1_1));

        Map<SizeLookupKey, Size> cachedData = sizeCache.getCachedData();
        assertNull(cachedData);

        assertNull(sizeFromCache);
    }

    @Test
    public void shouldNotHaveSizeForUnMatchingRangeCodeAndMatchingSizeDescriptionId() {
        getAndAssertNonMatchingSize(key(RANGE_CODE_NO_MATCH, SIZE_INDEX_PADDED_1_1_1));
    }

    @Test
    public void shouldNotHaveSizeMatchingRangeCodeAndUnMatchingSizeDescriptionId() {
        getAndAssertNonMatchingSize(key(RANGE_CODE_1_1, SIZE_INDEX_NO_MATCH));
    }

    private void getAndAssertNonMatchingSize(SizeLookupKey key) {
        Map<SizeLookupKey, Size> lookupData = getDefaultSizesLookupData();

        when(repository.findAll()).thenReturn(sizeCategories);
        when(lookupDataExtractor.extractLookupData(sizeCategories)).thenReturn(lookupData);

        Size sizeFromCache = sizeCache.getSize(key);

        assertNull(sizeFromCache);
    }

    @Test
    public void shouldNotPropagateExceptionsForRefresh() {

        when(repository.findAll()).thenThrow(new IllegalArgumentException("Test"));

        sizeCache.refresh();
    }

    @Test
    public void shouldNotPropagateExceptionsForRefreshWhenGettingSize() {

        when(repository.findAll()).thenThrow(new IllegalArgumentException("Test"));

        Size sizeFromCache = sizeCache.getSize(key(RANGE_CODE_1_1, SIZE_INDEX_PADDED_1_1_1));

        assertNull(sizeFromCache);
    }

    private Map<SizeLookupKey, Size> getDefaultSizesLookupData() {
        Map<SizeLookupKey, Size> defaultSizesLookupData = new HashMap<>();
        defaultSizesLookupData.put(key(RANGE_CODE_1_1, SIZE_INDEX_PADDED_1_1_1), size_1_1_1(sizeDescription_1_1_1_1()));
        defaultSizesLookupData.put(key(RANGE_CODE_1_1, SIZE_INDEX_PADDED_1_1_2), size_1_1_2(sizeDescription_1_1_2_1()));
        defaultSizesLookupData.put(key(RANGE_CODE_1_2, SIZE_INDEX_PADDED_1_2_1), size_1_2_1(sizeDescription_1_2_1_1()));
        defaultSizesLookupData.put(key(RANGE_CODE_2_1, SIZE_INDEX_PADDED_2_1_1), size_2_1_1(sizeDescription_2_1_1_1()));
        return defaultSizesLookupData;
    }

    private SizeLookupKey key(String rangeCode, String sizeIndex) {
        return new SizeLookupKey(rangeCode, sizeIndex);
    }

}
