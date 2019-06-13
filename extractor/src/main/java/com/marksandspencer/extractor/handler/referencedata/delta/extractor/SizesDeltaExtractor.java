package com.marksandspencer.extractor.handler.referencedata.delta.extractor;

import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategory;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeLookupKey;
import com.marksandspencer.extractor.domain.referencedata.delta.DeltaWithStats;
import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import com.marksandspencer.extractor.handler.referencedata.lookup.extractor.SizesLookupDataExtractor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;

import static com.marksandspencer.extractor.handler.referencedata.delta.extractor.DeltaExtractorUtils.changedItems;
import static com.marksandspencer.extractor.handler.referencedata.delta.extractor.DeltaExtractorUtils.itemsNotInOther;

public class SizesDeltaExtractor<T extends SizeCategory> implements DeltaExtractor<SizesDelta, T> {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private final SizesLookupDataExtractor lookupDataExtractor;

	SizesDeltaExtractor(final SizesLookupDataExtractor lookupDataExtractor) {
		this.lookupDataExtractor = lookupDataExtractor;
	}

	public SizesDelta getDelta(final List<? extends T> currentReferenceData, final List<? extends T> newReferenceData) {

		Map<SizeLookupKey, Size> currentSizes = lookupDataExtractor.extractLookupData(currentReferenceData);

		Map<SizeLookupKey, Size> newSizes = lookupDataExtractor.extractLookupData(newReferenceData);

		return extractDelta(currentSizes, newSizes);
	}

	@Override
	public DeltaWithStats<SizesDelta> getDeltaWithStats(final List<? extends T> currentReferenceData, final List<? extends T> newReferenceData) {
		Map<SizeLookupKey, Size> currentSizes = lookupDataExtractor.extractLookupData(currentReferenceData);

		Map<SizeLookupKey, Size> newSizes = lookupDataExtractor.extractLookupData(newReferenceData);

		SizesDelta delta = extractDelta(currentSizes, newSizes);

		int totalChangeCount = delta.getSizesAdded().size() + delta.getSizesRemoved().size() + delta.getSizesChanged().size();

		return new DeltaWithStats<>(currentSizes.size(), newSizes.size(), totalChangeCount, delta);
	}

	private SizesDelta extractDelta(final Map<SizeLookupKey, Size> currentSizes, final Map<SizeLookupKey, Size> newSizes) {

		Map<SizeLookupKey, Size> added = extractAddedSizes(currentSizes, newSizes);

		Map<SizeLookupKey, Size> removed = extractRemovedSizes(currentSizes, newSizes);

		Map<SizeLookupKey, Size> changed = extractChangedSizes(currentSizes, newSizes);

		SizesDelta delta = new SizesDelta(added, removed, changed);

		logger.info("Sizes delta: " + delta);

		return delta;
	}

	private Map<SizeLookupKey, Size> extractAddedSizes(final Map<SizeLookupKey, Size> currentSizes, final Map<SizeLookupKey, Size> newSizes) {
		return itemsNotInOther(newSizes, currentSizes);
	}

	private Map<SizeLookupKey, Size> extractRemovedSizes(final Map<SizeLookupKey, Size> currentSizes, final Map<SizeLookupKey, Size> newSizes) {
		return itemsNotInOther(currentSizes, newSizes);
	}

	private Map<SizeLookupKey, Size> extractChangedSizes(final Map<SizeLookupKey, Size> currentSizes, final Map<SizeLookupKey, Size> newSizes) {
		return changedItems(currentSizes, newSizes);
	}

}
