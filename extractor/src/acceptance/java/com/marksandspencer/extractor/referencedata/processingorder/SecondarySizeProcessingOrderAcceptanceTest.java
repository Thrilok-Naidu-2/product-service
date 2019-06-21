package com.marksandspencer.extractor.referencedata.processingorder;

import com.marksandspencer.extractor.domain.persistence.referencedata.SecondarySizeCategory;
import com.marksandspencer.extractor.handler.referencedata.validate.SecondarySizesChangeValidator;
import com.marksandspencer.extractor.referencedata.processingorder.testclass.DelayableDataProcessor;
import com.marksandspencer.extractor.referencedata.processingorder.testclass.SecondarySizesDataProcessorTestClass;
import com.marksandspencer.extractor.repository.referencedata.SecondarySizeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.data.mongodb.repository.MongoRepository;

@EnableAutoConfiguration
public class SecondarySizeProcessingOrderAcceptanceTest extends AbstractProcessingOrderAcceptanceTest<SecondarySizeCategory> {

	private static final String I0022_SECONDARY_SIZE_DEFAULT = "referencedata/persistence/size/secondary/messages/I022-secondary-size-default.xml";

	private static final String I0022_SECONDARY_SIZE_ADDED = "referencedata/persistence/size/secondary/messages/I022-secondary-size-added.xml";

	private static final String RESULT_SECONDARY_SIZE_ADDED = "referencedata/persistence/size/secondary/results/result-secondary-size-added.json";

	private static final int HIGH_DELTA_MAX_CHANGE_PERCENTAGE = Integer.MAX_VALUE;

	@Autowired
	private SecondarySizesDataProcessorTestClass secondarySizesDataProcessorTestClass;

	@Autowired
	private SecondarySizeRepository secondarySizeRepository;

	@Override
	protected MongoRepository<SecondarySizeCategory, String> getReferenceDataRepository() {
		return secondarySizeRepository;
	}

	@Override
	protected Class<SecondarySizeCategory[]> getReferenceDataArrayClass() {
		return SecondarySizeCategory[].class;
	}

	@Override
	protected String firstMessageFile() {
		return I0022_SECONDARY_SIZE_DEFAULT;
	}

	@Override
	protected String secondMessageFile() {
		return I0022_SECONDARY_SIZE_ADDED;
	}

	@Override
	protected String expectedDataFile() {
		return RESULT_SECONDARY_SIZE_ADDED;
	}

	@Override
	protected DelayableDataProcessor delayableDataProcessor() {
		return secondarySizesDataProcessorTestClass;
	}

	@BeforeEach
	@Override
	public void setup() throws NoSuchFieldException {
		super.setup();
		setDeltaMaxChangePercentage(HIGH_DELTA_MAX_CHANGE_PERCENTAGE, SecondarySizesChangeValidator.class);
	}
}
