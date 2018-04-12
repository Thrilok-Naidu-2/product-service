package com.marksandspencer.extractor.referencedata;


import com.marksandspencer.extractor.domain.persistence.referencedata.PrimarySizeCategory;
import com.marksandspencer.extractor.repository.PrimarySizeRepository;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.data.mongodb.repository.MongoRepository;

@EnableAutoConfiguration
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

    @Autowired
    private PrimarySizeRepository primarySizeRepository;

    @Override
    protected MongoRepository<PrimarySizeCategory, String> getRepository() {
        return primarySizeRepository;
    }

    @Override
    protected Class<PrimarySizeCategory[]> getResultArrayClass() {
        return PrimarySizeCategory[].class;
    }

    @Test
    public void shouldNotProcessMessageWithOnlyUnknownDocType() throws Exception {
        sendAndProcess(I0022_PRIMARY_SIZE_UNKNOWN_TYPE);
        assertNoDataSaved();

        stopResendingErroredMessages();
    }

    @Test
    public void shouldNotProcessMessageWithAdditionalUnknownDocType() throws Exception {
        sendAndProcess(I0022_PRIMARY_SIZE_DEFAULT_WITH_UNKNOWN_TYPE);
        assertNoDataSaved();

        stopResendingErroredMessages();
    }

    @Test
    public void shouldNotProcessMessageWithMixedKnownDocType() throws Exception {
        sendAndProcess(I0022_PRIMARY_SIZE_DEFAULT_WITH_MIXED_TYPE);
        assertNoDataSaved();

        stopResendingErroredMessages();
    }

    @Test
    public void shouldAddPrimarySize() throws Exception {
        sendAndAssertDefaultMessage();
    }

    private void sendAndAssertDefaultMessage() throws Exception {
        sendAndProcess(I0022_PRIMARY_SIZE_DEFAULT);
        assertResultsAreAs(RESULT_PRIMARY_SIZE_DEFAULT);
    }

    @Test
    public void shouldIgnoreWhitespaces() throws Exception {
        sendAndProcess(I0022_PRIMARY_SIZE_DEFAULT_WITH_WHITESPACE);
        assertResultsAreAs(RESULT_PRIMARY_SIZE_DEFAULT);
    }

    @Test
    public void shouldAddSizeCategory() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMessage();

        sendAndProcess(I0022_PRIMARY_SIZE_CATEGORY_ADDED);
        assertResultsAreAs(RESULT_PRIMARY_SIZE_CATEGORY_ADDED);
    }

    @Test
    public void shouldRemoveSizeCategory() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMessage();

        sendAndProcess(I0022_PRIMARY_SIZE_CATEGORY_REMOVED);
        assertResultsAreAs(RESULT_PRIMARY_SIZE_CATEGORY_REMOVED);
    }

    @Test
    public void shouldChangeSizeCategoryDescription() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMessage();

        sendAndProcess(I0022_PRIMARY_SIZE_CATEGORY_DESCRIPTION_CHANGED);
        assertResultsAreAs(RESULT_PRIMARY_SIZE_CATEGORY_DESCRIPTION_CHANGED);
    }

    @Test
    public void shouldAddSizeCategoryDescription() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMessage();

        sendAndProcess(I0022_PRIMARY_SIZE_CATEGORY_DESCRIPTION_ADDED);
        assertResultsAreAs(RESULT_PRIMARY_SIZE_CATEGORY_DESCRIPTION_ADDED);
    }

    @Test
    public void shouldRemoveSizeCategoryDescription() throws Exception {
        sendAndProcess(I0022_PRIMARY_SIZE_CATEGORY_DESCRIPTION_ADDED);
        assertResultsAreAs(RESULT_PRIMARY_SIZE_CATEGORY_DESCRIPTION_ADDED);

        prepareForNextMessage();

        sendAndAssertDefaultMessage();
    }

    @Test
    public void shouldAddSizeRange() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMessage();

        sendAndProcess(I0022_PRIMARY_SIZE_RANGE_ADDED);
        assertResultsAreAs(RESULT_PRIMARY_SIZE_RANGE_ADDED);
    }

    @Test
    public void shouldRemoveSizeRange() throws Exception {
        sendAndProcess(I0022_PRIMARY_SIZE_RANGE_ADDED);
        assertResultsAreAs(RESULT_PRIMARY_SIZE_RANGE_ADDED);

        prepareForNextMessage();

        sendAndAssertDefaultMessage();
    }

    @Test
    public void shouldAddSize() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMessage();

        sendAndProcess(I0022_PRIMARY_SIZE_ADDED);
        assertResultsAreAs(RESULT_PRIMARY_SIZE_ADDED);
    }

    @Test
    public void shouldRemoveSize() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMessage();

        sendAndProcess(I0022_PRIMARY_SIZE_REMOVED);
        assertResultsAreAs(RESULT_PRIMARY_SIZE_REMOVED);
    }

	@Test
	public void shouldChangeSizeDescription() throws Exception {
		sendAndAssertDefaultMessage();

		prepareForNextMessage();

		sendAndProcess(I0022_PRIMARY_SIZE_DESCRIPTION_CHANGED);
		assertResultsAreAs(RESULT_PRIMARY_SIZE_DESCRIPTION_CHANGED);
	}

	@Test
	public void shouldAddSizeDescription() throws Exception {
		sendAndAssertDefaultMessage();

		prepareForNextMessage();

		sendAndProcess(I0022_PRIMARY_SIZE_DESCRIPTION_ADDED);
		assertResultsAreAs(RESULT_PRIMARY_SIZE_DESCRIPTION_ADDED);
	}

	@Test
	public void shouldRemoveSizeDescription() throws Exception {
        sendAndProcess(I0022_PRIMARY_SIZE_DESCRIPTION_ADDED);
        assertResultsAreAs(RESULT_PRIMARY_SIZE_DESCRIPTION_ADDED);

		prepareForNextMessage();

        sendAndAssertDefaultMessage();
	}

}

