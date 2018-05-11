package com.marksandspencer.extractor.referencedata.cache;

import com.marksandspencer.extractor.cache.ColourCache;
import com.marksandspencer.extractor.domain.persistence.referencedata.Colour;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.factory.ReferenceDataFactory;
import com.marksandspencer.extractor.repository.referencedata.ColourRepository;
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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT, properties = {"spring.artemis.mode=embedded"} )
@ActiveProfiles("acceptanceTest")
@EnableAutoConfiguration
@DirtiesContext
public class ColourCacheAcceptanceTest {

    private static final String COLOUR_CODE_2_2 = "COLOUR_CODE_2_2";

    private static final String COLOUR_CODE_NO_MATCH = "INVALID";

    private static final String  COLOUR_GROUP_ID_2 = "GROUP_ID_2";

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

        colourGroups = ReferenceDataFactory.getDefaultColourGroups();
        colourRepository.save(colourGroups);
        colourCache.refresh();

    }

    @Test
    public void shouldHaveColourFromCacheWithValidDataAvailable() {

        Colour colourFromCache = colourCache.getColour(COLOUR_CODE_2_2);
        assertNotNull(colourFromCache);

        ColourGroup colourGroup = colourRepository.findOne(COLOUR_GROUP_ID_2);
        Colour colourFromDb = colourGroup.getColours().get(1);

        assertEquals(colourFromCache, colourFromDb);

    }

    @Test
    public void shouldNotHaveColourForUnMatchingColourCode() {

        Colour colour = colourCache.getColour(COLOUR_CODE_NO_MATCH);
        assertNull(colour);

    }


}
