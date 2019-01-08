package com.marksandspencer.extractor.handler.referencedata.delta;

import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.domain.referencedata.delta.ColoursDelta;
import com.marksandspencer.extractor.handler.referencedata.delta.extractor.ColoursDeltaExtractor;
import com.marksandspencer.extractor.handler.referencedata.event.ColourDeltasEventHandler;
import com.marksandspencer.extractor.repository.ProductRepository;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.util.List;

import static com.marksandspencer.extractor.factory.ReferenceDataDeltaFactory.getDefaultColours;
import static java.util.Collections.emptyMap;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ColoursDeltaUpdaterTest {

	@Mock
	private List<ColourGroup> currentReferenceData;

	@Mock
	private List<ColourGroup> newReferenceData;

	@Mock
	private ColoursDeltaExtractor deltaExtractor;

	@Mock
	private ProductRepository productRepository;

	@Mock
	private ColourDeltasEventHandler colourDeltasEventHandler;

	@InjectMocks
	private ColoursDeltaUpdater coloursDeltaUpdater;

	@Test
	public void shouldUpdateProductColourDeltaAndProcessReferenceDataDeltaEventForAddedColourDelta() {

		ColoursDelta addedColourDelta = new ColoursDelta(getDefaultColours(), emptyMap(), emptyMap());

		when(deltaExtractor.getDelta(currentReferenceData, newReferenceData)).thenReturn(addedColourDelta);
		coloursDeltaUpdater.updateDelta(currentReferenceData, newReferenceData);

		verify(productRepository, times(1)).updateProductColours(addedColourDelta);
		verify(colourDeltasEventHandler, times(1)).process(addedColourDelta);
	}

	@Test
	public void shouldUpdateProductColourDeltaAndProcessReferenceDataDeltaEventForRemovedColourDelta() {

		ColoursDelta removedColourDelta = new ColoursDelta(emptyMap(), getDefaultColours(), emptyMap());

		when(deltaExtractor.getDelta(currentReferenceData, newReferenceData)).thenReturn(removedColourDelta);
		coloursDeltaUpdater.updateDelta(currentReferenceData, newReferenceData);

		verify(productRepository, times(1)).updateProductColours(removedColourDelta);
		verify(colourDeltasEventHandler, times(1)).process(removedColourDelta);
	}

	@Test
	public void shouldInvokeProductColourDeltaAndProcessReferenceDataDeltaEventForChangedColourDelta() {

		ColoursDelta changedColourDelta = new ColoursDelta(emptyMap(), emptyMap(), getDefaultColours());

		when(deltaExtractor.getDelta(currentReferenceData, newReferenceData)).thenReturn(changedColourDelta);
		coloursDeltaUpdater.updateDelta(currentReferenceData, newReferenceData);

		verify(productRepository, times(1)).updateProductColours(changedColourDelta);
		verify(colourDeltasEventHandler, times(1)).process(changedColourDelta);
	}

	@Test
	public void shouldNotProcessReferenceDataDeltaEventForNoColourDelta() {

		ColoursDelta changedColourDelta = new ColoursDelta(emptyMap(), emptyMap(), emptyMap());

		when(deltaExtractor.getDelta(currentReferenceData, newReferenceData)).thenReturn(changedColourDelta);
		coloursDeltaUpdater.updateDelta(currentReferenceData, newReferenceData);

		verify(colourDeltasEventHandler, times(0)).process(changedColourDelta);
	}
}
