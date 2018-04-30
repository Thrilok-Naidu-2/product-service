package com.marksandspencer.extractor.handler.referencedata.lookup.extractor;

import com.marksandspencer.extractor.domain.persistence.referencedata.Colour;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import org.junit.Test;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.marksandspencer.extractor.domain.ColourFactoryConstants.COLOUR_GROUP_CODE_2;
import static com.marksandspencer.extractor.domain.persistence.referencedata.ColourFactory.colour_1_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.ColourFactory.colour_1_2;
import static com.marksandspencer.extractor.domain.persistence.referencedata.ColourFactory.getDefaultColourGroups;
import static com.marksandspencer.extractor.domain.persistence.referencedata.ColourFactory.getDefaultColoursForAllGroups;
import static org.junit.Assert.assertEquals;

public class ColoursLookupDataExtractorTest {

	private ColoursLookupDataExtractor lookupDataExtractor = new ColoursLookupDataExtractor();

	@Test
	public void extractColours() {

		List<ColourGroup> defaultColourGroups = getDefaultColourGroups();

		Map<String, Colour> extractedColours = lookupDataExtractor.extractLookupData(defaultColourGroups);

		Collection<Colour> defaultColours = getDefaultColoursForAllGroups();

		Map<String, Colour> expectedExtractedColours = new HashMap<>();
		for (Colour colour : defaultColours) {
			expectedExtractedColours.put(colour.getCode(), colour);
		}

		assertEquals(expectedExtractedColours, extractedColours);
	}

	@Test
	public void extractColoursWhenGroupHasNoColour() {

		List<ColourGroup> defaultColourGroups = getDefaultColourGroups();
		defaultColourGroups.stream().filter(cg -> cg.getGroupCode().equals(COLOUR_GROUP_CODE_2)).findFirst().get().setColours(null);

		Map<String, Colour> extractedColours = lookupDataExtractor.extractLookupData(defaultColourGroups);

		Map<String, Colour> expectedExtractedColours = new HashMap<>();
		expectedExtractedColours.put(colour_1_1().getCode(), colour_1_1());
		expectedExtractedColours.put(colour_1_2().getCode(), colour_1_2());

		assertEquals(expectedExtractedColours, extractedColours);
	}

}