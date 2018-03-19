package com.marksandspencer.extractor.referencedata;


import com.marksandspencer.extractor.domain.persistence.referencedata.SecondarySizeCategory;
import com.marksandspencer.extractor.repository.SecondarySizeRepository;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.data.mongodb.repository.MongoRepository;

@EnableAutoConfiguration
public class SecondarySizesAcceptanceTest extends AbstractReferenceDataAcceptanceTest<SecondarySizeCategory> {

    private static final String I0022_SECONDARY_SIZE_DEFAULT = "referencedata/size/secondary/messages/I022-secondary-size-default.xml";

    private static final String I0022_SECONDARY_SIZE_DEFAULT_OTHER_MESSAGE_TYPE = "referencedata/size/secondary/messages/I022-secondary-size-default-other-message-type.xml";

    private static final String I0022_SECONDARY_SIZE_DEFAULT_WITH_WHITESPACE = "referencedata/size/secondary/messages/I022-secondary-size-default-with-whitespace.xml";

    private static final String I0022_SECONDARY_SIZE_CATEGORY_ADDED = "referencedata/size/secondary/messages/I022-secondary-size-category-added.xml";

    private static final String I0022_SECONDARY_SIZE_CATEGORY_REMOVED = "referencedata/size/secondary/messages/I022-secondary-size-category-removed.xml";

    private static final String I0022_SECONDARY_SIZE_CATEGORY_DESCRIPTION_CHANGED = "referencedata/size/secondary/messages/I022-secondary-size-category-description-changed.xml";

    private static final String I0022_SECONDARY_SIZE_CATEGORY_DESCRIPTION_ADDED = "referencedata/size/secondary/messages/I022-secondary-size-category-description-added.xml";

    private static final String I0022_SECONDARY_SIZE_CATEGORY_DESCRIPTION_REMOVED = "referencedata/size/secondary/messages/I022-secondary-size-category-description-removed.xml";

    private static final String I0022_SECONDARY_SIZE_RANGE_ADDED = "referencedata/size/secondary/messages/I022-secondary-size-range-added.xml";

    private static final String I0022_SECONDARY_SIZE_RANGE_REMOVED = "referencedata/size/secondary/messages/I022-secondary-size-range-removed.xml";

    private static final String I0022_SECONDARY_SIZE_ADDED = "referencedata/size/secondary/messages/I022-secondary-size-added.xml";

    private static final String I0022_SECONDARY_SIZE_REMOVED = "referencedata/size/secondary/messages/I022-secondary-size-removed.xml";

    private static final String I0022_SECONDARY_SIZE_DESCRIPTION_CHANGED = "referencedata/size/secondary/messages/I022-secondary-size-description-changed.xml";

    private static final String I0022_SECONDARY_SIZE_DESCRIPTION_ADDED = "referencedata/size/secondary/messages/I022-secondary-size-description-added.xml";

    private static final String I0022_SECONDARY_SIZE_DESCRIPTION_REMOVED = "referencedata/size/secondary/messages/I022-secondary-size-description-removed.xml";


    private static final String RESULT_SECONDARY_SIZE_DEFAULT = "referencedata/size/secondary/results/result-secondary-size-default.json";

    private static final String RESULT_SECONDARY_SIZE_CATEGORY_ADDED = "referencedata/size/secondary/results/result-secondary-size-category-added.json";

    private static final String RESULT_SECONDARY_SIZE_CATEGORY_REMOVED = "referencedata/size/secondary/results/result-secondary-size-category-removed.json";

    private static final String RESULT_SECONDARY_SIZE_CATEGORY_DESCRIPTION_CHANGED = "referencedata/size/secondary/results/result-secondary-size-category-description-changed.json";

    private static final String RESULT_SECONDARY_SIZE_CATEGORY_DESCRIPTION_ADDED = "referencedata/size/secondary/results/result-secondary-size-category-description-added.json";

    private static final String RESULT_SECONDARY_SIZE_CATEGORY_DESCRIPTION_REMOVED = "referencedata/size/secondary/results/result-secondary-size-category-description-removed.json";

    private static final String RESULT_SECONDARY_SIZE_RANGE_ADDED = "referencedata/size/secondary/results/result-secondary-size-range-added.json";

    private static final String RESULT_SECONDARY_SIZE_RANGE_REMOVED = "referencedata/size/secondary/results/result-secondary-size-range-removed.json";

    private static final String RESULT_SECONDARY_SIZE_ADDED = "referencedata/size/secondary/results/result-secondary-size-added.json";

    private static final String RESULT_SECONDARY_SIZE_REMOVED = "referencedata/size/secondary/results/result-secondary-size-removed.json";

    private static final String RESULT_SECONDARY_SIZE_DESCRIPTION_CHANGED = "referencedata/size/secondary/results/result-secondary-size-description-changed.json";

    private static final String RESULT_SECONDARY_SIZE_DESCRIPTION_ADDED = "referencedata/size/secondary/results/result-secondary-size-description-added.json";

