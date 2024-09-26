package com.marksandspencer.extractor.cache;

import com.marksandspencer.extractor.domain.persistence.referencedata.Colour;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.handler.referencedata.lookup.extractor.ColoursLookupDataExtractor;
import com.marksandspencer.extractor.repository.referencedata.ColourRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static com.marksandspencer.extractor.domain.ColourFactoryConstants.COLOUR_CODE_1_1;
import static com.marksandspencer.extractor.domain.ColourFactoryConstants.COLOUR_CODE_1_2;
import static com.marksandspencer.extractor.domain.persistence.referencedata.ColourFactory.colour_1_2;
import static com.marksandspencer.extractor.domain.persistence.referencedata.ColourFactory.getDefaultColoursForAllGroups;
import static java.util.Collections.emptyList;
import static java.util.stream.Collectors.toMap;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ColourCacheTest {

    private static final String COLOUR_CODE_NO_MATCH = "XX";

    @Mock
    private List<ColourGroup> colourGroups;

    @Mock
    private ColourRepository colourRepository;

    @Mock
    private ColoursLookupDataExtractor lookupDataExtractor;

    @InjectMocks
    private ColourCache colourCache;

    @Test
    public void shouldRefreshCacheForLookupIfCacheIsEmpty() {

        //Nothing is in cache
        Map<String, Colour> cachedData = colourCache.getCachedData();
        assertNull(cachedData);

        //Should refresh for first lookup
        Map<String, Colour> lookupData = getDefaultColoursLookupData();

        when(colourRepository.findAll()).thenReturn(colourGroups);
        when(lookupDataExtractor.extractLookupData(colourGroups)).thenReturn(lookupData);

        colourCache.getColour(COLOUR_CODE_1_1);

        verify(colourRepository, times(1)).findAll();
        verify(lookupDataExtractor, times(1)).extractLookupData(colourGroups);

        cachedData = colourCache.getCachedData();
        assertEquals(lookupData, cachedData);

        //Should not refresh for second lookup
        colourCache.getColour(COLOUR_CODE_1_2);

        verify(colourRepository, times(1)).findAll();
        verify(lookupDataExtractor, times(1)).extractLookupData(colourGroups);

        cachedData = colourCache.getCachedData();
        assertEquals(lookupData, cachedData);
    }

    @Test
    public void shouldNotRefreshCacheIfNoReferenceData() {

        //Nothing is in cache
        Map<String, Colour> cachedData = colourCache.getCachedData();
        assertNull(cachedData);

        //Should try to refresh for first lookup
        when(colourRepository.findAll()).thenReturn(emptyList());

        colourCache.getColour(COLOUR_CODE_1_1);

        verify(colourRepository, times(1)).findAll();
        verify(lookupDataExtractor, never()).extractLookupData(anyList());

        //But nothing is in cache
        cachedData = colourCache.getCachedData();
        assertNull(cachedData);
    }

    @Test
    public void shouldHaveColourFromCacheWithValidDataAvailable() {
        when(colourRepository.findAll()).thenReturn(colourGroups);
        when(lookupDataExtractor.extractLookupData(colourGroups)).thenReturn(getDefaultColoursLookupData());

        Colour colourFromCache = colourCache.getColour(COLOUR_CODE_1_2);

        assertEquals(colour_1_2(), colourFromCache);
    }

    @Test
    public void shouldNotHaveColourFromCacheIfCacheIsEmpty() {

        when(colourRepository.findAll()).thenReturn(emptyList());

        Colour colourFromCache = colourCache.getColour(COLOUR_CODE_1_1);

        Map<String, Colour> cachedData = colourCache.getCachedData();
        assertNull(cachedData);

        assertNull(colourFromCache);
    }

    @Test
    public void shouldNotHaveColourIfColourCodePassedIsNull() {
        getAndAssertNonMatchingColour(null);
    }

    @Test
    public void shouldNotHaveColourForNonMatchingColourCode() {
        getAndAssertNonMatchingColour(COLOUR_CODE_NO_MATCH);
    }

    private void getAndAssertNonMatchingColour(String colourCode) {
        when(colourRepository.findAll()).thenReturn(colourGroups);
        when(lookupDataExtractor.extractLookupData(colourGroups)).thenReturn(getDefaultColoursLookupData());

        Colour colourFromCache = colourCache.getColour(colourCode);

        assertNull(colourFromCache);
        verify(lookupDataExtractor, times(1)).extractLookupData(colourGroups);
    }

    @Test
    public void shouldNotPropagateExceptionsForRefresh() {

        when(colourRepository.findAll()).thenThrow(new IllegalArgumentException("Test"));

        colourCache.refresh();
    }

    @Test
    public void shouldNotPropagateExceptionsForRefreshWhenGettingColour() {

        when(colourRepository.findAll()).thenThrow(new IllegalArgumentException("Test"));

        Colour colourFromCache = colourCache.getColour(COLOUR_CODE_1_2);

        assertNull(colourFromCache);
    }


    private Map<String, Colour> getDefaultColoursLookupData() {
        return getDefaultColoursForAllGroups().stream().collect(toMap(Colour::getCode, Function.identity()));
    }

}
