package com.marksandspencer.extractor.referencedata;


import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.repository.ColourRepository;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.data.mongodb.repository.MongoRepository;

@EnableAutoConfiguration
public class ColoursPersistenceAcceptanceTest extends AbstractReferenceDataAcceptanceTest<ColourGroup> {

    private static final String I0022_COLOUR_UNKNOWN_TYPE = "referencedata/persistence/colour/messages/I0022-unkown-type.xml";

    private static final String I0022_COLOUR_DEFAULT_WITH_UNKNOWN_TYPE = "referencedata/persistence/colour/messages/I0022-colour-default-with-unknown-type.xml";

    private static final String I0022_COLOUR_DEFAULT_WITH_MIXED_TYPE = "referencedata/persistence/colour/messages/I0022-colour-default-with-mixed-type.xml";

    private static final String I0022_COLOUR_DEFAULT = "referencedata/persistence/colour/messages/I0022-colour-default.xml";

    private static final String I0022_COLOUR_DEFAULT_WITH_WHITESPACE = "referencedata/persistence/colour/messages/I0022-colour-default-with-whitespace.xml";

    private static final String I0022_COLOUR_GROUP_ADDED = "referencedata/persistence/colour/messages/I0022-colour-group-added.xml";

    private static final String I0022_COLOUR_GROUP_REMOVED = "referencedata/persistence/colour/messages/I0022-colour-group-removed.xml";

    private static final String I0022_COLOUR_GROUP_DESCRIPTION_CHANGED = "referencedata/persistence/colour/messages/I0022-colour-group-description-changed.xml";

    private static final String I0022_COLOUR_GROUP_DESCRIPTION_ADDED = "referencedata/persistence/colour/messages/I0022-colour-group-description-added.xml";

    private static final String I0022_COLOUR_ADDED = "referencedata/persistence/colour/messages/I0022-colour-added.xml";

    private static final String I0022_COLOUR_REMOVED = "referencedata/persistence/colour/messages/I0022-colour-removed.xml";

    private static final String I0022_COLOUR_DESCRIPTION_CHANGED = "referencedata/persistence/colour/messages/I0022-colour-description-changed.xml";

    private static final String I0022_COLOUR_DESCRIPTION_ADDED = "referencedata/persistence/colour/messages/I0022-colour-description-added.xml";

    private static final String I0022_COLOUR_DESCRIPTION_REMOVED = "referencedata/persistence/colour/messages/I0022-colour-description-removed.xml";


    private static final String RESULT_COLOUR_DEFAULT = "referencedata/persistence/colour/results/result-colour-default.json";

    private static final String RESULT_COLOUR_GROUP_ADDED = "referencedata/persistence/colour/results/result-colour-group-added.json";

    private static final String RESULT_COLOUR_GROUP_REMOVED = "referencedata/persistence/colour/results/result-colour-group-removed.json";

    private static final String RESULT_COLOUR_GROUP_DESCRIPTION_CHANGED = "referencedata/persistence/colour/results/result-colour-group-description-changed.json";

    private static final String RESULT_COLOUR_GROUP_DESCRIPTION_ADDED = "referencedata/persistence/colour/results/result-colour-group-description-added.json";

    private static final String RESULT_COLOUR_ADDED = "referencedata/persistence/colour/results/result-colour-added.json";

    private static final String RESULT_COLOUR_REMOVED = "referencedata/persistence/colour/results/result-colour-removed.json";

    private static final String RESULT_COLOUR_DESCRIPTION_CHANGED = "referencedata/persistence/colour/results/result-colour-description-changed.json";

    private static final String RESULT_COLOUR_DESCRIPTION_ADDED = "referencedata/persistence/colour/results/result-colour-description-added.json";

    private static final String RESULT_COLOUR_DESCRIPTION_REMOVED = "referencedata/persistence/colour/results/result-colour-description-removed.json";

    @Autowired
    private ColourRepository colourRepository;

	@Override
	protected MongoRepository<ColourGroup, String> getRepository() {
		return colourRepository;
	}

