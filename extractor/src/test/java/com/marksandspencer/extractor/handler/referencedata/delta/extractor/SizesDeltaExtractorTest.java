package com.marksandspencer.extractor.handler.referencedata.delta.extractor;

import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategory;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeLookupKey;
import com.marksandspencer.extractor.domain.referencedata.delta.DeltaWithStats;
import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import com.marksandspencer.extractor.handler.referencedata.lookup.extractor.SizesLookupDataExtractor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.marksandspencer.extractor.domain.SizeFactoryConstants.RANGE_CODE_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.RANGE_CODE_1_2;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.RANGE_CODE_2_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_INDEX_PADDED_1_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_INDEX_PADDED_1_1_2;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_INDEX_PADDED_1_2_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_INDEX_PADDED_2_1_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.sizeDescription_1_1_1_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.sizeDescription_1_1_2_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.sizeDescription_1_2_1_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.sizeDescription_2_1_1_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.size_1_1_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.size_1_1_2;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.size_1_2_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.size_2_1_1;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doReturn;

@ExtendWith(MockitoExtension.class)
public class SizesDeltaExtractorTest {

    public static final String CHANGED_VALUE = "CHANGED_VALUE";

    @Mock
    private List<SizeCategory> currentReferenceData;

    @Mock
    private List<SizeCategory> newReferenceData;

    @Mock
    private SizesLookupDataExtractor lookupDataExtractor;

    @InjectMocks
    private SizesDeltaExtractor sizesDeltaExtractor;

    @Test
    public void shouldGetNoDeltaForSameSizes() {

        Map<SizeLookupKey, Size> defaultSizes = getDefaultSizes();

        doReturn(defaultSizes).when(lookupDataExtractor).extractLookupData(currentReferenceData);

        doReturn(defaultSizes).when(lookupDataExtractor).extractLookupData(newReferenceData);

        DeltaWithStats<SizesDelta> deltaWithStats = sizesDeltaExtractor.getDeltaWithStats(currentReferenceData, newReferenceData);

        SizesDelta delta = deltaWithStats.getDelta();
        assertEquals(0, delta.getSizesAdded().size());
        assertEquals(0, delta.getSizesRemoved().size());
        assertEquals(0, delta.getSizesChanged().size());

        assertEquals(defaultSizes.size(), deltaWithStats.getOrigCount());
        assertEquals(defaultSizes.size(), deltaWithStats.getNewCount());
    }

    @Test
    public void shouldGetAddedSizes() {

        doReturn(getDefaultSizes()).when(lookupDataExtractor).extractLookupData(currentReferenceData);

        Map<SizeLookupKey, Size> addedSizes = new HashMap<>();
        addedSizes.put(key(RANGE_CODE_1_2, SIZE_INDEX_PADDED_1_1_1), size_1_1_1(sizeDescription_1_1_1_1()));
        addedSizes.put(key(RANGE_CODE_2_1, SIZE_INDEX_PADDED_1_1_1), size_1_1_1(sizeDescription_1_1_1_1()));

        Map<SizeLookupKey, Size> newSizes = getDefaultSizes();
        newSizes.putAll(addedSizes);

        doReturn(newSizes).when(lookupDataExtractor).extractLookupData(newReferenceData);

        DeltaWithStats<SizesDelta> deltaWithStats = sizesDeltaExtractor.getDeltaWithStats(currentReferenceData, newReferenceData);

        SizesDelta delta = deltaWithStats.getDelta();
        assertEquals(addedSizes, delta.getSizesAdded());
        assertEquals(0, delta.getSizesRemoved().size());
        assertEquals(0, delta.getSizesChanged().size());

        assertEquals(getDefaultSizes().size(), deltaWithStats.getOrigCount());
        assertEquals(newSizes.size(), deltaWithStats.getNewCount());
    }

    @Test
    public void shouldGetRemovedSizes() {

        doReturn(getDefaultSizes()).when(lookupDataExtractor).extractLookupData(currentReferenceData);

        Map<SizeLookupKey, Size> newSizes = getDefaultSizes();
        newSizes.remove(key(RANGE_CODE_1_1, SIZE_INDEX_PADDED_1_1_2));
        newSizes.remove(key(RANGE_CODE_2_1, SIZE_INDEX_PADDED_2_1_1));

        doReturn(newSizes).when(lookupDataExtractor).extractLookupData(newReferenceData);

        DeltaWithStats<SizesDelta> deltaWithStats = sizesDeltaExtractor.getDeltaWithStats(currentReferenceData, newReferenceData);

        Map<SizeLookupKey, Size> removedSizes = new HashMap<>();
        removedSizes.put(key(RANGE_CODE_1_1, SIZE_INDEX_PADDED_1_1_2), size_1_1_2(sizeDescription_1_1_2_1()));
        removedSizes.put(key(RANGE_CODE_2_1, SIZE_INDEX_PADDED_2_1_1), size_2_1_1(sizeDescription_2_1_1_1()));

        SizesDelta delta = deltaWithStats.getDelta();
        assertEquals(0, delta.getSizesAdded().size());
        assertEquals(removedSizes, delta.getSizesRemoved());
        assertEquals(0, delta.getSizesChanged().size());

        assertEquals(getDefaultSizes().size(), deltaWithStats.getOrigCount());
        assertEquals(newSizes.size(), deltaWithStats.getNewCount());
    }

