package com.marksandspencer.extractor.handler.referencedata.delta.extractor;

import com.marksandspencer.extractor.domain.persistence.referencedata.Colour;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.domain.referencedata.delta.ColoursDelta;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static com.marksandspencer.extractor.handler.referencedata.delta.extractor.DeltaExtractorUtils.changedItems;
import static com.marksandspencer.extractor.handler.referencedata.delta.extractor.DeltaExtractorUtils.itemsNotInOther;
import static com.marksandspencer.extractor.handler.referencedata.delta.extractor.DeltaExtractorUtils.listOf;
import static java.util.stream.Collectors.toMap;

@Component
public class ColoursDeltaExtractor {

	public ColoursDelta getDelta(final List<ColourGroup> currentReferenceData, final List<ColourGroup> newReferenceData) {

		Map<String, Colour> currentColours = getAllColours(currentReferenceData);

		Map<String, Colour> newColours = getAllColours(newReferenceData);

		Map<String, Colour> added = extractAddedColours(currentColours, newColours);

		Map<String, Colour> removed = extractRemovedColours(currentColours, newColours);

		Map<String, Colour> changed = extractChangedColours(currentColours, newColours);

		return new ColoursDelta(added, removed, changed);
	}

	private Map<String, Colour> getAllColours(List<ColourGroup> referenceData) {
		return referenceData.stream().flatMap(cg -> listOf(cg.getColours()).stream()).collect(toMap(Colour::getCode, Function.identity()));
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
