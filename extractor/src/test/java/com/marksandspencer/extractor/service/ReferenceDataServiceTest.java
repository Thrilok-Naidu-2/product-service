package com.marksandspencer.extractor.service;

import com.marksandspencer.extractor.cache.ColourCache;
import com.marksandspencer.extractor.cache.PrimarySizeCache;
import com.marksandspencer.extractor.cache.SecondarySizeCache;
import com.marksandspencer.extractor.domain.persistence.referencedata.Colour;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCacheKey;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeDescription;
import com.marksandspencer.extractor.service.impl.ReferenceDataServiceImpl;
import org.junit.Test;

import java.util.List;

import static java.util.Arrays.asList;
import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

public class ReferenceDataServiceTest {

    private static final String COLOUR_CODE = "Y0";

    private static final String COLOUR_CODE_NO_MATCH = "Y1";

    private static final String COLOUR_DESC_1 = "BLACK";

    private static final String COLOUR_DESC_2 = "BLACK_FR";

    private static final String COLOUR_ID_1 = "ID1";

    private static final String COLOUR_ID_2 = "ID2";

    private static final String LANGUAGE_EN = "EN";

    private static final String LANGUAGE_FR = "FR";

    private static final String RANGE_CODE = "R2";

    private static final String SIZE_INDEX = "02";

    private static final String SIZE_POSITION = "07";

    private static final String SIZE_DESC_ID = "01";

    private static final String SIZE_DESC = "Leg lengths";

    private static final String SIZE_DESC_ID_1 = "000001";

    private static final String RANGE_CODE_NO_MATCH = "R3";

    private static final String SIZE_DESC_ID_NO_MATCH = "XX";

    private final ColourCache colourCache = mock(ColourCache.class);

    private final PrimarySizeCache primarySizeCache = mock(PrimarySizeCache.class);

    private final SecondarySizeCache secondarySizeCache = mock(SecondarySizeCache.class);

    private Size size;

    @Test
    public void shouldGetColourCacheForValidColourCode() {

        ReferenceDataServiceImpl refData = new ReferenceDataServiceImpl(colourCache, primarySizeCache, secondarySizeCache);
        final Colour colourRef = new com.marksandspencer.extractor.domain.persistence.referencedata.Colour(COLOUR_CODE, getDefaultColourDescriptions());
        when(colourCache.getColour(COLOUR_CODE)).thenReturn(colourRef);
        final Colour colour = refData.getColour(COLOUR_CODE);

        verify(colourCache, times(1)).getColour(COLOUR_CODE);
        assertNotNull(colour);
        assertThat(colour.getCode(), is(COLOUR_CODE));
        assertThat(colour.getDescriptions().size(), is(2));
        assertThat( colour.getDescriptions().get(0).getDescription(), is(COLOUR_DESC_1));
        assertThat( colour.getDescriptions().get(0).getId(), is(COLOUR_ID_1));
        assertThat( colour.getDescriptions().get(0).getLanguage(), is(LANGUAGE_EN));
        assertThat( colour.getDescriptions().get(1).getDescription(), is(COLOUR_DESC_2));
        assertThat( colour.getDescriptions().get(1).getId(), is(COLOUR_ID_2));
        assertThat( colour.getDescriptions().get(1).getLanguage(), is(LANGUAGE_FR));

    }

    @Test
    public void shouldNotGetColourCacheForUnMatchingColourCode() {

        ReferenceDataServiceImpl referenceDataService = new ReferenceDataServiceImpl(colourCache, primarySizeCache, secondarySizeCache);
        when(colourCache.getColour(COLOUR_CODE_NO_MATCH)).thenReturn(null);
        final Colour colour = referenceDataService.getColour(COLOUR_CODE_NO_MATCH);
        verify(colourCache, times(1)).getColour(COLOUR_CODE_NO_MATCH);
        assertNull(colour);


    }

    @Test
    public void shouldGetPrimarySizeCache() {
        ReferenceDataServiceImpl referenceDataService = new ReferenceDataServiceImpl(colourCache, primarySizeCache, secondarySizeCache);
        size = buildSize();
        when(primarySizeCache.getSize(new SizeCacheKey(RANGE_CODE, SIZE_DESC_ID))).thenReturn(size);
        final Size size = referenceDataService.getPrimarySize(RANGE_CODE, SIZE_DESC_ID);
        verify(primarySizeCache, times(1)).getSize(new SizeCacheKey(RANGE_CODE, SIZE_DESC_ID));
        assertSize(size);
    }