	@Override
	protected Class<ColourGroup[]> getResultArrayClass() {
		return ColourGroup[].class;
	}

    @Test
    public void shouldNotProcessMessageWithOnlyUnknownDocType() throws Exception {
        sendAndProcess(I0022_COLOUR_UNKNOWN_TYPE);
        assertNoDataSaved();

        stopResendingErroredMessages();
    }

    @Test
    public void shouldNotProcessMessageWithAdditionalUnknownDocType() throws Exception {

        sendAndProcess(I0022_COLOUR_DEFAULT_WITH_UNKNOWN_TYPE);
        assertNoDataSaved();

        stopResendingErroredMessages();
	}

    @Test
    public void shouldNotProcessMessageWithMixedKnownDocType() throws Exception {
        sendAndProcess(I0022_COLOUR_DEFAULT_WITH_MIXED_TYPE);
        assertNoDataSaved();

        stopResendingErroredMessages();
    }

    @Test
    public void shouldAddColours() throws Exception {
        sendAndAssertDefaultMessage();
    }

    private void sendAndAssertDefaultMessage() throws Exception {
        sendAndProcess(I0022_COLOUR_DEFAULT);
        assertResultsAreAs(RESULT_COLOUR_DEFAULT);

    }

    @Test
    public void shouldIgnoreWhitespaces() throws Exception {
        sendAndProcess(I0022_COLOUR_DEFAULT_WITH_WHITESPACE);
        assertResultsAreAs(RESULT_COLOUR_DEFAULT);
    }

    @Test
    public void shouldAddColourGroups() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMessage();

        sendAndProcess(I0022_COLOUR_GROUP_ADDED);
        assertResultsAreAs(RESULT_COLOUR_GROUP_ADDED);
    }

    @Test
    public void shouldRemoveColourGroups() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMessage();

        sendAndProcess(I0022_COLOUR_GROUP_REMOVED);
        assertResultsAreAs(RESULT_COLOUR_GROUP_REMOVED);
    }

    @Test
    public void shouldChangeColourGroupDescription() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMessage();

        sendAndProcess(I0022_COLOUR_GROUP_DESCRIPTION_CHANGED);
        assertResultsAreAs(RESULT_COLOUR_GROUP_DESCRIPTION_CHANGED);
    }

    @Test
    public void shouldAddColourGroupDescription() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMessage();

        sendAndProcess(I0022_COLOUR_GROUP_DESCRIPTION_ADDED);
        assertResultsAreAs(RESULT_COLOUR_GROUP_DESCRIPTION_ADDED);
    }

    @Test
    public void shouldRemoveColourGroupDescription() throws Exception {
		sendAndProcess(I0022_COLOUR_GROUP_DESCRIPTION_ADDED);
		assertResultsAreAs(RESULT_COLOUR_GROUP_DESCRIPTION_ADDED);

        prepareForNextMessage();

        sendAndAssertDefaultMessage();
    }

    @Test
    public void shouldAddColour() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMessage();

        sendAndProcess(I0022_COLOUR_ADDED);
        assertResultsAreAs(RESULT_COLOUR_ADDED);
    }

    @Test
    public void shouldRemoveColour() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMessage();

        sendAndProcess(I0022_COLOUR_REMOVED);
        assertResultsAreAs(RESULT_COLOUR_REMOVED);
    }

    @Test
    public void shouldChangeColourDescription() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMessage();

        sendAndProcess(I0022_COLOUR_DESCRIPTION_CHANGED);
        assertResultsAreAs(RESULT_COLOUR_DESCRIPTION_CHANGED);
    }

    @Test
    public void shouldAddColourDescription() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMessage();

        sendAndProcess(I0022_COLOUR_DESCRIPTION_ADDED);
        assertResultsAreAs(RESULT_COLOUR_DESCRIPTION_ADDED);
    }

    @Test
    public void shouldRemoveColourDescription() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMessage();

        sendAndProcess(I0022_COLOUR_DESCRIPTION_REMOVED);
        assertResultsAreAs(RESULT_COLOUR_DESCRIPTION_REMOVED);
    }

}

