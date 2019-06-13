package com.marksandspencer.extractor.handler.referencedata.delta.processor;

import com.marksandspencer.extractor.domain.persistence.referencedata.PrimarySizeCategory;
import com.marksandspencer.extractor.handler.referencedata.delta.extractor.PrimarySizesDeltaExtractor;
import com.marksandspencer.extractor.handler.referencedata.delta.extractor.SizesDeltaExtractor;
import com.marksandspencer.extractor.handler.referencedata.event.AbstractReferenceDataDeltasEventHandler;
import com.marksandspencer.extractor.handler.referencedata.event.PrimarySizeDeltasEventHandler;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

@ExtendWith(MockitoExtension.class)
public class PrimarySizesDeltaProcessorTest extends SizesDeltaProcessorTest<PrimarySizeCategory> {

	@Mock
	private List<PrimarySizeCategory> currentReferenceData;

	@Mock
	private List<PrimarySizeCategory> newReferenceData;

	@Mock
	private PrimarySizesDeltaExtractor sizesDeltaExtractor;

	@Mock
	private PrimarySizeDeltasEventHandler sizeDeltasEventHandler;

	@InjectMocks
	private PrimarySizesDeltaProcessor sizesDeltaUpdater;


	@Override
	protected List<PrimarySizeCategory> getCurrentReferenceData() {
		return currentReferenceData;
	}

	@Override
	protected List<PrimarySizeCategory> getNewReferenceData() {
		return newReferenceData;
	}

	@Override
	protected SizesDeltaExtractor<PrimarySizeCategory> getSizesDeltaExtractor() {
		return sizesDeltaExtractor;
	}

	@Override
	protected AbstractReferenceDataDeltasEventHandler getSizeDeltasEventHandler() {
		return sizeDeltasEventHandler;
	}

	@Override
	protected AbstractSizesDeltaProcessor<PrimarySizeCategory> getSizesDeltaUpdater() {
		return sizesDeltaUpdater;
	}
}