    @Test
    public void shouldGetChangedSizesForChangedPosition() {

        doReturn(getDefaultSizes()).when(lookupDataExtractor).extractLookupData(currentReferenceData);

        Map<SizeLookupKey, Size> newSizes = getDefaultSizes();
        newSizes.get(key(RANGE_CODE_1_1, SIZE_INDEX_PADDED_1_1_2)).setPosition(CHANGED_VALUE);
        newSizes.get(key(RANGE_CODE_2_1, SIZE_INDEX_PADDED_2_1_1)).setPosition(CHANGED_VALUE);

        doReturn(newSizes).when(lookupDataExtractor).extractLookupData(newReferenceData);

        DeltaWithStats<SizesDelta> deltaWithStats = sizesDeltaExtractor.getDeltaWithStats(currentReferenceData, newReferenceData);

        Map<SizeLookupKey, Size> changedSizes = new HashMap<>();
        changedSizes.put(key(RANGE_CODE_1_1, SIZE_INDEX_PADDED_1_1_2), newSizes.get(key(RANGE_CODE_1_1, SIZE_INDEX_PADDED_1_1_2)));
        changedSizes.put(key(RANGE_CODE_2_1, SIZE_INDEX_PADDED_2_1_1), newSizes.get(key(RANGE_CODE_2_1, SIZE_INDEX_PADDED_2_1_1)));

        SizesDelta delta = deltaWithStats.getDelta();
        assertEquals(0, delta.getSizesAdded().size());
        assertEquals(0, delta.getSizesRemoved().size());
        assertEquals(changedSizes, delta.getSizesChanged());

        assertEquals(getDefaultSizes().size(), deltaWithStats.getOrigCount());
        assertEquals(newSizes.size(), deltaWithStats.getNewCount());
    }

    @Test
    public void shouldGetChangedSizesForChangedDescription() {

        doReturn(getDefaultSizes()).when(lookupDataExtractor).extractLookupData(currentReferenceData);

        Map<SizeLookupKey, Size> newSizes = getDefaultSizes();
        newSizes.get(key(RANGE_CODE_1_1, SIZE_INDEX_PADDED_1_1_2)).getDescriptions().get(0).setDescription(CHANGED_VALUE);
        newSizes.get(key(RANGE_CODE_2_1, SIZE_INDEX_PADDED_2_1_1)).getDescriptions().get(0).setDescription(CHANGED_VALUE);

        doReturn(newSizes).when(lookupDataExtractor).extractLookupData(newReferenceData);

        DeltaWithStats<SizesDelta> deltaWithStats = sizesDeltaExtractor.getDeltaWithStats(currentReferenceData, newReferenceData);

        Map<SizeLookupKey, Size> changedSizes = new HashMap<>();
        changedSizes.put(key(RANGE_CODE_1_1, SIZE_INDEX_PADDED_1_1_2), newSizes.get(key(RANGE_CODE_1_1, SIZE_INDEX_PADDED_1_1_2)));
        changedSizes.put(key(RANGE_CODE_2_1, SIZE_INDEX_PADDED_2_1_1), newSizes.get(key(RANGE_CODE_2_1, SIZE_INDEX_PADDED_2_1_1)));

        SizesDelta delta = deltaWithStats.getDelta();
        assertEquals(0, delta.getSizesAdded().size());
        assertEquals(0, delta.getSizesRemoved().size());
        assertEquals(changedSizes, delta.getSizesChanged());

        assertEquals(getDefaultSizes().size(), deltaWithStats.getOrigCount());
        assertEquals(newSizes.size(), deltaWithStats.getNewCount());
    }

    @Test
    public void shouldAddUpChanges() {

        doReturn(getDefaultSizes()).when(lookupDataExtractor).extractLookupData(currentReferenceData);

        Map<SizeLookupKey, Size> newSizes = getDefaultSizes();
        //add
        newSizes.put(key(RANGE_CODE_1_2, SIZE_INDEX_PADDED_1_1_1), size_1_1_1(sizeDescription_1_1_1_1()));
        //remove
        newSizes.remove(key(RANGE_CODE_1_1, SIZE_INDEX_PADDED_1_1_2));
        //change
        newSizes.get(key(RANGE_CODE_2_1, SIZE_INDEX_PADDED_2_1_1)).getDescriptions().get(0).setDescription(CHANGED_VALUE);

        doReturn(newSizes).when(lookupDataExtractor).extractLookupData(newReferenceData);

        DeltaWithStats<SizesDelta> deltaWithStats = sizesDeltaExtractor.getDeltaWithStats(currentReferenceData, newReferenceData);

        SizesDelta delta = deltaWithStats.getDelta();
        assertEquals(1, delta.getSizesAdded().size());
        assertEquals(1, delta.getSizesRemoved().size());
        assertEquals(1, delta.getSizesChanged().size());

        assertEquals(getDefaultSizes().size(), deltaWithStats.getOrigCount());
        assertEquals(newSizes.size(), deltaWithStats.getNewCount());
    }

    private Map<SizeLookupKey, Size> getDefaultSizes() {
        Map<SizeLookupKey, Size> sizes = new HashMap<>();
        sizes.put(key(RANGE_CODE_1_1, SIZE_INDEX_PADDED_1_1_1), size_1_1_1(sizeDescription_1_1_1_1()));
        sizes.put(key(RANGE_CODE_1_1, SIZE_INDEX_PADDED_1_1_2), size_1_1_2(sizeDescription_1_1_2_1()));
        sizes.put(key(RANGE_CODE_1_2, SIZE_INDEX_PADDED_1_2_1), size_1_2_1(sizeDescription_1_2_1_1()));
        sizes.put(key(RANGE_CODE_2_1, SIZE_INDEX_PADDED_2_1_1), size_2_1_1(sizeDescription_2_1_1_1()));
        return sizes;
    }

    private SizeLookupKey key(String rangeCode, String sizeIndex) {
        return new SizeLookupKey(rangeCode, sizeIndex);
    }

}