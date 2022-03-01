package com.marksandspencer.extractor.referencedata.persistence;

import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import com.marksandspencer.extractor.domain.persistence.referencedata.PrimarySizeCategory;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategoryDescription;
import com.marksandspencer.extractor.factory.ProductReferenceDataFactory;
import com.marksandspencer.extractor.handler.referencedata.validate.PrimarySizesChangeValidator;
import com.marksandspencer.extractor.referencedata.AbstractReferenceDataAcceptanceTest;
import com.marksandspencer.extractor.repository.referencedata.PrimarySizeRepository;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.kafka.KafkaAutoConfiguration;
import org.springframework.data.mongodb.repository.MongoRepository;

import org.junit.jupiter.api.BeforeAll;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@EnableAutoConfiguration(exclude = KafkaAutoConfiguration.class)
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
public class PrimarySizesPersistenceAcceptanceTest extends AbstractReferenceDataAcceptanceTest<PrimarySizeCategory> {

    private static final String I0022_PRIMARY_SIZE_UNKNOWN_TYPE = "referencedata/persistence/size/primary/messages/I022-unknown-type.xml";

    private static final String I0022_PRIMARY_SIZE_DEFAULT_WITH_UNKNOWN_TYPE = "referencedata/persistence/size/primary/messages/I022-primary-size-default-with-unknown-type.xml";

    private static final String I0022_PRIMARY_SIZE_DEFAULT_WITH_MIXED_TYPE = "referencedata/persistence/size/primary/messages/I022-primary-size-default-with-mixed-type.xml";

    private static final String I0022_PRIMARY_SIZE_DEFAULT = "referencedata/persistence/size/primary/messages/I022-primary-size-default.xml";

    private static final String I0022_PRIMARY_SIZE_DEFAULT_WITH_WHITESPACE = "referencedata/persistence/size/primary/messages/I022-primary-size-default-with-whitespace.xml";

    private static final String I0022_PRIMARY_SIZE_CATEGORY_ADDED = "referencedata/persistence/size/primary/messages/I022-primary-size-category-added.xml";

    private static final String I0022_PRIMARY_SIZE_CATEGORY_REMOVED = "referencedata/persistence/size/primary/messages/I022-primary-size-category-removed.xml";

    private static final String I0022_PRIMARY_SIZE_CATEGORY_DESCRIPTION_CHANGED = "referencedata/persistence/size/primary/messages/I022-primary-size-category-description-changed.xml";

    private static final String I0022_PRIMARY_SIZE_CATEGORY_DESCRIPTION_ADDED = "referencedata/persistence/size/primary/messages/I022-primary-size-category-description-added.xml";

    private static final String I0022_PRIMARY_SIZE_RANGE_ADDED = "referencedata/persistence/size/primary/messages/I022-primary-size-range-added.xml";

    private static final String I0022_PRIMARY_SIZE_ADDED = "referencedata/persistence/size/primary/messages/I022-primary-size-added.xml";

    private static final String I0022_PRIMARY_SIZE_REMOVED = "referencedata/persistence/size/primary/messages/I022-primary-size-removed.xml";

    private static final String I0022_PRIMARY_SIZE_DESCRIPTION_CHANGED = "referencedata/persistence/size/primary/messages/I022-primary-size-description-changed.xml";

    private static final String I0022_PRIMARY_SIZE_DESCRIPTION_ADDED = "referencedata/persistence/size/primary/messages/I022-primary-size-description-added.xml";

    private static final String RESULT_PRIMARY_SIZE_DEFAULT = "referencedata/persistence/size/primary/results/result-primary-size-default.json";

    private static final String RESULT_PRIMARY_SIZE_CATEGORY_ADDED = "referencedata/persistence/size/primary/results/result-primary-size-category-added.json";

    private static final String RESULT_PRIMARY_SIZE_CATEGORY_REMOVED = "referencedata/persistence/size/primary/results/result-primary-size-category-removed.json";

    private static final String RESULT_PRIMARY_SIZE_CATEGORY_DESCRIPTION_CHANGED = "referencedata/persistence/size/primary/results/result-primary-size-category-description-changed.json";

    private static final String RESULT_PRIMARY_SIZE_CATEGORY_DESCRIPTION_ADDED = "referencedata/persistence/size/primary/results/result-primary-size-category-description-added.json";

    private static final String RESULT_PRIMARY_SIZE_RANGE_ADDED = "referencedata/persistence/size/primary/results/result-primary-size-range-added.json";

    private static final String RESULT_PRIMARY_SIZE_ADDED = "referencedata/persistence/size/primary/results/result-primary-size-added.json";

    private static final String RESULT_PRIMARY_SIZE_REMOVED = "referencedata/persistence/size/primary/results/result-primary-size-removed.json";

