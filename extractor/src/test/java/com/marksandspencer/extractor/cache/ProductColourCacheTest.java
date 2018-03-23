package com.marksandspencer.extractor.cache;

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
public class ProductColourCacheTest {

    private static final int COLOUR_GROUP_SIZE = 100;

    private static final String COLOUR_CODE = "COLOUR_4";

    private static final String COLOUR_CODE_1 = "COLOUR_5";

    private static final String INVALID_COLOUR_CODE = "INVALID";

    @Mock
    private ColourRepository colourRepository;

    private List<ColourGroup> colourGroups = ReferenceDataFactory.getDefaultColourGroups(COLOUR_GROUP_SIZE);

    @InjectMocks
    private ColourGroupCache colourGroupCache;


    @Test
    public void shouldNotHaveColourDescriptionBeforeRefresh() {

        assertNull(colourGroupCache.getColourDescriptions(COLOUR_CODE));

    }


    @Test
    public void shouldHaveColourDescriptionAfterRefresh() {
        when(colourRepository.findAll()).thenReturn(colourGroups);
        assertNotNull(colourGroupCache.getColourDescriptions(COLOUR_CODE));

    }

    @Test
    public void shouldRefreshColourGroupCacheAndReturnValidResult() {
        assertNull(colourGroupCache.getColourDescriptions(COLOUR_CODE));
        when(colourRepository.findAll()).thenReturn(colourGroups);
        colourGroupCache.refresh();
        assertNotNull(colourGroupCache.getColourDescriptions(COLOUR_CODE));

    }

    @Test
    public void shouldNotHaveColourDescriptionForInvalidColourCode() {
        when(colourRepository.findAll()).thenReturn(colourGroups);
        assertNull(colourGroupCache.getColourDescriptions(INVALID_COLOUR_CODE));
    }

    @Test
    public void shouldNotHaveColourDescriptionIfColourCodeisNull() {
        when(colourRepository.findAll()).thenReturn(colourGroups);
        assertNull(colourGroupCache.getColourDescriptions(null));
    }

    @Test
    public void shouldReturnValidColourDescriptionForColourCode() {
        when(colourRepository.findAll()).thenReturn(colourGroups);

        List<ColourDescription> colourDescriptions = colourGroupCache.getColourDescriptions(COLOUR_CODE_1);

        assertNotNull(colourGroupCache.getColourDescriptions(COLOUR_CODE_1));
        assertEquals(2, colourDescriptions.size());
        assertThat(colourDescriptions.get(0).getId(),  is("COLOUR_DESC_ID1_5"));
        assertThat(colourDescriptions.get(0).getDescription(),  is("COLOUR_DESC1_5"));
        assertThat(colourDescriptions.get(0).getLanguage(),  is("EN"));
        assertThat(colourDescriptions.get(1).getId(),  is("COLOUR_DESC_ID2_5"));
        assertThat(colourDescriptions.get(1).getDescription(),  is("COLOUR_DESC2_5"));
        assertThat(colourDescriptions.get(1).getLanguage(),  is("FR"));

    }

}
