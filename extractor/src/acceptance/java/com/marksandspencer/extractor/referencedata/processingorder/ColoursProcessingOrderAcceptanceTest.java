package com.marksandspencer.extractor.referencedata.processingorder;

import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.referencedata.AbstractReferenceDataAcceptanceTest;
import com.marksandspencer.extractor.referencedata.processingorder.testclass.ColoursDataProcessorTestClass;
import com.marksandspencer.extractor.repository.referencedata.ColourRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.test.context.ActiveProfiles;

@EnableAutoConfiguration
@ActiveProfiles({"acceptanceTest", "asyncTest"})
public class ColoursProcessingOrderAcceptanceTest extends AbstractReferenceDataAcceptanceTest<ColourGroup> {

	private static final String I0022_COLOUR_DEFAULT = "referencedata/persistence/colour/messages/I0022-colour-default.xml";

	private static final String I0022_COLOUR_GROUP_ADDED = "referencedata/persistence/colour/messages/I0022-colour-group-added.xml";

	private static final String RESULT_COLOUR_GROUP_ADDED = "referencedata/persistence/colour/results/result-colour-group-added.json";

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

	@Test
	/**
	 * Tests that the incoming concurrent messages are serialized for processing.
	 * Sends 2 messages concurrently. For each message a delay is applied after the initial message handling but before real processing.
	 * The delay is decreasing between messages. That means that if there is no serialization of messages
	 * processing, the first message would be processed later, but if there is serialization, the first
	 * message would be processed first.
	 * The test is prone to some level of timing issues, in case we do not wait before asserting the results,
	 * but hopefully it can be eliminated by choosing a big enough value.
	 */
	public void shouldProcessMessagesSequentially() throws Exception {

		int delayInitialValueMs = 2000;
		int delayDecrementBetweenAttempts = 1000;

		ColoursDataProcessorTestClass.setDelayInMs(delayInitialValueMs);
		ColoursDataProcessorTestClass.setDelayReduceAmount(delayDecrementBetweenAttempts);

		sendMqMessage(I0022_COLOUR_DEFAULT);

		//Wait a bit before sending the next message to ensure that processing starts in the right order
		Thread.sleep(delayDecrementBetweenAttempts / 10);

		sendMqMessage(I0022_COLOUR_GROUP_ADDED);

		//The sum of waiting times of all messages + a bit more (1000ms)
		int waitingTimeBeforeAssess = delayInitialValueMs + (delayInitialValueMs - delayDecrementBetweenAttempts) + 1000;
		Thread.sleep(waitingTimeBeforeAssess);

		assertReferenceDataIsAs(RESULT_COLOUR_GROUP_ADDED);
	}

}
