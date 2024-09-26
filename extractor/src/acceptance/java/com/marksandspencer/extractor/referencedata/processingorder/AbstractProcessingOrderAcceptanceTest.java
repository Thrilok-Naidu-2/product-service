package com.marksandspencer.extractor.referencedata.processingorder;

import com.marksandspencer.extractor.domain.persistence.referencedata.ProductReferenceData;
import com.marksandspencer.extractor.referencedata.AbstractReferenceDataAcceptanceTest;
import com.marksandspencer.extractor.referencedata.processingorder.testclass.DecrementingDelay;
import com.marksandspencer.extractor.referencedata.processingorder.testclass.DelayableDataProcessor;
import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles({"acceptanceTest", "asyncTest"})
public abstract class AbstractProcessingOrderAcceptanceTest<T extends ProductReferenceData> extends AbstractReferenceDataAcceptanceTest<T> {

    private static final int DELAY_INITIAL_VALUE_MS = 2000;

    private static final int DELAY_DECREMENT_BETWEEN_ATTEMPTS = 2000;

    @RegisterExtension
    private static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();

    protected abstract String firstMessageFile();

    protected abstract String secondMessageFile();

    protected abstract String expectedDataFile();

    protected abstract DelayableDataProcessor delayableDataProcessor();

    @BeforeAll
    public static void setUpEnvVars() {
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
    }

    /**
     * Tests that the incoming concurrent messages are serialized for processing.
     * Sends 2 messages concurrently. For each message a delay is applied after the initial message handling but before real processing.
     * The delay is decreasing between messages. That means that if there is no serialization of messages
     * processing, the first message would be processed later, but if there is serialization, the first
     * message would be processed first.
     * The test is prone to some level of timing issues, in case we do not wait before asserting the results,
     * but hopefully it can be eliminated by choosing a big enough value.
     */
    @Test
    public void shouldProcessMessagesSequentially() throws Exception {

        DecrementingDelay decrementingDelay = new DecrementingDelay(DELAY_INITIAL_VALUE_MS, DELAY_DECREMENT_BETWEEN_ATTEMPTS);

        delayableDataProcessor().setDecrementingDelay(decrementingDelay);

        sendMqMessage(firstMessageFile());

        //Wait a bit before sending the next message to ensure that processing starts in the right order
        Thread.sleep(DELAY_DECREMENT_BETWEEN_ATTEMPTS / 10);

        sendMqMessage(secondMessageFile());

        //The sum of waiting times of all messages + a bit more (1000ms)
        int waitingTimeBeforeAssess = DELAY_INITIAL_VALUE_MS + (DELAY_INITIAL_VALUE_MS - DELAY_DECREMENT_BETWEEN_ATTEMPTS) + 1000;
        Thread.sleep(waitingTimeBeforeAssess);

        assertReferenceDataIsAs(expectedDataFile());
    }

}