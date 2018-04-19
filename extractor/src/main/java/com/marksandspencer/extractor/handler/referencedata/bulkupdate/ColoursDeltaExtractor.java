package com.marksandspencer.extractor.handler.referencedata.bulkupdate;

import com.marksandspencer.extractor.domain.persistence.referencedata.Colour;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;

import static java.util.stream.Collectors.toMap;
import static java.util.stream.Collectors.toSet;

@Component
public class ColoursDeltaExtractor {

	public ColoursDelta getDelta(final List<ColourGroup> currentReferenceData, final List<ColourGroup> newReferenceData) {

		Map<String, Colour> currentColours = getAllColours(currentReferenceData);

		Map<String, Colour> newColours = getAllColours(newReferenceData);

		Set<Colour> added = extractAddedColours(currentColours, newColours);

		Set<Colour> removed = extractRemovedColours(currentColours, newColours);

		Set<Colour> changed = extractChangedColours(currentColours, newColours);

		return new ColoursDelta(added, removed, changed);
	}

	private Map<String, Colour> getAllColours(List<ColourGroup> referenceData) {
		return referenceData.stream().flatMap(cg -> cg.getColours().stream()).collect(toMap(Colour::getCode, Function.identity()));
	}

	private Set<Colour> extractAddedColours(final Map<String, Colour> currentColours, final Map<String, Colour> newColours) {
		return itemsNotInOther(newColours, currentColours);
	}

	private Set<Colour> extractRemovedColours(final Map<String, Colour> currentColours, final Map<String, Colour> newColours) {
		return itemsNotInOther(currentColours, newColours);
	}

	private Set<Colour> extractChangedColours(final Map<String, Colour> currentColours, final Map<String, Colour> newColours) {
		Set<String> newKeys = newColours.keySet();
		Set<String> remainedKeys = currentColours.keySet().stream().filter(newKeys::contains).collect(toSet());
		return remainedKeys.stream().filter(key -> !equals(currentColours.get(key), newColours.get(key))).map(newColours::get).collect(toSet());
	}

	private <T> Set<T> itemsNotInOther(final Map<String, T> thisItems, final Map<String, T> otherItems) {
		Set<String> otherKeys = otherItems.keySet();
		return thisItems.keySet().stream().filter(not(otherKeys::contains)).map(thisItems::get).collect(toSet());
	}

	private <T> Predicate<T> not(Predicate<T> t) {
		return t.negate();
	}

	private boolean equals(Colour thisColour, Colour otherColour) {
		return (thisColour == null && thisColour == null) || (thisColour != null && thisColour.equals(otherColour));
	}

}
