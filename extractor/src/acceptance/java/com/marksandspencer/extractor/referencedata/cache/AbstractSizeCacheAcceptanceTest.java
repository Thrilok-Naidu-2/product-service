package com.marksandspencer.extractor.referencedata.cache;

import com.marksandspencer.extractor.cache.SizeCache;
import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCacheKey;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategory;
import com.netflix.hystrix.Hystrix;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT, properties = {"spring.artemis.mode=embedded"} )
@ActiveProfiles("acceptanceTest")
@EnableAutoConfiguration
@DirtiesContext
public abstract class AbstractSizeCacheAcceptanceTest<T extends SizeCategory> {

    private static final String CATEGORY_NAME_1 = "CATEGORY_NAME_1";

    private static final String RANGE_CODE_1_2 = "RANGE_CODE_1_2";

    private static final String SIZE_DESCRIPTION_ID_1_2_1_1 = "04";

    private static final String SIZE_DESC_ID_NO_MATCH = "0000XX";

    protected MongoRepository<T, String> repository;

    protected abstract MongoRepository<T, String> getRepository();

    protected SizeCache<T> sizeCache;

    private List<T> sizeCategories;

    protected abstract List<T>   getCategories();

    protected abstract SizeCache getCache();

    @Before
    public void setup() {
        repository = getRepository();
        sizeCache = getCache();
        sizeCategories = getCategories();
        repository.save(sizeCategories);
        sizeCache.refresh();

    }

    @After
    public void tearDown() {
        repository.delete(repository.findAll());
    }

    @AfterClass
    public static void tearDownAfterClass() {
        Hystrix.reset();
    }

    @Test
    public void shouldHaveSizeFromCacheWithValidDataAvailable() {
        Size sizeFromCache = sizeCache.getSize(new SizeCacheKey(RANGE_CODE_1_2, SIZE_DESCRIPTION_ID_1_2_1_1));
        assertNotNull(sizeFromCache);
        T sizeCategory = repository.findOne(CATEGORY_NAME_1);
        Size sizeFromDb =  sizeCategory.getRanges().get(1).getSizes().get(0);
        assertEquals(sizeFromDb, sizeFromCache);

    }

    @Test
    public void  shouldNotHaveSizeForMatchingRangeCodeAndUnMatchingSizeDescriptionId() {
        Size sizeFromCache = sizeCache.getSize(new SizeCacheKey(RANGE_CODE_1_2, SIZE_DESCRIPTION_ID_1_2_1_1));
        assertNotNull(sizeFromCache);
        sizeFromCache = sizeCache.getSize(new SizeCacheKey(RANGE_CODE_1_2, SIZE_DESC_ID_NO_MATCH));
        assertNull(sizeFromCache);

    }

    @Test
    public void shouldNotHaveSizeIfNoRangeCodeAvailable() {
        Size sizeFromCache = sizeCache.getSize(new SizeCacheKey(RANGE_CODE_1_2, SIZE_DESCRIPTION_ID_1_2_1_1));
        assertNotNull(sizeFromCache);
        sizeCategories.get(0).getRanges().remove(1);
        repository.save(sizeCategories);
        sizeCache.refresh();
        sizeFromCache = sizeCache.getSize(new SizeCacheKey(RANGE_CODE_1_2, SIZE_DESCRIPTION_ID_1_2_1_1));
        assertNull(sizeFromCache);

    }
}
