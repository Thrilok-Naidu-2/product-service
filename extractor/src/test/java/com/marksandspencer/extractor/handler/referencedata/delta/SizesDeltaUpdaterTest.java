package com.marksandspencer.extractor.handler.referencedata.delta;

import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategory;
import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import com.marksandspencer.extractor.handler.referencedata.delta.extractor.SizesDeltaExtractor;
import com.marksandspencer.extractor.handler.referencedata.event.AbstractReferenceDataDeltasEventHandler;
import com.marksandspencer.extractor.handler.referencedata.event.PrimarySizeDeltasEventHandler;
import com.marksandspencer.extractor.handler.referencedata.event.SecondarySizeDeltasEventHandler;
import com.marksandspencer.extractor.repository.ProductRepository;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.util.List;

import static com.marksandspencer.extractor.factory.ReferenceDataDeltaFactory.getDefaultSizes;
import static java.util.Collections.emptyMap;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class SizesDeltaUpdaterTest {

	@Mock
	private List<SizeCategory> currentReferenceData;

	@Mock
	private List<SizeCategory> newReferenceData;

	@Mock
	private SizesDeltaExtractor deltaExtractor;

	@Mock
	private ProductRepository productRepository;

	@Mock
	private PrimarySizeDeltasEventHandler primarySizeDeltasEventHandler;

	@InjectMocks
	private PrimarySizesDeltaUpdater primarySizesDeltaUpdater;

	@Mock
	private SecondarySizeDeltasEventHandler secondarySizeDeltasEventHandler;

	@InjectMocks
	private SecondarySizesDeltaUpdater secondarySizesDeltaUpdater;

	private AbstractReferenceDataDeltasEventHandler sizeDeltasEventHandler;

	private AbstractSizesDeltaUpdater sizesDeltaUpdater;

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
		sizesDeltaUpdater.updateDelta(currentReferenceData, newReferenceData);

		verify(sizeDeltasEventHandler, times(1)).process(addedSizeDelta);
	}

	private void shouldProcessProductSizeReferenceDataDeltaEventForRemovedSizeDelta() {

		SizesDelta removedSizeDelta = new SizesDelta(emptyMap(), getDefaultSizes(), emptyMap());

		when(deltaExtractor.getDelta(currentReferenceData, newReferenceData)).thenReturn(removedSizeDelta);
		sizesDeltaUpdater.updateDelta(currentReferenceData, newReferenceData);

		verify(sizeDeltasEventHandler, times(1)).process(removedSizeDelta);
	}

	private void shouldProcessProductSizeReferenceDataDeltaEventForChangedSizeDelta() {

		SizesDelta changedSizeDelta = new SizesDelta(emptyMap(), emptyMap(), getDefaultSizes());

		when(deltaExtractor.getDelta(currentReferenceData, newReferenceData)).thenReturn(changedSizeDelta);
		sizesDeltaUpdater.updateDelta(currentReferenceData, newReferenceData);

		verify(sizeDeltasEventHandler, times(1)).process(changedSizeDelta);
	}

	public void shouldNotProcessProductSizeReferenceDataDeltaEventForNoSizeDelta() {

		SizesDelta changedPrimarySizeDelta = new SizesDelta(emptyMap(), emptyMap(), emptyMap());

		when(deltaExtractor.getDelta(currentReferenceData, newReferenceData)).thenReturn(changedPrimarySizeDelta);
		sizesDeltaUpdater.updateDelta(currentReferenceData, newReferenceData);

		verify(sizeDeltasEventHandler, times(0)).process(changedPrimarySizeDelta);
	}
}
