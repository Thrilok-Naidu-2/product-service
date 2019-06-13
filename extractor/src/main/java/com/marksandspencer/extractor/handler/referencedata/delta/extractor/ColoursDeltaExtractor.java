package com.marksandspencer.extractor.handler.referencedata.delta.extractor;

import com.marksandspencer.extractor.domain.persistence.referencedata.Colour;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.domain.referencedata.delta.ColoursDelta;
import com.marksandspencer.extractor.domain.referencedata.delta.DeltaWithStats;
import com.marksandspencer.extractor.handler.referencedata.lookup.extractor.ColoursLookupDataExtractor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

import static com.marksandspencer.extractor.handler.referencedata.delta.extractor.DeltaExtractorUtils.changedItems;
import static com.marksandspencer.extractor.handler.referencedata.delta.extractor.DeltaExtractorUtils.itemsNotInOther;

@Component
public class ColoursDeltaExtractor implements DeltaExtractor<ColoursDelta, ColourGroup> {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private final ColoursLookupDataExtractor lookupDataExtractor;

	public ColoursDeltaExtractor(final ColoursLookupDataExtractor lookupDataExtractor) {
		this.lookupDataExtractor = lookupDataExtractor;
	}

	@Override
	public ColoursDelta getDelta(final List<? extends ColourGroup> currentReferenceData, final List<? extends ColourGroup> newReferenceData) {

		Map<String, Colour> currentColours = lookupDataExtractor.extractLookupData(currentReferenceData);

		Map<String, Colour> newColours = lookupDataExtractor.extractLookupData(newReferenceData);

		return extractDelta(currentColours, newColours);
	}

	@Override
	public DeltaWithStats<ColoursDelta> getDeltaWithStats(final List<? extends ColourGroup> currentReferenceData, final List<? extends ColourGroup> newReferenceData) {
		Map<String, Colour> currentColours = lookupDataExtractor.extractLookupData(currentReferenceData);

		Map<String, Colour> newColours = lookupDataExtractor.extractLookupData(newReferenceData);

		ColoursDelta delta = extractDelta(currentColours, newColours);

		int totalChangeCount = delta.getColoursAdded().size() + delta.getColoursRemoved().size() + delta.getColoursChanged().size();

		return new DeltaWithStats<>(currentColours.size(), newColours.size(), totalChangeCount, delta);
	}

	private ColoursDelta extractDelta(Map<String, Colour> currentColours, Map<String, Colour> newColours) {

		Map<String, Colour> added = extractAddedColours(currentColours, newColours);

		Map<String, Colour> removed = extractRemovedColours(currentColours, newColours);

		Map<String, Colour> changed = extractChangedColours(currentColours, newColours);

		ColoursDelta delta = new ColoursDelta(added, removed, changed);

		logger.info("Colours delta: " + delta);

		return delta;
	}

	private Map<String, Colour> extractAddedColours(final Map<String, Colour> currentColours, final Map<String, Colour> newColours) {
		return itemsNotInOther(newColours, currentColours);
	}

	private Map<String, Colour> extractRemovedColours(final Map<String, Colour> currentColours, final Map<String, Colour> newColours) {
		return itemsNotInOther(currentColours, newColours);
	}

	private Map<String, Colour> extractChangedColours(final Map<String, Colour> currentColours, final Map<String, Colour> newColours) {
		return changedItems(currentColours, newColours);
	}

}
