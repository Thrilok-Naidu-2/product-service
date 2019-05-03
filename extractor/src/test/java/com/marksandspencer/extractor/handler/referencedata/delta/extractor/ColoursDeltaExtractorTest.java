package com.marksandspencer.extractor.handler.referencedata.delta.extractor;

import com.marksandspencer.extractor.domain.persistence.referencedata.Colour;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.domain.referencedata.delta.ColoursDelta;
import com.marksandspencer.extractor.handler.referencedata.lookup.extractor.ColoursLookupDataExtractor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.marksandspencer.extractor.domain.persistence.referencedata.ColourFactory.colour_1_1;
import static com.marksandspencer.extractor.domain.persistence.referencedata.ColourFactory.colour_1_2;
import static com.marksandspencer.extractor.domain.persistence.referencedata.ColourFactory.colour_2_1;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class ColoursDeltaExtractorTest {

	private static final String CHANGED_DESCRIPTION = "CHANGED_DESCRIPTION";

	@Mock
	private List<ColourGroup> currentReferenceData;

	@Mock
	private List<ColourGroup> newReferenceData;

	@Mock
	private ColoursLookupDataExtractor lookupDataExtractor;

	@InjectMocks
	private ColoursDeltaExtractor coloursDeltaExtractor;

	@Test
	public void shouldGetNoDeltaForSameColours() {

		when(lookupDataExtractor.extractLookupData(currentReferenceData)).thenReturn(getDefaultColours());

		when(lookupDataExtractor.extractLookupData(newReferenceData)).thenReturn(getDefaultColours());

		ColoursDelta delta = coloursDeltaExtractor.getDelta(currentReferenceData, newReferenceData);

		assertEquals(0, delta.getColoursAdded().size());
		assertEquals(0, delta.getColoursRemoved().size());
		assertEquals(0, delta.getColoursChanged().size());
	}

	@Test
	public void shouldGetAddedColours() {

		when(lookupDataExtractor.extractLookupData(currentReferenceData)).thenReturn(getDefaultColours());

		Colour newColour1 = createNewColour(1);
		Colour newColour2 = createNewColour(2);

		Map<String, Colour> addedColours = new HashMap<>();
		addedColours.put(newColour1.getCode(), newColour1);
		addedColours.put(newColour2.getCode(), newColour2);

		Map<String, Colour> newColours = getDefaultColours();
		newColours.putAll(addedColours);

		when(lookupDataExtractor.extractLookupData(newReferenceData)).thenReturn(newColours);

		ColoursDelta delta = coloursDeltaExtractor.getDelta(currentReferenceData, newReferenceData);

		assertEquals(addedColours, delta.getColoursAdded());
		assertEquals(0, delta.getColoursRemoved().size());
		assertEquals(0, delta.getColoursChanged().size());
	}

	@Test
	public void shouldGetRemovedColours() {

		when(lookupDataExtractor.extractLookupData(currentReferenceData)).thenReturn(getDefaultColours());

		Map<String, Colour> newColours = getDefaultColours();
		newColours.remove(colour_1_1().getCode());
		newColours.remove(colour_1_2().getCode());

		when(lookupDataExtractor.extractLookupData(newReferenceData)).thenReturn(newColours);

		ColoursDelta delta = coloursDeltaExtractor.getDelta(currentReferenceData, newReferenceData);

		Map<String, Colour> removedColours = new HashMap<>();
		removedColours.put(colour_1_1().getCode(), colour_1_1());
		removedColours.put(colour_1_2().getCode(), colour_1_2());

		assertEquals(0, delta.getColoursAdded().size());
		assertEquals(removedColours, delta.getColoursRemoved());
		assertEquals(0, delta.getColoursChanged().size());
	}

	@Test
	public void shouldGetChangedColoursForChangedDescription() {

		when(lookupDataExtractor.extractLookupData(currentReferenceData)).thenReturn(getDefaultColours());

		Map<String, Colour> newColours = getDefaultColours();
		newColours.get(colour_1_1().getCode()).getDescriptions().get(0).setDescription(CHANGED_DESCRIPTION);
		newColours.get(colour_2_1().getCode()).getDescriptions().get(0).setDescription(CHANGED_DESCRIPTION);

		when(lookupDataExtractor.extractLookupData(newReferenceData)).thenReturn(newColours);

		ColoursDelta delta = coloursDeltaExtractor.getDelta(currentReferenceData, newReferenceData);

		Map<String, Colour> changedColours = new HashMap<>();
		changedColours.put(colour_1_1().getCode(), newColours.get(colour_1_1().getCode()));
		changedColours.put(colour_2_1().getCode(), newColours.get(colour_2_1().getCode()));

		assertEquals(0, delta.getColoursAdded().size());
		assertEquals(0, delta.getColoursRemoved().size());
		assertEquals(changedColours, delta.getColoursChanged());
	}

	private Map<String, Colour> getDefaultColours() {
		Map<String, Colour> colours = new HashMap<>();
		colours.put(colour_1_1().getCode(), colour_1_1());
		colours.put(colour_1_2().getCode(), colour_1_2());
		colours.put(colour_2_1().getCode(), colour_2_1());
		return colours;
	}

	private Colour createNewColour(int index) {
		Colour newColour = colour_1_1();
		newColour.setCode(newColour.getCode() + append(index));
		newColour.getDescriptions().forEach(desc -> {
			desc.setDescription(desc.getDescription() + append(index));
			desc.setId(desc.getId() + append(index));
		});
		return newColour;
	}

	private String append(int index) {
		return "_" + index;
	}

}