package com.marksandspencer.extractor.handler.referencedata.delta.extractor;

import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeLookupKey;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategory;
import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import com.marksandspencer.extractor.handler.referencedata.lookup.extractor.SizesLookupDataExtractor;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.marksandspencer.extractor.domain.SizeFactoryConstants.RANGE_CODE_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.RANGE_CODE_1_2;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.RANGE_CODE_2_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_DESCRIPTION_ID_PADDED_1_1_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_DESCRIPTION_ID_PADDED_1_1_2_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_DESCRIPTION_ID_PADDED_1_2_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_DESCRIPTION_ID_PADDED_2_1_1_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.sizeDescription_1_1_1_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.sizeDescription_1_1_2_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.sizeDescription_1_2_1_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.sizeDescription_2_1_1_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.size_1_1_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.size_1_1_2;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.size_1_2_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.size_2_1_1;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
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

		when(lookupDataExtractor.extractLookupData(currentReferenceData)).thenReturn(getDefaultSizes());

		when(lookupDataExtractor.extractLookupData(newReferenceData)).thenReturn(getDefaultSizes());

		SizesDelta delta = sizesDeltaExtractor.getDelta(currentReferenceData, newReferenceData);

		assertEquals(0, delta.getSizesAdded().size());
		assertEquals(0, delta.getSizesRemoved().size());
		assertEquals(0, delta.getSizesChanged().size());
	}

	@Test
	public void shouldGetAddedSizes() {

		when(lookupDataExtractor.extractLookupData(currentReferenceData)).thenReturn(getDefaultSizes());

		Map<SizeLookupKey, Size> addedSizes = new HashMap<>();
		addedSizes.put(key(RANGE_CODE_1_2, SIZE_DESCRIPTION_ID_PADDED_1_1_1_1), size_1_1_1(sizeDescription_1_1_1_1()));
		addedSizes.put(key(RANGE_CODE_2_1, SIZE_DESCRIPTION_ID_PADDED_1_1_1_1), size_1_1_1(sizeDescription_1_1_1_1()));

		Map<SizeLookupKey, Size> newSizes = getDefaultSizes();
		newSizes.putAll(addedSizes);

		when(lookupDataExtractor.extractLookupData(newReferenceData)).thenReturn(newSizes);

		SizesDelta delta = sizesDeltaExtractor.getDelta(currentReferenceData, newReferenceData);

		assertEquals(addedSizes, delta.getSizesAdded());
		assertEquals(0, delta.getSizesRemoved().size());
		assertEquals(0, delta.getSizesChanged().size());
	}

	@Test
	public void shouldGetRemovedSizes() {

		when(lookupDataExtractor.extractLookupData(currentReferenceData)).thenReturn(getDefaultSizes());

		Map<SizeLookupKey, Size> newSizes = getDefaultSizes();
		newSizes.remove(key(RANGE_CODE_1_1, SIZE_DESCRIPTION_ID_PADDED_1_1_2_1));
		newSizes.remove(key(RANGE_CODE_2_1, SIZE_DESCRIPTION_ID_PADDED_2_1_1_1));

		when(lookupDataExtractor.extractLookupData(newReferenceData)).thenReturn(newSizes);

		SizesDelta delta = sizesDeltaExtractor.getDelta(currentReferenceData, newReferenceData);

		Map<SizeLookupKey, Size> removedSizes = new HashMap<>();
		removedSizes.put(key(RANGE_CODE_1_1, SIZE_DESCRIPTION_ID_PADDED_1_1_2_1), size_1_1_2(sizeDescription_1_1_2_1()));
		removedSizes.put(key(RANGE_CODE_2_1, SIZE_DESCRIPTION_ID_PADDED_2_1_1_1), size_2_1_1(sizeDescription_2_1_1_1()));

		assertEquals(0, delta.getSizesAdded().size());
		assertEquals(removedSizes, delta.getSizesRemoved());
		assertEquals(0, delta.getSizesChanged().size());
	}

	@Test
	public void shouldGetChangedSizesForChangedPosition() {

		when(lookupDataExtractor.extractLookupData(currentReferenceData)).thenReturn(getDefaultSizes());

		Map<SizeLookupKey, Size> newSizes = getDefaultSizes();
		newSizes.get(key(RANGE_CODE_1_1, SIZE_DESCRIPTION_ID_PADDED_1_1_2_1)).setPosition(CHANGED_VALUE);
		newSizes.get(key(RANGE_CODE_2_1, SIZE_DESCRIPTION_ID_PADDED_2_1_1_1)).setPosition(CHANGED_VALUE);

		when(lookupDataExtractor.extractLookupData(newReferenceData)).thenReturn(newSizes);

		SizesDelta delta = sizesDeltaExtractor.getDelta(currentReferenceData, newReferenceData);

		Map<SizeLookupKey, Size> changedSizes = new HashMap<>();
		changedSizes.put(key(RANGE_CODE_1_1, SIZE_DESCRIPTION_ID_PADDED_1_1_2_1), newSizes.get(key(RANGE_CODE_1_1, SIZE_DESCRIPTION_ID_PADDED_1_1_2_1)));
		changedSizes.put(key(RANGE_CODE_2_1, SIZE_DESCRIPTION_ID_PADDED_2_1_1_1), newSizes.get(key(RANGE_CODE_2_1, SIZE_DESCRIPTION_ID_PADDED_2_1_1_1)));

		assertEquals(0, delta.getSizesAdded().size());
		assertEquals(0, delta.getSizesRemoved().size());
		assertEquals(changedSizes, delta.getSizesChanged());
	}

	@Test
	public void shouldGetChangedSizesForChangedDescription() {

		when(lookupDataExtractor.extractLookupData(currentReferenceData)).thenReturn(getDefaultSizes());

		Map<SizeLookupKey, Size> newSizes = getDefaultSizes();
		newSizes.get(key(RANGE_CODE_1_1, SIZE_DESCRIPTION_ID_PADDED_1_1_2_1)).getDescriptions().get(0).setDescription(CHANGED_VALUE);
		newSizes.get(key(RANGE_CODE_2_1, SIZE_DESCRIPTION_ID_PADDED_2_1_1_1)).getDescriptions().get(0).setDescription(CHANGED_VALUE);

		when(lookupDataExtractor.extractLookupData(newReferenceData)).thenReturn(newSizes);

		SizesDelta delta = sizesDeltaExtractor.getDelta(currentReferenceData, newReferenceData);

		Map<SizeLookupKey, Size> changedSizes = new HashMap<>();
		changedSizes.put(key(RANGE_CODE_1_1, SIZE_DESCRIPTION_ID_PADDED_1_1_2_1), newSizes.get(key(RANGE_CODE_1_1, SIZE_DESCRIPTION_ID_PADDED_1_1_2_1)));
		changedSizes.put(key(RANGE_CODE_2_1, SIZE_DESCRIPTION_ID_PADDED_2_1_1_1), newSizes.get(key(RANGE_CODE_2_1, SIZE_DESCRIPTION_ID_PADDED_2_1_1_1)));

		assertEquals(0, delta.getSizesAdded().size());
		assertEquals(0, delta.getSizesRemoved().size());
		assertEquals(changedSizes, delta.getSizesChanged());
	}

	private Map<SizeLookupKey, Size> getDefaultSizes() {
		Map<SizeLookupKey, Size> sizes = new HashMap<>();
		sizes.put(key(RANGE_CODE_1_1, SIZE_DESCRIPTION_ID_PADDED_1_1_1_1), size_1_1_1(sizeDescription_1_1_1_1()));
		sizes.put(key(RANGE_CODE_1_1, SIZE_DESCRIPTION_ID_PADDED_1_1_2_1), size_1_1_2(sizeDescription_1_1_2_1()));
		sizes.put(key(RANGE_CODE_1_2, SIZE_DESCRIPTION_ID_PADDED_1_2_1_1), size_1_2_1(sizeDescription_1_2_1_1()));
		sizes.put(key(RANGE_CODE_2_1, SIZE_DESCRIPTION_ID_PADDED_2_1_1_1), size_2_1_1(sizeDescription_2_1_1_1()));
		return sizes;
	}

	private SizeLookupKey key(String rangeCode, String sizeDescId) {
		return new SizeLookupKey(rangeCode, sizeDescId);
	}

}