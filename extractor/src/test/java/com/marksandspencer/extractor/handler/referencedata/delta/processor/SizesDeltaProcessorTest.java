package com.marksandspencer.extractor.handler.referencedata.delta.processor;

import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategory;
import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import com.marksandspencer.extractor.handler.referencedata.delta.extractor.SizesDeltaExtractor;
import com.marksandspencer.extractor.handler.referencedata.event.AbstractReferenceDataDeltasEventHandler;
import com.marksandspencer.extractor.handler.referencedata.event.PrimarySizeDeltasEventHandler;
import com.marksandspencer.extractor.handler.referencedata.event.SecondarySizeDeltasEventHandler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.runners.MockitoJUnitRunner;

import java.util.List;

import static com.marksandspencer.extractor.factory.ReferenceDataDeltaFactory.getDefaultSizes;
import static java.util.Collections.emptyMap;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class SizesDeltaProcessorTest {

	@Mock
	private List<SizeCategory> currentReferenceData;

	@Mock
	private List<SizeCategory> newReferenceData;

	@Mock
	private SizesDeltaExtractor deltaExtractor;

	@Mock
	private PrimarySizeDeltasEventHandler primarySizeDeltasEventHandler;

	@InjectMocks
	private PrimarySizesDeltaProcessor primarySizesDeltaUpdater;

	@Mock
	private SecondarySizeDeltasEventHandler secondarySizeDeltasEventHandler;

	@InjectMocks
	private SecondarySizesDeltaProcessor secondarySizesDeltaUpdater;

	private AbstractReferenceDataDeltasEventHandler sizeDeltasEventHandler;

	private AbstractSizesDeltaProcessor sizesDeltaUpdater;

	@Test
	public void shouldProcessProductPrimarySizeReferenceDataDeltaEvent() {
		sizeDeltasEventHandler = primarySizeDeltasEventHandler;
		sizesDeltaUpdater = primarySizesDeltaUpdater;

		shouldProcessProductSizeReferenceDataDeltaEventForAddedSizeDelta();
		shouldProcessProductSizeReferenceDataDeltaEventForRemovedSizeDelta();
		shouldProcessProductSizeReferenceDataDeltaEventForChangedSizeDelta();
		shouldNotProcessProductSizeReferenceDataDeltaEventForNoSizeDelta();
	}

	@Test
	public void shouldProcessProductSecondarySizeReferenceDataDeltaEvent() {
		sizeDeltasEventHandler = secondarySizeDeltasEventHandler;
		sizesDeltaUpdater = secondarySizesDeltaUpdater;

		shouldProcessProductSizeReferenceDataDeltaEventForAddedSizeDelta();
		shouldProcessProductSizeReferenceDataDeltaEventForRemovedSizeDelta();
		shouldProcessProductSizeReferenceDataDeltaEventForChangedSizeDelta();
		shouldNotProcessProductSizeReferenceDataDeltaEventForNoSizeDelta();
	}

	private void shouldProcessProductSizeReferenceDataDeltaEventForAddedSizeDelta() {

		SizesDelta addedSizeDelta = new SizesDelta(getDefaultSizes(), emptyMap(), emptyMap());

		when(deltaExtractor.getDelta(currentReferenceData, newReferenceData)).thenReturn(addedSizeDelta);
		sizesDeltaUpdater.processDelta(currentReferenceData, newReferenceData);

		verify(sizeDeltasEventHandler, times(1)).process(addedSizeDelta);
	}

	private void shouldProcessProductSizeReferenceDataDeltaEventForRemovedSizeDelta() {

		SizesDelta removedSizeDelta = new SizesDelta(emptyMap(), getDefaultSizes(), emptyMap());

		when(deltaExtractor.getDelta(currentReferenceData, newReferenceData)).thenReturn(removedSizeDelta);
		sizesDeltaUpdater.processDelta(currentReferenceData, newReferenceData);

		verify(sizeDeltasEventHandler, times(1)).process(removedSizeDelta);
	}

	private void shouldProcessProductSizeReferenceDataDeltaEventForChangedSizeDelta() {

		SizesDelta changedSizeDelta = new SizesDelta(emptyMap(), emptyMap(), getDefaultSizes());

		when(deltaExtractor.getDelta(currentReferenceData, newReferenceData)).thenReturn(changedSizeDelta);
		sizesDeltaUpdater.processDelta(currentReferenceData, newReferenceData);

		verify(sizeDeltasEventHandler, times(1)).process(changedSizeDelta);
	}

	public void shouldNotProcessProductSizeReferenceDataDeltaEventForNoSizeDelta() {

		SizesDelta changedPrimarySizeDelta = new SizesDelta(emptyMap(), emptyMap(), emptyMap());

		when(deltaExtractor.getDelta(currentReferenceData, newReferenceData)).thenReturn(changedPrimarySizeDelta);
		sizesDeltaUpdater.processDelta(currentReferenceData, newReferenceData);

		verify(sizeDeltasEventHandler, times(0)).process(changedPrimarySizeDelta);
	}
}