    private static final String RESULT_SECONDARY_SIZE_DESCRIPTION_REMOVED = "referencedata/size/secondary/results/result-secondary-size-description-removed.json";

    @Autowired
    private SecondarySizeRepository secondarySizeRepository;

    @Override
    protected MongoRepository<SecondarySizeCategory, String> getRepository() {
        return secondarySizeRepository;
    }

    @Override
    protected Class<SecondarySizeCategory[]> getResultArrayClass() {
        return SecondarySizeCategory[].class;
    }

    @Test
    public void shouldAddSecondarySize() throws Exception {
        sendAndAssertDefaultMessage();
    }

    private void sendAndAssertDefaultMessage() throws Exception {
        sendAndProcess(I0022_SECONDARY_SIZE_DEFAULT);
        assertResultsAreAs(RESULT_SECONDARY_SIZE_DEFAULT);
    }

    @Test
    public void shouldAddSecondarySize_otherMessageType() throws Exception {
        sendAndProcess(I0022_SECONDARY_SIZE_DEFAULT_OTHER_MESSAGE_TYPE);
        assertResultsAreAs(RESULT_SECONDARY_SIZE_DEFAULT);
    }

    @Test
    public void shouldIgnoreWhitespaces() throws Exception {
        sendAndProcess(I0022_SECONDARY_SIZE_DEFAULT_WITH_WHITESPACE);
        assertResultsAreAs(RESULT_SECONDARY_SIZE_DEFAULT);
    }

    @Test
    public void shouldAddSizeCategory() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMessage();

        sendAndProcess(I0022_SECONDARY_SIZE_CATEGORY_ADDED);
        assertResultsAreAs(RESULT_SECONDARY_SIZE_CATEGORY_ADDED);
    }

    @Test
    public void shouldRemoveSizeCategory() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMessage();

        sendAndProcess(I0022_SECONDARY_SIZE_CATEGORY_REMOVED);
        assertResultsAreAs(RESULT_SECONDARY_SIZE_CATEGORY_REMOVED);
    }

    @Test
    public void shouldChangeSizeCategoryDescription() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMessage();

        sendAndProcess(I0022_SECONDARY_SIZE_CATEGORY_DESCRIPTION_CHANGED);
        assertResultsAreAs(RESULT_SECONDARY_SIZE_CATEGORY_DESCRIPTION_CHANGED);
    }

    @Test
    public void shouldAddSizeCategoryDescription() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMessage();

        sendAndProcess(I0022_SECONDARY_SIZE_CATEGORY_DESCRIPTION_ADDED);
        assertResultsAreAs(RESULT_SECONDARY_SIZE_CATEGORY_DESCRIPTION_ADDED);
    }

    @Test
    public void shouldRemoveSizeCategoryDescription() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMessage();

        sendAndProcess(I0022_SECONDARY_SIZE_CATEGORY_DESCRIPTION_REMOVED);
        assertResultsAreAs(RESULT_SECONDARY_SIZE_CATEGORY_DESCRIPTION_REMOVED);
    }

    @Test
    public void shouldAddSizeRange() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMessage();

        sendAndProcess(I0022_SECONDARY_SIZE_RANGE_ADDED);
        assertResultsAreAs(RESULT_SECONDARY_SIZE_RANGE_ADDED);
    }

    @Test
    public void shouldRemoveSizeRange() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMessage();

        sendAndProcess(I0022_SECONDARY_SIZE_RANGE_REMOVED);
        assertResultsAreAs(RESULT_SECONDARY_SIZE_RANGE_REMOVED);
    }

    @Test
    public void shouldAddSize() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMessage();

        sendAndProcess(I0022_SECONDARY_SIZE_ADDED);
        assertResultsAreAs(RESULT_SECONDARY_SIZE_ADDED);
    }

    @Test
    public void shouldRemoveSize() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMessage();

        sendAndProcess(I0022_SECONDARY_SIZE_REMOVED);
        assertResultsAreAs(RESULT_SECONDARY_SIZE_REMOVED);
    }

    @Test
    public void shouldChangeSizeDescription() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMessage();

        sendAndProcess(I0022_SECONDARY_SIZE_DESCRIPTION_CHANGED);
        assertResultsAreAs(RESULT_SECONDARY_SIZE_DESCRIPTION_CHANGED);
    }

    @Test
    public void shouldAddSizeDescription() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMessage();

        sendAndProcess(I0022_SECONDARY_SIZE_DESCRIPTION_ADDED);
        assertResultsAreAs(RESULT_SECONDARY_SIZE_DESCRIPTION_ADDED);
    }

    @Test
    public void shouldRemoveSizeDescription() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMessage();

        sendAndProcess(I0022_SECONDARY_SIZE_DESCRIPTION_REMOVED);
        assertResultsAreAs(RESULT_SECONDARY_SIZE_DESCRIPTION_REMOVED);
    }

}

