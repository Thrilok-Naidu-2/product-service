package com.marksandspencer.extractor.handler.referencedata.delta.extractor;

import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategory;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeLookupKey;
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
public class SizesDeltaExtractor implements DeltaExtractor<SizesDelta, SizeCategory> {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private final SizesLookupDataExtractor lookupDataExtractor;

	public SizesDeltaExtractor(final SizesLookupDataExtractor lookupDataExtractor) {
		this.lookupDataExtractor = lookupDataExtractor;
	}

	public SizesDelta getDelta(final List<? extends SizeCategory> currentReferenceData, final List<? extends SizeCategory> newReferenceData) {

		Map<SizeLookupKey, Size> currentSizes = lookupDataExtractor.extractLookupData(currentReferenceData);

		Map<SizeLookupKey, Size> newSizes = lookupDataExtractor.extractLookupData(newReferenceData);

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
