package com.marksandspencer.extractor.service;

import com.marksandspencer.extractor.cache.ColourCache;
import com.marksandspencer.extractor.cache.PrimarySizeCache;
import com.marksandspencer.extractor.cache.SecondarySizeCache;
import com.marksandspencer.extractor.domain.persistence.referencedata.Colour;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeLookupKey;
import com.marksandspencer.extractor.service.impl.ReferenceDataServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;

import static java.util.Arrays.asList;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(SpringExtension.class)
public class ReferenceDataServiceTest {

    private static final String COLOUR_CODE = "Y0";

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

    @Mock
    private ColourCache colourCache;

    @Mock
    private PrimarySizeCache primarySizeCache;

    @Mock
    private SecondarySizeCache secondarySizeCache;

    @InjectMocks
    private ReferenceDataServiceImpl referenceDataService;


    @Test
    public void shouldGetColourCacheForValidColourCode() {
        Colour colourRef = getDefaultColour();
        when(colourCache.getColour(COLOUR_CODE)).thenReturn(colourRef);
        Colour colour = referenceDataService.getColour(COLOUR_CODE);
        assertEquals(colour, colourRef);

    }

    @Test
    public void shouldGetPrimarySizeCache() {
        Size sizeRef = buildSize();
        when(primarySizeCache.getSize(new SizeLookupKey(RANGE_CODE, SIZE_DESC_ID))).thenReturn(sizeRef);
        Size size = referenceDataService.getPrimarySize(RANGE_CODE, SIZE_DESC_ID);
        assertEquals(size, sizeRef);
    }


    @Test
    public void shouldGetSecondarySizeCache() {
        Size sizeRef = buildSize();
        when(secondarySizeCache.getSize(new SizeLookupKey(RANGE_CODE, SIZE_DESC_ID))).thenReturn(sizeRef);
        Size size = referenceDataService.getSecondarySize(RANGE_CODE, SIZE_DESC_ID);
        assertEquals(size, sizeRef);
    }

    private Colour getDefaultColour() {
        List<ColourDescription> colourDescs = asList(new ColourDescription(LANGUAGE_EN, COLOUR_DESC_1, COLOUR_ID_1), new ColourDescription(LANGUAGE_FR, COLOUR_DESC_2,  COLOUR_ID_2));
        Colour colour = new com.marksandspencer.extractor.domain.persistence.referencedata.Colour(COLOUR_CODE, colourDescs);
        return colour;
    }

    private Size buildSize() {
        Size size = new Size(SIZE_INDEX, SIZE_POSITION, asList(new SizeDescription(LANGUAGE_EN, SIZE_DESC, SIZE_DESC_ID_1)));
        return size;

    }

}
