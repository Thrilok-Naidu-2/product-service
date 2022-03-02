package com.marksandspencer.extractor.referencedata.persistence;

import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import com.marksandspencer.extractor.domain.persistence.referencedata.AttributeValue;
import com.marksandspencer.extractor.domain.persistence.referencedata.AttributeValueDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.FlexibleAttribute;
import com.marksandspencer.extractor.factory.ProductReferenceDataFactory;
import com.marksandspencer.extractor.referencedata.AbstractReferenceDataAcceptanceTest;
import com.marksandspencer.extractor.repository.referencedata.FlexibleAttributeRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.kafka.KafkaAutoConfiguration;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Arrays;

import org.junit.jupiter.api.BeforeAll;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@EnableAutoConfiguration(exclude = KafkaAutoConfiguration.class)
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
public class FlexibleAttributesPersistenceAcceptanceTest extends AbstractReferenceDataAcceptanceTest<FlexibleAttribute> {

    private static final String I0022_FLEXIBLE_ATTRIBUTE_DEFAULT = "referencedata/persistence/flexibleattribute/messages/I0022-flexibleattribute-default.xml";

    private static final String I0022_FLEXIBLE_ATTRIBUTE_UNKNOWN_TYPE = "referencedata/persistence/flexibleattribute/messages/I0022-unknown-type.xml";

    private static final String I0022_FLEXIBLE_ATTRIBUTE_DEFAULT_WITH_UNKNOWN_TYPE = "referencedata/persistence/flexibleattribute/messages/I0022-flexibleattribute-default-with-unknown-type.xml";

    private static final String I0022_FLEXIBLE_ATTRIBUTE_DEFAULT_WITH_MIXED_TYPE = "referencedata/persistence/flexibleattribute/messages/I0022-flexibleattribute-default-with-mixed-type.xml";

    private static final String I0022_FLEXIBLE_ATTRIBUTE_DEFAULT_WITH_WHITESPACE = "referencedata/persistence/flexibleattribute/messages/I0022-flexibleattribute-default-with-whitespace.xml";

    private static final String RESULT_FLEXIBLE_ATTRIBUTE_DEFAULT = "referencedata/persistence/flexibleattribute/results/result-flexibleattribute-default.json";

    private static final String I0022_ATTRIBUTE_VALUES_ADDED = "referencedata/persistence/flexibleattribute/messages/I0022-attribute-values-added.xml";

    private static final String RESULT_ATTRIBUTE_VALUES_ADDED = "referencedata/persistence/flexibleattribute/results/result-attribute-values-added.json";

    private static final String I0022_ATTRIBUTE_VALUES_REMOVED = "referencedata/persistence/flexibleattribute/messages/I0022-attribute-values-removed.xml";

    private static final String RESULT_ATTRIBUTE_VALUES_REMOVED = "referencedata/persistence/flexibleattribute/results/result-attribute-values-removed.json";

    private final String flexibleAttributeOutOfSequence = ProductReferenceDataFactory.getFlexibleAttributeOutOfSequenceMessage();

    @Autowired
    private FlexibleAttributeRepository flexibleAttributeRepository;

	@Override
	protected MongoRepository<FlexibleAttribute, String> getReferenceDataRepository() {
		return flexibleAttributeRepository;
	}

	@Override
	protected Class<FlexibleAttribute[]> getReferenceDataArrayClass() {
		return FlexibleAttribute[].class;
	}

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();

    @BeforeAll
    public static void setUpEnvVars() throws Exception {
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
    }

    @Test
    public void shouldProcessMessageToDb() throws Exception {
        insertNewFlexibleAttributeReferenceData();
    }

    public void insertNewFlexibleAttributeReferenceData() throws Exception {
        assertEquals(0, flexibleAttributeRepository.count());
        sendAndProcessMqMessage(I0022_FLEXIBLE_ATTRIBUTE_DEFAULT);

        assertEquals(1, flexibleAttributeRepository.count());

        FlexibleAttribute flexibleAttribute = flexibleAttributeRepository.findById("CAA11446").get();
        assertTrue(flexibleAttribute.getAttribute().getValues().contains(new AttributeValue("24478", Arrays.asList(new AttributeValueDescription("EN", "WOMENSWEAR")))));
    }

    @Test
    public void shouldNotProcessMessageWithOnlyUnknownDocType() throws Exception {
        sendAndProcessMqMessage(I0022_FLEXIBLE_ATTRIBUTE_UNKNOWN_TYPE);
        assertNoReferenceDataSaved();

        stopResendingErroredMqMessages();
    }

    @Test
    public void shouldNotProcessMessageWithAdditionalUnknownDocType() throws Exception {
        sendAndProcessMqMessage(I0022_FLEXIBLE_ATTRIBUTE_DEFAULT_WITH_UNKNOWN_TYPE);
        assertNoReferenceDataSaved();
        stopResendingErroredMqMessages();
    }

    @Test
    public void shouldNotProcessMessageWithMixedKnownDocType() throws Exception {
        sendAndProcessMqMessage(I0022_FLEXIBLE_ATTRIBUTE_DEFAULT_WITH_MIXED_TYPE);
        assertNoReferenceDataSaved();
        stopResendingErroredMqMessages();
    }

    @Test
    public void shouldIgnoreWhitespaces() throws Exception {
        sendAndProcessMqMessage(I0022_FLEXIBLE_ATTRIBUTE_DEFAULT_WITH_WHITESPACE);
        assertReferenceDataIsAs(RESULT_FLEXIBLE_ATTRIBUTE_DEFAULT);
    }

    @Test
    public void shouldAddAttributeValues() throws Exception {
        sendAndAssertDefaultMessage();
        prepareForNextMqMessage();
        sendAndProcessMqMessage(I0022_ATTRIBUTE_VALUES_ADDED);
        assertReferenceDataIsAs(RESULT_ATTRIBUTE_VALUES_ADDED);
    }

    private void sendAndAssertDefaultMessage() throws Exception {
        sendAndProcessMqMessage(I0022_FLEXIBLE_ATTRIBUTE_DEFAULT);
        assertReferenceDataIsAs(RESULT_FLEXIBLE_ATTRIBUTE_DEFAULT);

    }

    @Test
    public void shouldRemoveAttributeValues() throws Exception {
        sendAndAssertDefaultMessage();
        prepareForNextMqMessage();
        sendAndProcessMqMessage(I0022_ATTRIBUTE_VALUES_REMOVED);
        assertReferenceDataIsAs(RESULT_ATTRIBUTE_VALUES_REMOVED);
    }

    @Test
    public void shouldNotProcessMessageThatIsOlderThanProductReferenceDataRecordInDb() throws Exception {
        insertNewFlexibleAttributeReferenceData();
        sendOutOfSequenceMessageAndAssertNoUpdate();
    }

    public void sendOutOfSequenceMessageAndAssertNoUpdate() throws Exception {
        jmsTemplate.convertAndSend(queue, flexibleAttributeOutOfSequence);
        waitForCompletion(5000);

        assertEquals(1, flexibleAttributeRepository.count());

        FlexibleAttribute flexibleAttribute = flexibleAttributeRepository.findById("CAA11446").get();
        assertTrue(flexibleAttribute.getAttribute().getDescriptions().get(0).getDescription().equals("WINDOW LINES"));
    }
}