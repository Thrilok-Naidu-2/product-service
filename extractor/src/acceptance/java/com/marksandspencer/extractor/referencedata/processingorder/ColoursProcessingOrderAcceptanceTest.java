package com.marksandspencer.extractor.referencedata.processingorder;

import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.handler.referencedata.validate.ColoursChangeValidator;
import com.marksandspencer.extractor.referencedata.processingorder.testclass.ColoursDataProcessorTestClass;
import com.marksandspencer.extractor.referencedata.processingorder.testclass.DelayableDataProcessor;
import com.marksandspencer.extractor.repository.referencedata.ColourRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.data.mongodb.repository.MongoRepository;


@EnableAutoConfiguration
public class ColoursProcessingOrderAcceptanceTest extends AbstractProcessingOrderAcceptanceTest<ColourGroup> {

	private static final String I0022_COLOUR_DEFAULT = "referencedata/persistence/colour/messages/I0022-colour-default.xml";

	private static final String I0022_COLOUR_GROUP_ADDED = "referencedata/persistence/colour/messages/I0022-colour-group-added.xml";

	private static final String RESULT_COLOUR_GROUP_ADDED = "referencedata/persistence/colour/results/result-colour-group-added.json";

	private static final int HIGH_DELTA_MAX_CHANGE_PERCENTAGE = Integer.MAX_VALUE;

	@Autowired
	private ColoursDataProcessorTestClass coloursDataProcessorTestClass;

	@Autowired
	private ColourRepository colourRepository;

	@Override
	protected MongoRepository<ColourGroup, String> getReferenceDataRepository() {
		return colourRepository;
	}

	@Override
	protected Class<ColourGroup[]> getReferenceDataArrayClass() {
		return ColourGroup[].class;
	}

	@Override
	protected String firstMessageFile() {
		return I0022_COLOUR_DEFAULT;
	}

	@Override
	protected String secondMessageFile() {
		return I0022_COLOUR_GROUP_ADDED;
	}

	@Override
	protected String expectedDataFile() {
		return RESULT_COLOUR_GROUP_ADDED;
	}

	@Override
	protected DelayableDataProcessor delayableDataProcessor() {
		return coloursDataProcessorTestClass;
	}

	@BeforeEach
	@Override
	public void setup() throws NoSuchFieldException {
		super.setup();
		setDeltaMaxChangePercentage(HIGH_DELTA_MAX_CHANGE_PERCENTAGE, ColoursChangeValidator.class);
	}
}
