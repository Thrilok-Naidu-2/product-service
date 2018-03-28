package com.marksandspencer.extractor.referencedata;

import com.marksandspencer.extractor.cache.ColourCache;
import com.marksandspencer.extractor.domain.persistence.referencedata.Colour;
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
    private ColourCache colourCache;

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
        shouldNotHaveColourBeforeRefresh();
        shouldHaveColourAfterRefresh();
    }


    public void shouldNotHaveColourBeforeRefresh() {

        Colour colour = colourCache.getColour(COLOUR_CODE);
        assertNull(colour);
    }


    public void shouldHaveColourAfterRefresh() {

        colourCache.refresh();

        Colour colourFromCache = colourCache.getColour(COLOUR_CODE);
        assertNotNull(colourFromCache);
        assertNotNull(colourFromCache.getDescriptions());

        ColourGroup colourGroup = colourRepository.findOne(COLOUR_GROUP_ID);
        Colour colour = colourGroup.getColours().get(0);

        assertEquals(colourFromCache, colour);

    }

    public void shouldNotHaveColourForInvalidColourCode() {

        colourCache.refresh();

        Colour colour = colourCache.getColour(COLOUR_CODE_INVALID);
        assertNull(colour);

    }

}