    private static final String RESULT_PRIMARY_SIZE_DESCRIPTION_CHANGED = "referencedata/persistence/size/primary/results/result-primary-size-description-changed.json";

    private static final String RESULT_PRIMARY_SIZE_DESCRIPTION_ADDED = "referencedata/persistence/size/primary/results/result-primary-size-description-added.json";

    private static final int LOW_DELTA_MAX_CHANGE_PERCENTAGE = 15;

    private static final int HIGH_DELTA_MAX_CHANGE_PERCENTAGE = Integer.MAX_VALUE;

    private final String primarySizeOutOfSequence = ProductReferenceDataFactory.getPrimarySizeOutOfSequenceMessage();

    @Autowired
    private PrimarySizeRepository primarySizeRepository;

    @Autowired
    private PrimarySizesChangeValidator primarySizesChangeValidator;

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();

    @BeforeAll
    public static void setUpEnvVars() throws Exception {
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
    }

    @Override
    protected MongoRepository<PrimarySizeCategory, String> getReferenceDataRepository() {
        return primarySizeRepository;
    }

    @Override
    protected Class<PrimarySizeCategory[]> getReferenceDataArrayClass() {
        return PrimarySizeCategory[].class;
    }

    @Test
    public void shouldNotProcessMessageWithOnlyUnknownDocType() throws Exception {
        sendAndProcessMqMessage(I0022_PRIMARY_SIZE_UNKNOWN_TYPE);
        assertNoReferenceDataSaved();

        stopResendingErroredMqMessages();
    }

    @Test
    public void shouldNotProcessMessageWithAdditionalUnknownDocType() throws Exception {
        sendAndProcessMqMessage(I0022_PRIMARY_SIZE_DEFAULT_WITH_UNKNOWN_TYPE);
        assertNoReferenceDataSaved();

        stopResendingErroredMqMessages();
    }

    @Test
    public void shouldNotProcessMessageWithMixedKnownDocType() throws Exception {
        sendAndProcessMqMessage(I0022_PRIMARY_SIZE_DEFAULT_WITH_MIXED_TYPE);
        assertNoReferenceDataSaved();

        stopResendingErroredMqMessages();
    }

    @Test
    public void shouldAddPrimarySize() throws Exception {
        sendAndAssertDefaultMessage();
    }

    private void sendAndAssertDefaultMessage() throws Exception {
        sendAndProcessMqMessage(I0022_PRIMARY_SIZE_DEFAULT);
        assertReferenceDataIsAs(RESULT_PRIMARY_SIZE_DEFAULT);
    }

    @Test
    public void shouldIgnoreWhitespaces() throws Exception {
        sendAndProcessMqMessage(I0022_PRIMARY_SIZE_DEFAULT_WITH_WHITESPACE);
        assertReferenceDataIsAs(RESULT_PRIMARY_SIZE_DEFAULT);
    }

    @Test
    public void shouldAddSizeCategory() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMqMessage();

