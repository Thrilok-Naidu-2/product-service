package com.marksandspencer.extractor.referencedata.processingorder;

import com.marksandspencer.extractor.domain.persistence.referencedata.PrimarySizeCategory;
import com.marksandspencer.extractor.handler.referencedata.validate.PrimarySizesChangeValidator;
import com.marksandspencer.extractor.referencedata.processingorder.testclass.DelayableDataProcessor;
import com.marksandspencer.extractor.referencedata.processingorder.testclass.PrimarySizesDataProcessorTestClass;
import com.marksandspencer.extractor.repository.referencedata.PrimarySizeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.data.mongodb.repository.MongoRepository;

@EnableAutoConfiguration
public class PrimarySizeProcessingOrderAcceptanceTest extends AbstractProcessingOrderAcceptanceTest<PrimarySizeCategory> {

	private static final String I0022_PRIMARY_SIZE_DEFAULT = "referencedata/persistence/size/primary/messages/I022-primary-size-default.xml";

	private static final String I0022_PRIMARY_SIZE_ADDED = "referencedata/persistence/size/primary/messages/I022-primary-size-added.xml";

	private static final String RESULT_PRIMARY_SIZE_ADDED = "referencedata/persistence/size/primary/results/result-primary-size-added.json";

	private static final int HIGH_DELTA_MAX_CHANGE_PERCENTAGE = Integer.MAX_VALUE;

	@Autowired
	private PrimarySizesDataProcessorTestClass primarySizesDataProcessorTestClass;

	@Autowired
	private PrimarySizeRepository primarySizeRepository;

	@Override
	protected MongoRepository<PrimarySizeCategory, String> getReferenceDataRepository() {
		return primarySizeRepository;
	}

	@Override
	protected Class<PrimarySizeCategory[]> getReferenceDataArrayClass() {
		return PrimarySizeCategory[].class;
	}

	@Override
	protected String firstMessageFile() {
		return I0022_PRIMARY_SIZE_DEFAULT;
	}

	@Override
	protected String secondMessageFile() {
		return I0022_PRIMARY_SIZE_ADDED;
	}

	@Override
	protected String expectedDataFile() {
		return RESULT_PRIMARY_SIZE_ADDED;
	}

	@Override
	protected DelayableDataProcessor delayableDataProcessor() {
		return primarySizesDataProcessorTestClass;
	}

	@BeforeEach
	@Override
	public void setup() throws NoSuchFieldException {
		super.setup();
		setDeltaMaxChangePercentage(HIGH_DELTA_MAX_CHANGE_PERCENTAGE, PrimarySizesChangeValidator.class);
	}
}
