package com.marksandspencer.extractor.cache;

import com.marksandspencer.extractor.domain.persistence.referencedata.PrimarySizeCategory;
import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeRangeKey;
import com.marksandspencer.extractor.factory.ReferenceDataFactory;
import com.marksandspencer.extractor.repository.PrimarySizeRepository;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.util.List;

import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThat;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class PrimarySizeCacheTest {

    private static final int CATEGORY_SIZE = 100;

    private static final String RANGE_CODE1 = "RANGE_CODE_10";

    private static final String RANGE_CODE2 = "RANGE_CODE_24";

    private static final String RANGE_CODE3 = "RANGE_CODE_0";

    private static final String RANGE_CODE4 = "RANGE_CODE_9";

    private static final String RANGE_CODE_DUPLICATE = "RANGE_CODE";

    private static final String RANGE_CODE_INVALID = "INVALID";

    private static final String SIZE_DESC_ID1 = "10";

    private static final String SIZE_DESC_ID2 = "124";

    private static final String SIZE_DESC_ID3 = "00";

    private static final String SIZE_DESC_ID4 = "09";

    private static final String SIZE_DESC_ID_INVALID = "XX";


    @Mock
    private PrimarySizeRepository primarySizeRepository;

    private List<PrimarySizeCategory> primarySizeCategory = ReferenceDataFactory.getDefaultPrimarySizeCategories(CATEGORY_SIZE);

    @InjectMocks
    private PrimarySizeCache primarySizeCache;


    @Test
    public void shouldNotHavePrimarySizeBeforeRefresh() {

        assertNull(primarySizeCache.getSize(new SizeRangeKey(RANGE_CODE1, SIZE_DESC_ID1)));

    }


    @Test
    public void shouldHavePrimarySizeAfterRefresh() {
        when(primarySizeRepository.findAll()).thenReturn(primarySizeCategory);
        assertNotNull(primarySizeCache.getSize(new SizeRangeKey(RANGE_CODE1, SIZE_DESC_ID1)));

    }

    @Test
    public void shouldRefreshPrimarySizeCacheAndReturnValidResult() {
        assertNull(primarySizeCache.getSize(new SizeRangeKey(RANGE_CODE1, SIZE_DESC_ID1)));
        when(primarySizeRepository.findAll()).thenReturn(primarySizeCategory);
        primarySizeCache.refresh();
        assertNotNull(primarySizeCache.getSize(new SizeRangeKey(RANGE_CODE1, SIZE_DESC_ID1)));

    }

    @Test
    public void shouldNotHavePrimarySizeForInvalidRangeCodeAndValidSizeDescriptionId() {
        when(primarySizeRepository.findAll()).thenReturn(primarySizeCategory);
        assertNull(primarySizeCache.getSize(new SizeRangeKey(RANGE_CODE_INVALID, SIZE_DESC_ID1)));
    }

    @Test
    public void shouldNotHavePrimarySizeForBothInvalidRangeCodeAndSizeDescriptionId() {
        when(primarySizeRepository.findAll()).thenReturn(primarySizeCategory);
        assertNull(primarySizeCache.getSize(new SizeRangeKey(RANGE_CODE_INVALID, SIZE_DESC_ID_INVALID)));
    }

    @Test
    public void shouldReturnValidSizeValuesForGivenRangeCodeAndSizeDescription() {
        when(primarySizeRepository.findAll()).thenReturn(primarySizeCategory);
        Size size = primarySizeCache.getSize(new SizeRangeKey(RANGE_CODE1, SIZE_DESC_ID1));

        assertNotNull(size);

        List<SizeDescription> sizeDescriptions = size.getDescriptions();
        assertEquals(1, sizeDescriptions.size());
        SizeDescription sizeDescription = sizeDescriptions.get(0);
        assertThat(sizeDescription.getId(), is("000010"));
        assertThat(sizeDescription.getDescription(), is("SIZE_DESC1_10"));
        assertThat(sizeDescription.getLanguage(), is("EN"));


    }

    @Test
    public void shouldReturnValidSizeValuesForGivenRangeCodeAndSizeDescHavingMoreThanTwoDigits() {
        when(primarySizeRepository.findAll()).thenReturn(primarySizeCategory);
        Size size = primarySizeCache.getSize(new SizeRangeKey(RANGE_CODE2, SIZE_DESC_ID2));

        assertNotNull(size);

        List<SizeDescription> sizeDescriptions = size.getDescriptions();
        assertEquals(1, sizeDescriptions.size());
        SizeDescription sizeDescription = sizeDescriptions.get(0);
        assertThat(sizeDescription.getId(), is("000124"));
        assertThat(sizeDescription.getDescription(), is("SIZE_DESC2_24"));
        assertThat(sizeDescription.getLanguage(), is("EN"));


    }

    @Test
    public void shouldReturnValidSizeForRangeCodeAndSizeDescriptionIdHavingOnlyZeros() {
        when(primarySizeRepository.findAll()).thenReturn(primarySizeCategory);
        Size size = primarySizeCache.getSize(new SizeRangeKey(RANGE_CODE3, SIZE_DESC_ID3));

        assertNotNull(size);

        List<SizeDescription> sizeDescriptions = size.getDescriptions();
        assertEquals(1, sizeDescriptions.size());
        SizeDescription sizeDescription = sizeDescriptions.get(0);
        assertThat(sizeDescription.getId(), is("00000"));
        assertThat(sizeDescription.getDescription(), is("SIZE_DESC1_0"));
        assertThat(sizeDescription.getLanguage(), is("EN"));

    }

    @Test
    public void shouldReturnValidSizeForRangeCodeAndSizeDescriptionIdHavingOnlyOneDigit() {
        when(primarySizeRepository.findAll()).thenReturn(primarySizeCategory);
        Size size = primarySizeCache.getSize(new SizeRangeKey(RANGE_CODE4, SIZE_DESC_ID4));

        assertNotNull(size);

        List<SizeDescription> sizeDescriptions = size.getDescriptions();
        assertEquals(1, sizeDescriptions.size());
        SizeDescription sizeDescription = sizeDescriptions.get(0);
        assertThat(sizeDescription.getId(), is("00009"));
        assertThat(sizeDescription.getDescription(), is("SIZE_DESC1_9"));
        assertThat(sizeDescription.getLanguage(), is("EN"));

    }

    @Test
    public void shouldNotHaveSizeDescriptionForDuplicateRangeCodeAndSizeDescription() {
        when(primarySizeRepository.findAll()).thenReturn(ReferenceDataFactory.getDefaultPrimarySizeCategoriesWithDuplicateRangeCodeAndDescId());
        Size size = primarySizeCache.getSize(new SizeRangeKey(RANGE_CODE_DUPLICATE, SIZE_DESC_ID1));

        assertNull(size);

    }
}