    @Test
    public void shouldNotGetPrimarySizeCacheForUnMatchingRangeCode() {
        ReferenceDataServiceImpl referenceDataService = new ReferenceDataServiceImpl(colourCache, primarySizeCache, secondarySizeCache);
        when(primarySizeCache.getSize(new SizeCacheKey(RANGE_CODE_NO_MATCH, SIZE_DESC_ID))).thenReturn(null);
        final Size size = referenceDataService.getPrimarySize(RANGE_CODE_NO_MATCH, SIZE_DESC_ID);
        verify(primarySizeCache, times(1)).getSize(new SizeCacheKey(RANGE_CODE_NO_MATCH, SIZE_DESC_ID));
        assertNull(size);
    }

    @Test
    public void shouldNotGetPrimarySizeCacheForUnMatchingSizeDescId() {
        ReferenceDataServiceImpl referenceDataService = new ReferenceDataServiceImpl(colourCache, primarySizeCache, secondarySizeCache);
        when(primarySizeCache.getSize(new SizeCacheKey(RANGE_CODE, SIZE_DESC_ID_NO_MATCH))).thenReturn(size);
        final Size size = referenceDataService.getPrimarySize(RANGE_CODE, SIZE_DESC_ID_NO_MATCH);
        verify(primarySizeCache, times(1)).getSize(new SizeCacheKey(RANGE_CODE, SIZE_DESC_ID_NO_MATCH));
        assertNull(size);
    }

    @Test
    public void shouldGetSecondarySizeCache() {

        ReferenceDataServiceImpl referenceDataService = new ReferenceDataServiceImpl(colourCache, primarySizeCache, secondarySizeCache);
        size = buildSize();
        when(secondarySizeCache.getSize(new SizeCacheKey(RANGE_CODE, SIZE_DESC_ID ))).thenReturn(size);
        final Size size = referenceDataService.getSecondarySize(RANGE_CODE, SIZE_DESC_ID);
        verify(secondarySizeCache, times(1)).getSize(new SizeCacheKey(RANGE_CODE, SIZE_DESC_ID));
        assertSize(size);
    }

    @Test
    public void shouldNotGetSecondarySizeCacheForUnMatchingRangeCode() {
        ReferenceDataServiceImpl referenceDataService = new ReferenceDataServiceImpl(colourCache, primarySizeCache, secondarySizeCache);
        when(secondarySizeCache.getSize(new SizeCacheKey(RANGE_CODE_NO_MATCH, SIZE_DESC_ID))).thenReturn(null);
        final Size size = referenceDataService.getSecondarySize(RANGE_CODE_NO_MATCH, SIZE_DESC_ID);
        verify(secondarySizeCache, times(1)).getSize(new SizeCacheKey(RANGE_CODE_NO_MATCH, SIZE_DESC_ID));
        assertNull(size);
    }

    @Test
    public void shouldNotGetSecondarySizeCacheForUnMatchingSizeDescId() {
        ReferenceDataServiceImpl referenceDataService = new ReferenceDataServiceImpl(colourCache, primarySizeCache, secondarySizeCache);
        when(secondarySizeCache.getSize(new SizeCacheKey(RANGE_CODE, SIZE_DESC_ID_NO_MATCH))).thenReturn(null);
        final Size size = referenceDataService.getSecondarySize(RANGE_CODE, SIZE_DESC_ID_NO_MATCH);
        verify(secondarySizeCache, times(1)).getSize(new SizeCacheKey(RANGE_CODE, SIZE_DESC_ID_NO_MATCH));
        assertNull(size);
    }

    private List<ColourDescription> getDefaultColourDescriptions() {
        return asList(new ColourDescription(LANGUAGE_EN, COLOUR_DESC_1, COLOUR_ID_1), new ColourDescription(LANGUAGE_FR, COLOUR_DESC_2,  COLOUR_ID_2) );
    }

    private void assertSize(final Size size) {
        assertNotNull(size);
        assertThat(size.getIndex(), is(SIZE_INDEX));
        assertThat(size.getPosition(), is(SIZE_POSITION));
        assertThat(size.getDescriptions().get(0).getDescription(), is(SIZE_DESC));
        assertThat(size.getDescriptions().get(0).getLanguage(), is(LANGUAGE_EN));
        assertThat(size.getDescriptions().get(0).getId(), is(SIZE_DESC_ID_1));

    }

    private Size buildSize() {
        Size size = new Size(SIZE_INDEX, SIZE_POSITION, asList(new SizeDescription(LANGUAGE_EN, SIZE_DESC, SIZE_DESC_ID_1)));
        return size;

    }

}
