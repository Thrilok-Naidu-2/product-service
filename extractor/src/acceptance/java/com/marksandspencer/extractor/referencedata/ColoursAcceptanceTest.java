package com.marksandspencer.extractor.referencedata;


import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.repository.ColourRepository;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.data.mongodb.repository.MongoRepository;

@EnableAutoConfiguration
public class ColoursAcceptanceTest extends AbstractReferenceDataAcceptanceTest<ColourGroup> {

    private static final String I0022_COLOUR_DEFAULT = "referencedata/colour/messages/I0022-colour-default.xml";

    private static final String I0022_COLOUR_DEFAULT_OTHER_MESSAGE_TYPE = "referencedata/colour/messages/I0022-colour-other-message-type.xml";

    private static final String I0022_COLOUR_DEFAULT_WITH_WHITESPACE = "referencedata/colour/messages/I0022-colour-with-whitespace.xml";

    private static final String I0022_COLOUR_GROUP_ADDED = "referencedata/colour/messages/I0022-colour-group-added.xml";

    private static final String I0022_COLOUR_GROUP_REMOVED = "referencedata/colour/messages/I0022-colour-group-removed.xml";

    private static final String I0022_COLOUR_GROUP_DESCRIPTION_CHANGED = "referencedata/colour/messages/I0022-colour-group-description-changed.xml";

    private static final String I0022_COLOUR_GROUP_DESCRIPTION_ADDED = "referencedata/colour/messages/I0022-colour-group-description-added.xml";

    private static final String I0022_COLOUR_GROUP_DESCRIPTION_REMOVED = "referencedata/colour/messages/I0022-colour-group-description-removed.xml";

    private static final String I0022_COLOUR_ADDED = "referencedata/colour/messages/I0022-colour-added.xml";

    private static final String I0022_COLOUR_REMOVED = "referencedata/colour/messages/I0022-colour-removed.xml";

    private static final String I0022_COLOUR_DESCRIPTION_CHANGED = "referencedata/colour/messages/I0022-colour-description-changed.xml";

    private static final String I0022_COLOUR_DESCRIPTION_ADDED = "referencedata/colour/messages/I0022-colour-description-added.xml";

    private static final String I0022_COLOUR_DESCRIPTION_REMOVED = "referencedata/colour/messages/I0022-colour-description-removed.xml";


    private static final String RESULT_COLOUR_DEFAULT = "referencedata/colour/results/result-colour-default.json";

    private static final String RESULT_COLOUR_GROUP_ADDED = "referencedata/colour/results/result-colour-group-added.json";

    private static final String RESULT_COLOUR_GROUP_REMOVED = "referencedata/colour/results/result-colour-group-removed.json";

    private static final String RESULT_COLOUR_GROUP_DESCRIPTION_CHANGED = "referencedata/colour/results/result-colour-group-description-changed.json";

    private static final String RESULT_COLOUR_GROUP_DESCRIPTION_ADDED = "referencedata/colour/results/result-colour-group-description-added.json";

    private static final String RESULT_COLOUR_GROUP_DESCRIPTION_REMOVED = "referencedata/colour/results/result-colour-group-description-removed.json";

    private static final String RESULT_COLOUR_ADDED = "referencedata/colour/results/result-colour-added.json";

    private static final String RESULT_COLOUR_REMOVED = "referencedata/colour/results/result-colour-removed.json";

    private static final String RESULT_COLOUR_DESCRIPTION_CHANGED = "referencedata/colour/results/result-colour-description-changed.json";

    private static final String RESULT_COLOUR_DESCRIPTION_ADDED = "referencedata/colour/results/result-colour-description-added.json";

    private static final String RESULT_COLOUR_DESCRIPTION_REMOVED = "referencedata/colour/results/result-colour-description-removed.json";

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
    public void shouldAddColours() throws Exception {
        sendAndAssertDefaultMessage();
    }

    private void sendAndAssertDefaultMessage() throws Exception {
        sendAndProcess(I0022_COLOUR_DEFAULT);
        assertResultsAreAs(RESULT_COLOUR_DEFAULT);

    }

    @Test
    public void shouldAddColours_otherMessageType() throws Exception {
        sendAndProcess(I0022_COLOUR_DEFAULT_OTHER_MESSAGE_TYPE);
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
        sendAndAssertDefaultMessage();

        prepareForNextMessage();

        sendAndProcess(I0022_COLOUR_GROUP_DESCRIPTION_REMOVED);
        assertResultsAreAs(RESULT_COLOUR_GROUP_DESCRIPTION_REMOVED);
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

    @Test
    public void shouldTrimWhiteSpaces() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMessage();

        sendAndProcess(I0022_COLOUR_DESCRIPTION_REMOVED);
        assertResultsAreAs(RESULT_COLOUR_DESCRIPTION_REMOVED);
    }

}

