package com.marksandspencer.extractor.handler.referencedata.delta.processor;

import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.domain.referencedata.delta.ColoursDelta;
import com.marksandspencer.extractor.handler.referencedata.delta.extractor.ColoursDeltaExtractor;
import com.marksandspencer.extractor.handler.referencedata.event.ColourDeltasEventHandler;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static com.marksandspencer.extractor.factory.ReferenceDataDeltaFactory.getDefaultColours;
import static java.util.Collections.emptyMap;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ColoursDeltaProcessorTest {

	@Mock
	private List<ColourGroup> currentReferenceData;

	@Mock
	private List<ColourGroup> newReferenceData;

	@Mock
	private ColoursDeltaExtractor deltaExtractor;

	@Mock
	private ColourDeltasEventHandler colourDeltasEventHandler;

	@InjectMocks
	private ColoursDeltaProcessor coloursDeltaProcessor;

	@Test
	public void shouldProcessReferenceDataDeltaEventForAddedColourDelta() {

		ColoursDelta addedColourDelta = new ColoursDelta(getDefaultColours(), emptyMap(), emptyMap());

		when(deltaExtractor.getDelta(currentReferenceData, newReferenceData)).thenReturn(addedColourDelta);
		coloursDeltaProcessor.processDelta(currentReferenceData, newReferenceData);

		verify(colourDeltasEventHandler, times(1)).process(addedColourDelta);
	}

	@Test
	public void shouldProcessReferenceDataDeltaEventForRemovedColourDelta() {

		ColoursDelta removedColourDelta = new ColoursDelta(emptyMap(), getDefaultColours(), emptyMap());

		when(deltaExtractor.getDelta(currentReferenceData, newReferenceData)).thenReturn(removedColourDelta);
		coloursDeltaProcessor.processDelta(currentReferenceData, newReferenceData);

		verify(colourDeltasEventHandler, times(1)).process(removedColourDelta);
	}

	@Test
	public void shouldProcessReferenceDataDeltaEventForChangedColourDelta() {

		ColoursDelta changedColourDelta = new ColoursDelta(emptyMap(), emptyMap(), getDefaultColours());

		when(deltaExtractor.getDelta(currentReferenceData, newReferenceData)).thenReturn(changedColourDelta);
		coloursDeltaProcessor.processDelta(currentReferenceData, newReferenceData);

		verify(colourDeltasEventHandler, times(1)).process(changedColourDelta);
	}

	@Test
	public void shouldNotProcessReferenceDataDeltaEventForNoColourDelta() {

		ColoursDelta changedColourDelta = new ColoursDelta(emptyMap(), emptyMap(), emptyMap());

		when(deltaExtractor.getDelta(currentReferenceData, newReferenceData)).thenReturn(changedColourDelta);
		coloursDeltaProcessor.processDelta(currentReferenceData, newReferenceData);

		verify(colourDeltasEventHandler, times(0)).process(changedColourDelta);
	}
}
