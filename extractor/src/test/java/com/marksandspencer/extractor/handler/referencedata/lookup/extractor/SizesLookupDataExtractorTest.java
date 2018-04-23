package com.marksandspencer.extractor.handler.referencedata.lookup.extractor;

import com.marksandspencer.extractor.domain.persistence.referencedata.ReferenceDataType;
import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCacheKey;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategory;
import org.junit.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.marksandspencer.extractor.domain.SizeFactoryConstants.RANGE_CODE_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.RANGE_CODE_1_2;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.RANGE_CODE_2_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_ID_PADDED_1_1_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_ID_PADDED_1_1_2_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_ID_PADDED_1_2_1_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_ID_PADDED_2_1_1_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.getDefaultSizes;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.sizeDescription_1_1_1_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.sizeDescription_1_1_2_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.sizeDescription_1_2_1_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.sizeDescription_2_1_1_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.size_1_1_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.size_1_1_2;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.size_1_2_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.size_2_1_1;
import static org.junit.Assert.assertEquals;

public class SizesLookupDataExtractorTest {

	private SizesLookupDataExtractor lookupDataExtractor = new SizesLookupDataExtractor();

	@Test
	public void extractPrimarySizes() {

		List<SizeCategory> defaultSizes = getDefaultSizes(ReferenceDataType.PRIMARY_SIZE);

		Map<SizeCacheKey, Size> extractedSizes = lookupDataExtractor.extractLookupData(defaultSizes);

		Map<SizeCacheKey, Size> expectedExtractedSizes = getExpectedExtractedDefaultSizes();

		assertEquals(expectedExtractedSizes, extractedSizes);
	}

	private Map<SizeCacheKey, Size> getExpectedExtractedDefaultSizes() {
		Map<SizeCacheKey, Size> lookupSizes = new HashMap<>();
		lookupSizes.put(key(RANGE_CODE_1_1, SIZE_ID_PADDED_1_1_1_1), size_1_1_1(sizeDescription_1_1_1_1()));
		lookupSizes.put(key(RANGE_CODE_1_1, SIZE_ID_PADDED_1_1_2_1), size_1_1_2(sizeDescription_1_1_2_1()));
		lookupSizes.put(key(RANGE_CODE_1_2, SIZE_ID_PADDED_1_2_1_1), size_1_2_1(sizeDescription_1_2_1_1()));
		lookupSizes.put(key(RANGE_CODE_2_1, SIZE_ID_PADDED_2_1_1_1), size_2_1_1(sizeDescription_2_1_1_1()));


		return lookupSizes;
	}

	private SizeCacheKey key(String rangeCode, String sizeDescId) {
		return new SizeCacheKey(rangeCode, sizeDescId);
	}

}