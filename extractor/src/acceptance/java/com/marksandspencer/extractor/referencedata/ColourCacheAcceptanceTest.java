package com.marksandspencer.extractor.referencedata;

import com.marksandspencer.extractor.cache.ColourGroupCache;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.factory.ReferenceDataFactory;
import com.marksandspencer.extractor.repository.ColourRepository;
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
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT, properties = {"spring.artemis.mode=embedded"} )
@ActiveProfiles("acceptanceTest")
@EnableAutoConfiguration
@DirtiesContext
public class ColourCacheAcceptanceTest {

    private static final int COLOUR_GROUP_SIZE = 100;

    private static final String COLOUR_CODE = "COLOUR_4";

    private static final String COLOUR_CODE_INVALID = "INVALID";

    private static final String  COLOUR_GROUP_ID = "GROUP_ID_4";

    @Autowired
    private ColourGroupCache colourGroupCache;

    @Autowired
    private ColourRepository colourRepository;

    private List<ColourGroup> colourGroups = new ArrayList<>();

    @Before
    public void setup() {
        buildTestFixture();
    }

    @After
    public void tearDown() {
        colourRepository.delete(colourRepository.findAll());
    }

    @AfterClass
    public static void tearDownAfterClass() {
        Hystrix.reset();
    }

    private void buildTestFixture() {
        final int initialData = (int) colourRepository.count();
        assertThat(initialData, is(0));

        colourGroups = ReferenceDataFactory.getDefaultColourGroups(COLOUR_GROUP_SIZE);

        colourRepository.save(colourGroups);

        final int newCount = (int) colourRepository.count();
        assertThat(newCount, is(initialData + COLOUR_GROUP_SIZE));
    }

    @Test
    public void runTestsInSpecificOrder() {
        shouldNotHaveColourDescriptionsBeforeRefresh();
        shouldHaveColourDescriptionsAfterRefresh();
    }


    public void shouldNotHaveColourDescriptionsBeforeRefresh() {

        List<ColourDescription> colourDescription = colourGroupCache.getColourDescriptions(COLOUR_CODE);
        assertNull(colourDescription);
    }


    public void shouldHaveColourDescriptionsAfterRefresh() {

        colourGroupCache.refresh();

        List<ColourDescription> colourDescriptionsCache = colourGroupCache.getColourDescriptions(COLOUR_CODE);
        assertNotNull(colourDescriptionsCache);

        ColourGroup colourGroup = colourRepository.findOne(COLOUR_GROUP_ID);
        List<ColourDescription> colourDescriptions = colourGroup.getColours().get(0).getDescriptions();
        assertEquals(2, colourDescriptions.size());
        assertEquals(colourDescriptions, colourDescriptionsCache);

    }

    public void shouldNotHaveColourDescriptionsForInvalidColourCode() {

        colourGroupCache.refresh();

        List<ColourDescription> colourDescription = colourGroupCache.getColourDescriptions(COLOUR_CODE_INVALID);
        assertNull(colourDescription);

    }

}
