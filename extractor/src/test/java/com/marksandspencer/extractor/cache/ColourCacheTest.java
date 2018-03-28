package com.marksandspencer.extractor.cache;

import com.marksandspencer.extractor.domain.persistence.referencedata.Colour;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.factory.ReferenceDataFactory;
import com.marksandspencer.extractor.repository.ColourRepository;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.util.List;

import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ColourCacheTest {

    private static final int COLOUR_GROUP_SIZE = 100;

    private static final String COLOUR_CODE = "COLOUR_4";

    private static final String COLOUR_CODE_1 = "COLOUR_5";

    private static final String INVALID_COLOUR_CODE = "INVALID";

    @Mock
    private ColourRepository colourRepository;

    private List<ColourGroup> colourGroups = ReferenceDataFactory.getDefaultColourGroups(COLOUR_GROUP_SIZE);

    @InjectMocks
    private ColourCache colourCache;


    @Test
    public void shouldNotHaveColourBeforeRefresh() {

        assertNull(colourCache.getColour(COLOUR_CODE));

    }


    @Test
    public void shouldHaveColourAfterRefresh() {
        when(colourRepository.findAll()).thenReturn(colourGroups);
        assertNotNull(colourCache.getColour(COLOUR_CODE));

    }

    @Test
    public void shouldRefreshColourCacheAndReturnValidResult() {
        assertNull(colourCache.getColour(COLOUR_CODE));
        when(colourRepository.findAll()).thenReturn(colourGroups);
        colourCache.refresh();
        assertNotNull(colourCache.getColour(COLOUR_CODE));

    }

    @Test
    public void shouldNotHaveColourForInvalidColourCode() {
        when(colourRepository.findAll()).thenReturn(colourGroups);
        assertNull(colourCache.getColour(INVALID_COLOUR_CODE));
    }

    @Test
    public void shouldNotHaveColourIfColourCodeIsNull() {
        when(colourRepository.findAll()).thenReturn(colourGroups);
        assertNull(colourCache.getColour(null));
    }

    @Test
    public void shouldReturnValidColourDetailsForColourCode() {
        when(colourRepository.findAll()).thenReturn(colourGroups);

        Colour colour = colourCache.getColour(COLOUR_CODE_1);
        List<ColourDescription> colourDescriptions = colour.getDescriptions();

        assertNotNull(colourCache.getColour(COLOUR_CODE_1));
        assertEquals(2, colourDescriptions.size());
        assertThat(colourDescriptions.get(0).getId(),  is("COLOUR_DESC_ID1_5"));
        assertThat(colourDescriptions.get(0).getDescription(),  is("COLOUR_DESC1_5"));
        assertThat(colourDescriptions.get(0).getLanguage(),  is("EN"));
        assertThat(colourDescriptions.get(1).getId(),  is("COLOUR_DESC_ID2_5"));
        assertThat(colourDescriptions.get(1).getDescription(),  is("COLOUR_DESC2_5"));
        assertThat(colourDescriptions.get(1).getLanguage(),  is("FR"));

    }

}