        sendAndProcessMqMessage(I0022_PRIMARY_SIZE_CATEGORY_ADDED);
        assertReferenceDataIsAs(RESULT_PRIMARY_SIZE_CATEGORY_ADDED);
    }

    @Test
    public void shouldRemoveSizeCategory() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMqMessage();

        sendAndProcessMqMessage(I0022_PRIMARY_SIZE_CATEGORY_REMOVED);
        assertReferenceDataIsAs(RESULT_PRIMARY_SIZE_CATEGORY_REMOVED);
    }

    @Test
    public void shouldNotAddSizeCategoryIfDeltaExceedingThreshold() throws Exception {
        primarySizesChangeValidator.setMaxChangePercentage(LOW_DELTA_MAX_CHANGE_PERCENTAGE);

        sendAndAssertDefaultMessage();

        prepareForNextMqMessage();

        sendAndProcessMqMessage(I0022_PRIMARY_SIZE_CATEGORY_ADDED);
        assertReferenceDataIsAs(RESULT_PRIMARY_SIZE_DEFAULT);

        primarySizesChangeValidator.setMaxChangePercentage(HIGH_DELTA_MAX_CHANGE_PERCENTAGE);
    }

    @Test
    public void shouldNotRemoveSizeCategoryIfDeltaExceedingThreshold() throws Exception {
        primarySizesChangeValidator.setMaxChangePercentage(LOW_DELTA_MAX_CHANGE_PERCENTAGE);

        sendAndAssertDefaultMessage();

        prepareForNextMqMessage();

        sendAndProcessMqMessage(I0022_PRIMARY_SIZE_CATEGORY_REMOVED);
        assertReferenceDataIsAs(RESULT_PRIMARY_SIZE_DEFAULT);

        primarySizesChangeValidator.setMaxChangePercentage(HIGH_DELTA_MAX_CHANGE_PERCENTAGE);
    }

    @Test
    public void shouldChangeSizeCategoryDescription() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMqMessage();

        sendAndProcessMqMessage(I0022_PRIMARY_SIZE_CATEGORY_DESCRIPTION_CHANGED);
        assertReferenceDataIsAs(RESULT_PRIMARY_SIZE_CATEGORY_DESCRIPTION_CHANGED);
    }

    @Test
    public void shouldAddSizeCategoryDescription() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMqMessage();

        sendAndProcessMqMessage(I0022_PRIMARY_SIZE_CATEGORY_DESCRIPTION_ADDED);
        assertReferenceDataIsAs(RESULT_PRIMARY_SIZE_CATEGORY_DESCRIPTION_ADDED);
    }

    @Test
    public void shouldRemoveSizeCategoryDescription() throws Exception {
        sendAndProcessMqMessage(I0022_PRIMARY_SIZE_CATEGORY_DESCRIPTION_ADDED);
        assertReferenceDataIsAs(RESULT_PRIMARY_SIZE_CATEGORY_DESCRIPTION_ADDED);

        prepareForNextMqMessage();

        sendAndAssertDefaultMessage();
    }

    @Test
    public void shouldAddSizeRange() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMqMessage();

        sendAndProcessMqMessage(I0022_PRIMARY_SIZE_RANGE_ADDED);
        assertReferenceDataIsAs(RESULT_PRIMARY_SIZE_RANGE_ADDED);
    }

    @Test
    public void shouldRemoveSizeRange() throws Exception {
        sendAndProcessMqMessage(I0022_PRIMARY_SIZE_RANGE_ADDED);
        assertReferenceDataIsAs(RESULT_PRIMARY_SIZE_RANGE_ADDED);

        prepareForNextMqMessage();

        sendAndAssertDefaultMessage();
    }

    @Test
    public void shouldAddSize() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMqMessage();

        sendAndProcessMqMessage(I0022_PRIMARY_SIZE_ADDED);
        assertReferenceDataIsAs(RESULT_PRIMARY_SIZE_ADDED);
    }

    @Test
    public void shouldRemoveSize() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMqMessage();

        sendAndProcessMqMessage(I0022_PRIMARY_SIZE_REMOVED);
        assertReferenceDataIsAs(RESULT_PRIMARY_SIZE_REMOVED);
    }

	@Test
	public void shouldChangeSizeDescription() throws Exception {
		sendAndAssertDefaultMessage();

		prepareForNextMqMessage();

		sendAndProcessMqMessage(I0022_PRIMARY_SIZE_DESCRIPTION_CHANGED);
		assertReferenceDataIsAs(RESULT_PRIMARY_SIZE_DESCRIPTION_CHANGED);
	}

	@Test
	public void shouldAddSizeDescription() throws Exception {
		sendAndAssertDefaultMessage();

		prepareForNextMqMessage();

		sendAndProcessMqMessage(I0022_PRIMARY_SIZE_DESCRIPTION_ADDED);
		assertReferenceDataIsAs(RESULT_PRIMARY_SIZE_DESCRIPTION_ADDED);
	}

	@Test
	public void shouldRemoveSizeDescription() throws Exception {
        sendAndProcessMqMessage(I0022_PRIMARY_SIZE_DESCRIPTION_ADDED);
        assertReferenceDataIsAs(RESULT_PRIMARY_SIZE_DESCRIPTION_ADDED);

		prepareForNextMqMessage();

        sendAndAssertDefaultMessage();
	}

    @Test
    public void shouldNotProcessMessageThatIsOlderThanProductReferenceDataRecordInDb() throws Exception {
        insertNewPrimarySizeReferenceData();
        sendOutOfSequenceMessageAndAssertNoUpdate();
    }

    public void insertNewPrimarySizeReferenceData() throws Exception {
        assertEquals(0, primarySizeRepository.count());
        sendAndProcessMqMessage(I0022_PRIMARY_SIZE_DEFAULT);

        assertEquals(2, primarySizeRepository.count());

        PrimarySizeCategory primarySizeCategory = primarySizeRepository.findById("PS0016").get();
        assertTrue(primarySizeCategory.getCategoryDescriptions().contains(new SizeCategoryDescription("EN", "HW Beauty & Toiletries")));

    }

    public void sendOutOfSequenceMessageAndAssertNoUpdate() throws Exception {

        jmsTemplate.convertAndSend(queue, primarySizeOutOfSequence);

        waitForCompletion(5000);

        assertEquals(2, primarySizeRepository.count());

        PrimarySizeCategory primarySizeCategory = primarySizeRepository.findById("PS0016").get();
        assertTrue(primarySizeCategory.getCategoryDescriptions().get(0).getDescription().equals("HW Beauty & Toiletries"));

        PrimarySizeCategory primarySizeCategory1 = primarySizeRepository.findById("PS0003").get();
        assertNotNull(primarySizeCategory1);
    }

}

