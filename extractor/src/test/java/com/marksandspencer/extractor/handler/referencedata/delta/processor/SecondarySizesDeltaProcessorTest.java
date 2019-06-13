package com.marksandspencer.extractor.handler.referencedata.delta.processor;

import com.marksandspencer.extractor.domain.persistence.referencedata.SecondarySizeCategory;
import com.marksandspencer.extractor.handler.referencedata.delta.extractor.SecondarySizesDeltaExtractor;
import com.marksandspencer.extractor.handler.referencedata.delta.extractor.SizesDeltaExtractor;
import com.marksandspencer.extractor.handler.referencedata.event.AbstractReferenceDataDeltasEventHandler;
import com.marksandspencer.extractor.handler.referencedata.event.SecondarySizeDeltasEventHandler;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

@ExtendWith(MockitoExtension.class)
public class SecondarySizesDeltaProcessorTest extends SizesDeltaProcessorTest<SecondarySizeCategory> {

	@Mock
	private List<SecondarySizeCategory> currentReferenceData;

	@Mock
	private List<SecondarySizeCategory> newReferenceData;

	@Mock
	private SecondarySizesDeltaExtractor sizesDeltaExtractor;

	@Mock
	private SecondarySizeDeltasEventHandler sizeDeltasEventHandler;

	@InjectMocks
	private SecondarySizesDeltaProcessor sizesDeltaUpdater;

	@Override
	protected List<SecondarySizeCategory> getCurrentReferenceData() {
		return currentReferenceData;
	}

	@Override
	protected List<SecondarySizeCategory> getNewReferenceData() {
		return newReferenceData;
	}

	@Override
	protected SizesDeltaExtractor<SecondarySizeCategory> getSizesDeltaExtractor() {
		return sizesDeltaExtractor;
	}

	@Override
	protected AbstractReferenceDataDeltasEventHandler getSizeDeltasEventHandler() {
		return sizeDeltasEventHandler;
	}

	@Override
	protected AbstractSizesDeltaProcessor<SecondarySizeCategory> getSizesDeltaUpdater() {
		return 	sizesDeltaUpdater;
	}
}
