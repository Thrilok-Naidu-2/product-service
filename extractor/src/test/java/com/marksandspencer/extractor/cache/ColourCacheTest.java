package com.marksandspencer.extractor.cache;

import com.marksandspencer.extractor.domain.persistence.referencedata.Colour;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.factory.ReferenceDataFactory;
import com.marksandspencer.extractor.handler.referencedata.lookup.extractor.ColoursLookupDataExtractor;
import com.marksandspencer.extractor.repository.referencedata.ColourRepository;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ColourCacheTest {

    private static final String COLOUR_CODE_1_2 = "COLOUR_CODE_1_2";

    private static final String COLOUR_CODE_2_1 = "COLOUR_CODE_2_1";

    private static final String COLOUR_CODE_NO_MATCH = "XX";

    @Mock
    private ColourRepository colourRepository;

    private List<ColourGroup> colourGroups = ReferenceDataFactory.getDefaultColourGroups();

    private ColourCache colourCache;

    @Before
    public void setup() {
        colourCache = new ColourCache(colourRepository, new ColoursLookupDataExtractor());
    }

    @Test
    public void shouldNotHaveColourFromCacheWithEmptyDBData() {
        colourGroups = new ArrayList<>();
        when(colourRepository.findAll()).thenReturn(colourGroups);
        assertNull(colourCache.getColour(COLOUR_CODE_1_2));
    }


    @Test
    public void shouldHaveColourFromCacheWithValidDataAvailable() {
        when(colourRepository.findAll()).thenReturn(colourGroups);
        Colour colourFromCache = colourCache.getColour(COLOUR_CODE_1_2);
        Colour colourFromDb = colourGroups.get(0).getColours().get(1);
        assertColour(colourFromCache, colourFromDb);
    }

    @Test
    public void shouldNotHaveColourForNonMatchingColourCode() {
        when(colourRepository.findAll()).thenReturn(colourGroups);
        assertNull(colourCache.getColour(COLOUR_CODE_NO_MATCH));
    }

    @Test
    public void shouldNotHaveColourIfColourCodePassedIsNull() {
        when(colourRepository.findAll()).thenReturn(colourGroups);
        assertNull(colourCache.getColour(null));
    }

    @Test
    public void testColourHavingOnlyOneColourDescription() {
        colourGroups.get(1).getColours().get(0).getDescriptions().remove(0);
        when(colourRepository.findAll()).thenReturn(colourGroups);
        Colour colourFromCache = colourCache.getColour(COLOUR_CODE_2_1);
        Colour colourFromDb = colourGroups.get(1).getColours().get(0);
        assertColour(colourFromCache, colourFromDb);

    }

    private void assertColour(Colour colourFromCache, Colour colourFromDb) {
        assertNotNull(colourFromCache);
        assertEquals(colourFromCache, colourFromDb);
    }




}
