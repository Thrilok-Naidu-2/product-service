package com.marksandspencer.extractor.referencedata;

import com.marksandspencer.extractor.cache.PrimarySizeCache;
import com.marksandspencer.extractor.domain.persistence.referencedata.PrimarySizeCategory;
import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeRangeKey;
import com.marksandspencer.extractor.factory.ReferenceDataFactory;
import com.marksandspencer.extractor.repository.PrimarySizeRepository;
import com.netflix.hystrix.Hystrix;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThat;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT, properties = {"spring.artemis.mode=embedded"} )
@ActiveProfiles("acceptanceTest")
@EnableAutoConfiguration
@DirtiesContext
public class PrimarySizeCacheAcceptanceTest {

    private static final int CATEGORY_SIZE = 100;

    private static final String RANGE_CODE1 = "RANGE_CODE_10";

    private static final String RANGE_CODE_INVALID = "INVALID";

    private static final String SIZE_DESC_ID1 = "10";

    private static final String SIZE_DESC_ID_INVALID = "XX";


    @Autowired
    private PrimarySizeCache primarySizeCache;

    @Autowired
    private PrimarySizeRepository primarySizeRepository;

    private List<PrimarySizeCategory> primarySizeCategories = new ArrayList<>();

    @Before
    public void setup() {
        buildTestFixture();
    }

    @After
    public void tearDown() {
        primarySizeRepository.delete(primarySizeRepository.findAll());
    }

    @AfterClass
    public static void tearDownAfterClass() {
        Hystrix.reset();
    }

    private void buildTestFixture() {
        final int initialData = (int) primarySizeRepository.count();
        assertThat(initialData, is(0));

        primarySizeCategories = ReferenceDataFactory.getDefaultPrimarySizeCategories(CATEGORY_SIZE);

        primarySizeRepository.save(primarySizeCategories);

        final int newCount = (int) primarySizeRepository.count();
        assertThat(newCount, is(initialData + CATEGORY_SIZE));
    }

    @Test
    public void runTestsInSpecificOrder() {
        shouldNotHavePrimarySizeDescriptionsBeforeRefresh();
        shouldHavePrimarySizeDescriptionsAfterRefresh();
    }


    public void shouldNotHavePrimarySizeDescriptionsBeforeRefresh() {

        Size size = primarySizeCache.getSize(new SizeRangeKey(RANGE_CODE1, SIZE_DESC_ID1));
        assertNull(size);
    }


    public void shouldHavePrimarySizeDescriptionsAfterRefresh() {

        primarySizeCache.refresh();

        Size sizeFromCache = primarySizeCache.getSize(new SizeRangeKey(RANGE_CODE1, SIZE_DESC_ID1));
        assertNotNull(sizeFromCache);

        PrimarySizeCategory primarySizeCategory = primarySizeRepository.findOne("CATEGORY_NAME_10");
        Size size =  primarySizeCategory.getRanges().get(0).getSizes().get(0);

        assertEquals(size, sizeFromCache);

    }

    public void shouldNotContainPrimarySizeForInvalidRangeCodeAndSizeDescId() {

        primarySizeCache.refresh();

        Size size = primarySizeCache.getSize(new SizeRangeKey(RANGE_CODE_INVALID, SIZE_DESC_ID_INVALID));
        assertNull(size);

    }

}
