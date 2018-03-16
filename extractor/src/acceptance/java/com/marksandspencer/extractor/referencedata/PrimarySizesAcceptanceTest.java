package com.marksandspencer.extractor.referencedata;


import com.marksandspencer.extractor.domain.persistence.referencedata.PrimarySizeCategory;
import com.marksandspencer.extractor.repository.PrimarySizeRepository;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.data.mongodb.repository.MongoRepository;

@EnableAutoConfiguration
public class PrimarySizesAcceptanceTest extends AbstractReferenceDataAcceptanceTest<PrimarySizeCategory> {

    private static final String I0022_PRIMARY_SIZE_DEFAULT = "referencedata/size/primary/messages/I022-primary-size-default.xml";

    private static final String I0022_PRIMARY_SIZE_DEFAULT_OTHER_MESSAGE_TYPE = "referencedata/size/primary/messages/I022-primary-size-default-other-message-type.xml";

    private static final String I0022_PRIMARY_SIZE_DEFAULT_WITH_WHITESPACE = "referencedata/size/primary/messages/I022-primary-size-default-with-whitespace.xml";

    private static final String I0022_PRIMARY_SIZE_CATEGORY_ADDED = "referencedata/size/primary/messages/I022-primary-size-category-added.xml";

    private static final String I0022_PRIMARY_SIZE_CATEGORY_REMOVED = "referencedata/size/primary/messages/I022-primary-size-category-removed.xml";

    private static final String I0022_PRIMARY_SIZE_CATEGORY_DESCRIPTION_CHANGED = "referencedata/size/primary/messages/I022-primary-size-category-description-changed.xml";

    private static final String I0022_PRIMARY_SIZE_CATEGORY_DESCRIPTION_ADDED = "referencedata/size/primary/messages/I022-primary-size-category-description-added.xml";

    private static final String I0022_PRIMARY_SIZE_CATEGORY_DESCRIPTION_REMOVED = "referencedata/size/primary/messages/I022-primary-size-category-description-removed.xml";

    private static final String I0022_PRIMARY_SIZE_RANGE_ADDED = "referencedata/size/primary/messages/I022-primary-size-range-added.xml";

    private static final String I0022_PRIMARY_SIZE_RANGE_REMOVED = "referencedata/size/primary/messages/I022-primary-size-range-removed.xml";

    private static final String I0022_PRIMARY_SIZE_ADDED = "referencedata/size/primary/messages/I022-primary-size-added.xml";

    private static final String I0022_PRIMARY_SIZE_REMOVED = "referencedata/size/primary/messages/I022-primary-size-removed.xml";

    private static final String I0022_PRIMARY_SIZE_DESCRIPTION_CHANGED = "referencedata/size/primary/messages/I022-primary-size-description-changed.xml";

    private static final String I0022_PRIMARY_SIZE_DESCRIPTION_ADDED = "referencedata/size/primary/messages/I022-primary-size-description-added.xml";

    private static final String I0022_PRIMARY_SIZE_DESCRIPTION_REMOVED = "referencedata/size/primary/messages/I022-primary-size-description-removed.xml";


    private static final String RESULT_PRIMARY_SIZE_DEFAULT = "referencedata/size/primary/results/result-primary-size-default.json";

    private static final String RESULT_PRIMARY_SIZE_CATEGORY_ADDED = "referencedata/size/primary/results/result-primary-size-category-added.json";

    private static final String RESULT_PRIMARY_SIZE_CATEGORY_REMOVED = "referencedata/size/primary/results/result-primary-size-category-removed.json";

    private static final String RESULT_PRIMARY_SIZE_CATEGORY_DESCRIPTION_CHANGED = "referencedata/size/primary/results/result-primary-size-category-description-changed.json";

    private static final String RESULT_PRIMARY_SIZE_CATEGORY_DESCRIPTION_ADDED = "referencedata/size/primary/results/result-primary-size-category-description-added.json";

    private static final String RESULT_PRIMARY_SIZE_CATEGORY_DESCRIPTION_REMOVED = "referencedata/size/primary/results/result-primary-size-category-description-removed.json";

    private static final String RESULT_PRIMARY_SIZE_RANGE_ADDED = "referencedata/size/primary/results/result-primary-size-range-added.json";

    private static final String RESULT_PRIMARY_SIZE_RANGE_REMOVED = "referencedata/size/primary/results/result-primary-size-range-removed.json";

    private static final String RESULT_PRIMARY_SIZE_ADDED = "referencedata/size/primary/results/result-primary-size-added.json";

    private static final String RESULT_PRIMARY_SIZE_REMOVED = "referencedata/size/primary/results/result-primary-size-removed.json";

    private static final String RESULT_PRIMARY_SIZE_DESCRIPTION_CHANGED = "referencedata/size/primary/results/result-primary-size-description-changed.json";

    private static final String RESULT_PRIMARY_SIZE_DESCRIPTION_ADDED = "referencedata/size/primary/results/result-primary-size-description-added.json";

    private static final String RESULT_PRIMARY_SIZE_DESCRIPTION_REMOVED = "referencedata/size/primary/results/result-primary-size-description-removed.json";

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
    public void shouldAddPrimarySize() throws Exception {
        sendAndAssertDefaultMessage();
    }

    private void sendAndAssertDefaultMessage() throws Exception {
        sendAndProcess(I0022_PRIMARY_SIZE_DEFAULT);
        assertResultsAreAs(RESULT_PRIMARY_SIZE_DEFAULT);
    }

    @Test
    public void shouldAddPrimarySize_otherMessageType() throws Exception {
        sendAndProcess(I0022_PRIMARY_SIZE_DEFAULT_OTHER_MESSAGE_TYPE);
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
        sendAndAssertDefaultMessage();

        prepareForNextMessage();

        sendAndProcess(I0022_PRIMARY_SIZE_CATEGORY_DESCRIPTION_REMOVED);
        assertResultsAreAs(RESULT_PRIMARY_SIZE_CATEGORY_DESCRIPTION_REMOVED);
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
        sendAndAssertDefaultMessage();

        prepareForNextMessage();

        sendAndProcess(I0022_PRIMARY_SIZE_RANGE_REMOVED);
        assertResultsAreAs(RESULT_PRIMARY_SIZE_RANGE_REMOVED);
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
		sendAndAssertDefaultMessage();

		prepareForNextMessage();

		sendAndProcess(I0022_PRIMARY_SIZE_DESCRIPTION_REMOVED);
		assertResultsAreAs(RESULT_PRIMARY_SIZE_DESCRIPTION_REMOVED);
	}

}

