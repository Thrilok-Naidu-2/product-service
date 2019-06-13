package com.marksandspencer.extractor.handler.referencedata.delta.processor;

import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategory;
import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import com.marksandspencer.extractor.handler.referencedata.delta.extractor.SizesDeltaExtractor;
import com.marksandspencer.extractor.handler.referencedata.event.AbstractReferenceDataDeltasEventHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static com.marksandspencer.extractor.factory.ReferenceDataDeltaFactory.getDefaultSizes;
import static java.util.Collections.emptyMap;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public abstract class SizesDeltaProcessorTest<T extends SizeCategory> {

	private List<T> currentReferenceData;

	private List<T> newReferenceData;

	private SizesDeltaExtractor<T> sizesDeltaExtractor;

	private AbstractReferenceDataDeltasEventHandler sizeDeltasEventHandler;

	private AbstractSizesDeltaProcessor<T> sizesDeltaUpdater;

	protected abstract List<T> getCurrentReferenceData();

	protected abstract List<T> getNewReferenceData();

	protected abstract SizesDeltaExtractor<T> getSizesDeltaExtractor();

	protected abstract AbstractReferenceDataDeltasEventHandler getSizeDeltasEventHandler();

	protected abstract AbstractSizesDeltaProcessor<T> getSizesDeltaUpdater();

	@BeforeEach
	public void update() {

		currentReferenceData = getCurrentReferenceData();
		newReferenceData = getNewReferenceData();
		sizesDeltaExtractor = getSizesDeltaExtractor();
		sizeDeltasEventHandler = getSizeDeltasEventHandler();
		sizesDeltaUpdater = getSizesDeltaUpdater();
	}

	@Test
	public void shouldProcessProductSizeReferenceDataDeltaEvent() {
		shouldProcessProductSizeReferenceDataDeltaEventForAddedSizeDelta();
		shouldProcessProductSizeReferenceDataDeltaEventForRemovedSizeDelta();
		shouldProcessProductSizeReferenceDataDeltaEventForChangedSizeDelta();
		shouldNotProcessProductSizeReferenceDataDeltaEventForNoSizeDelta();
	}

	private void shouldProcessProductSizeReferenceDataDeltaEventForAddedSizeDelta() {

		SizesDelta addedSizeDelta = new SizesDelta(getDefaultSizes(), emptyMap(), emptyMap());

		when(sizesDeltaExtractor.getDelta(currentReferenceData, newReferenceData)).thenReturn(addedSizeDelta);
		sizesDeltaUpdater.processDelta(currentReferenceData, newReferenceData);

		verify(sizeDeltasEventHandler, times(1)).process(addedSizeDelta);
	}

	private void shouldProcessProductSizeReferenceDataDeltaEventForRemovedSizeDelta() {

		SizesDelta removedSizeDelta = new SizesDelta(emptyMap(), getDefaultSizes(), emptyMap());

		when(sizesDeltaExtractor.getDelta(currentReferenceData, newReferenceData)).thenReturn(removedSizeDelta);
		sizesDeltaUpdater.processDelta(currentReferenceData, newReferenceData);

		verify(sizeDeltasEventHandler, times(1)).process(removedSizeDelta);
	}

	private void shouldProcessProductSizeReferenceDataDeltaEventForChangedSizeDelta() {

		SizesDelta changedSizeDelta = new SizesDelta(emptyMap(), emptyMap(), getDefaultSizes());

		when(sizesDeltaExtractor.getDelta(currentReferenceData, newReferenceData)).thenReturn(changedSizeDelta);
		sizesDeltaUpdater.processDelta(currentReferenceData, newReferenceData);

		verify(sizeDeltasEventHandler, times(1)).process(changedSizeDelta);
	}

	public void shouldNotProcessProductSizeReferenceDataDeltaEventForNoSizeDelta() {

		SizesDelta changedSizeDelta = new SizesDelta(emptyMap(), emptyMap(), emptyMap());

		when(sizesDeltaExtractor.getDelta(currentReferenceData, newReferenceData)).thenReturn(changedSizeDelta);
		sizesDeltaUpdater.processDelta(currentReferenceData, newReferenceData);

		verify(sizeDeltasEventHandler, times(0)).process(changedSizeDelta);
	}

}
