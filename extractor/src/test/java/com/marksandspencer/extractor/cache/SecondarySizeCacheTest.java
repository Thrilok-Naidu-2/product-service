package com.marksandspencer.extractor.cache;

import com.marksandspencer.extractor.domain.persistence.referencedata.SecondarySizeCategory;
import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeRangeKey;
import com.marksandspencer.extractor.factory.ReferenceDataFactory;
import com.marksandspencer.extractor.repository.SecondarySizeRepository;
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
public class SecondarySizeCacheTest {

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
    private SecondarySizeRepository secondarySizeRepository;

    private List<SecondarySizeCategory> secondarySizeCategory = ReferenceDataFactory.getDefaultSecondarySizeCategories(CATEGORY_SIZE);

    @InjectMocks
    private SecondarySizeCache secondarySizeCache;


    @Test
    public void shouldNotHaveSecondarySizeBeforeRefresh() {

        assertNull(secondarySizeCache.getSize(new SizeRangeKey(RANGE_CODE1, SIZE_DESC_ID1)));

    }


    @Test
    public void shouldHaveSecondarySizeAfterRefresh() {
        when(secondarySizeRepository.findAll()).thenReturn(secondarySizeCategory);
        assertNotNull(secondarySizeCache.getSize(new SizeRangeKey(RANGE_CODE1, SIZE_DESC_ID1)));

    }

    @Test
    public void shouldRefreshSecondarySizeCacheAndReturnValidResult() {
        assertNull(secondarySizeCache.getSize(new SizeRangeKey(RANGE_CODE1, SIZE_DESC_ID1)));
        when(secondarySizeRepository.findAll()).thenReturn(secondarySizeCategory);
        secondarySizeCache.refresh();
        assertNotNull(secondarySizeCache.getSize(new SizeRangeKey(RANGE_CODE1, SIZE_DESC_ID1)));

    }

    @Test
    public void shouldNotHaveSecondarySizeForInvalidRangeCodeAndValidSizeDescriptionId() {
        when(secondarySizeRepository.findAll()).thenReturn(secondarySizeCategory);
        assertNull(secondarySizeCache.getSize(new SizeRangeKey(RANGE_CODE_INVALID, SIZE_DESC_ID1)));
    }

    @Test
    public void shouldNotHaveSecondarySizeForBothInvalidRangeCodeAndSizeDescriptionId() {
        when(secondarySizeRepository.findAll()).thenReturn(secondarySizeCategory);
        assertNull(secondarySizeCache.getSize(new SizeRangeKey(RANGE_CODE_INVALID, SIZE_DESC_ID_INVALID)));
    }

    @Test
    public void shouldReturnValidSizeValuesForGivenRangeCodeAndSizeDescription() {
        when(secondarySizeRepository.findAll()).thenReturn(secondarySizeCategory);
        Size size = secondarySizeCache.getSize(new SizeRangeKey(RANGE_CODE1, SIZE_DESC_ID1));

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
        when(secondarySizeRepository.findAll()).thenReturn(secondarySizeCategory);
        Size size = secondarySizeCache.getSize(new SizeRangeKey(RANGE_CODE2, SIZE_DESC_ID2));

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
        when(secondarySizeRepository.findAll()).thenReturn(secondarySizeCategory);
        Size size = secondarySizeCache.getSize(new SizeRangeKey(RANGE_CODE3, SIZE_DESC_ID3));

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
        when(secondarySizeRepository.findAll()).thenReturn(secondarySizeCategory);
        Size size = secondarySizeCache.getSize(new SizeRangeKey(RANGE_CODE4, SIZE_DESC_ID4));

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
        when(secondarySizeRepository.findAll()).thenReturn(ReferenceDataFactory.getDefaultSecondarySizeCategoriesWithDuplicateRangeCodeAndDescId());
        Size size = secondarySizeCache.getSize(new SizeRangeKey(RANGE_CODE_DUPLICATE, SIZE_DESC_ID1));

        assertNull(size);

    }
}

