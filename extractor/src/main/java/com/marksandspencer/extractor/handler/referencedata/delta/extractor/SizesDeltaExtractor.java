package com.marksandspencer.extractor.handler.referencedata.delta.extractor;

import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCacheKey;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategory;
import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import com.marksandspencer.extractor.handler.referencedata.lookup.extractor.SizesLookupDataExtractor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

import static com.marksandspencer.extractor.handler.referencedata.delta.extractor.DeltaExtractorUtils.changedItems;
import static com.marksandspencer.extractor.handler.referencedata.delta.extractor.DeltaExtractorUtils.itemsNotInOther;

@Component
public class SizesDeltaExtractor {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private final SizesLookupDataExtractor lookupDataExtractor;

	public SizesDeltaExtractor(final SizesLookupDataExtractor lookupDataExtractor) {
		this.lookupDataExtractor = lookupDataExtractor;
	}

	public <T extends SizeCategory> SizesDelta getDelta(final List<T> currentReferenceData, final List<T> newReferenceData) {

		Map<SizeCacheKey, Size> currentSizes = lookupDataExtractor.extractLookupData(currentReferenceData);

		Map<SizeCacheKey, Size> newSizes = lookupDataExtractor.extractLookupData(newReferenceData);

		Map<SizeCacheKey, Size> added = extractAddedSizes(currentSizes, newSizes);

		Map<SizeCacheKey, Size> removed = extractRemovedSizes(currentSizes, newSizes);

		Map<SizeCacheKey, Size> changed = extractChangedSizes(currentSizes, newSizes);

		SizesDelta delta = new SizesDelta(added, removed, changed);

		logger.info("Sizes delta: " + delta);

		return delta;
	}

	private Map<SizeCacheKey, Size> extractAddedSizes(final Map<SizeCacheKey, Size> currentSizes, final Map<SizeCacheKey, Size> newSizes) {
		return itemsNotInOther(newSizes, currentSizes);
	}

	private Map<SizeCacheKey, Size> extractRemovedSizes(final Map<SizeCacheKey, Size> currentSizes, final Map<SizeCacheKey, Size> newSizes) {
		return itemsNotInOther(currentSizes, newSizes);
	}

	private Map<SizeCacheKey, Size> extractChangedSizes(final Map<SizeCacheKey, Size> currentSizes, final Map<SizeCacheKey, Size> newSizes) {
		return changedItems(currentSizes, newSizes);
	}

}
