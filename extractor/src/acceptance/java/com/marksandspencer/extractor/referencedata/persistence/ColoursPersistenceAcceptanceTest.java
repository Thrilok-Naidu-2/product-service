package com.marksandspencer.extractor.referencedata.persistence;


import com.marksandspencer.extractor.domain.persistence.referencedata.Colour;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.factory.ProductFactory;
import com.marksandspencer.extractor.referencedata.AbstractReferenceDataAcceptanceTest;
import com.marksandspencer.extractor.repository.referencedata.ColourRepository;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Arrays;

import static junit.framework.TestCase.assertNotNull;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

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

    private final String PRODUCT_REFERENCEDATA_COLOUR = ProductFactory.getI022Message_colourCompleteMessage();

    private  final String i0022Message_colourOutOfSequenceMessage = "referencedata/persistence/colour/messages/I0022_colourOutOfSequence.xml";
    ;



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
    public void shouldNotProcessMessageWithOnlyUnknownDocType() throws Exception {
        sendAndProcessMqMessage(I0022_COLOUR_UNKNOWN_TYPE);
        assertNoReferenceDataSaved();

        stopResendingErroredMqMessages();
    }

    @Test
    public void shouldNotProcessMessageWithAdditionalUnknownDocType() throws Exception {

        sendAndProcessMqMessage(I0022_COLOUR_DEFAULT_WITH_UNKNOWN_TYPE);
        assertNoReferenceDataSaved();

        stopResendingErroredMqMessages();
	}

    @Test
    public void shouldNotProcessMessageWithMixedKnownDocType() throws Exception {
        sendAndProcessMqMessage(I0022_COLOUR_DEFAULT_WITH_MIXED_TYPE);
        assertNoReferenceDataSaved();

        stopResendingErroredMqMessages();
    }

    @Test
    public void shouldNotProcessMessageThatIsOlderThanProductReferenceDataRecordInDb() throws Exception {
        insertNewColourReferenceData();
        sendOutOfSequenceMessageAndAssertNoUpdate();
    }

    public void insertNewColourReferenceData() throws Exception {
        assertEquals(0, colourRepository.count());

        jmsTemplate.convertAndSend(queue, PRODUCT_REFERENCEDATA_COLOUR);
        waitForCompletion(5000);

        System.out.println("colourRepository.count()------" + colourRepository.count());
        assertEquals(2, colourRepository.count());

        ColourGroup colourGroup = colourRepository.findOne("000031");
        assertTrue(colourGroup.getColours().contains(new Colour("G3", Arrays.asList(new ColourDescription("EN", "DARK LILAC", "000584")))));
    }

    public void sendOutOfSequenceMessageAndAssertNoUpdate() throws Exception {
        jmsTemplate.convertAndSend(queue, i0022Message_colourOutOfSequenceMessage);
        waitForCompletion(5000);

        assertEquals(2, colourRepository.count());

        ColourGroup colourGroup1 = colourRepository.findOne("000031");
        assertNotNull(colourGroup1);
        ColourGroup colourGroup2 = colourRepository.findOne("000002");
        assertNotNull(colourGroup1);
        ColourGroup colourGroup3 = colourRepository.findOne("000001");
        assertNotNull(colourGroup1);

    }

    @Test
    public void shouldAddColours() throws Exception {
        sendAndAssertDefaultMessage();
    }

    private void sendAndAssertDefaultMessage() throws Exception {
        sendAndProcessMqMessage(I0022_COLOUR_DEFAULT);
        assertReferenceDataIsAs(RESULT_COLOUR_DEFAULT);

    }

    @Test
    public void shouldIgnoreWhitespaces() throws Exception {
        sendAndProcessMqMessage(I0022_COLOUR_DEFAULT_WITH_WHITESPACE);
        assertReferenceDataIsAs(RESULT_COLOUR_DEFAULT);
    }

    @Test
    public void shouldAddColourGroups() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMqMessage();

        sendAndProcessMqMessage(I0022_COLOUR_GROUP_ADDED);
        assertReferenceDataIsAs(RESULT_COLOUR_GROUP_ADDED);
    }

    @Test
    public void shouldRemoveColourGroups() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMqMessage();

        sendAndProcessMqMessage(I0022_COLOUR_GROUP_REMOVED);
        assertReferenceDataIsAs(RESULT_COLOUR_GROUP_REMOVED);
    }

    @Test
    public void shouldChangeColourGroupDescription() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMqMessage();

        sendAndProcessMqMessage(I0022_COLOUR_GROUP_DESCRIPTION_CHANGED);
        assertReferenceDataIsAs(RESULT_COLOUR_GROUP_DESCRIPTION_CHANGED);
    }

    @Test
    public void shouldAddColourGroupDescription() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMqMessage();

        sendAndProcessMqMessage(I0022_COLOUR_GROUP_DESCRIPTION_ADDED);
        assertReferenceDataIsAs(RESULT_COLOUR_GROUP_DESCRIPTION_ADDED);
    }

    @Test
    public void shouldRemoveColourGroupDescription() throws Exception {
		sendAndProcessMqMessage(I0022_COLOUR_GROUP_DESCRIPTION_ADDED);
		assertReferenceDataIsAs(RESULT_COLOUR_GROUP_DESCRIPTION_ADDED);

        prepareForNextMqMessage();

        sendAndAssertDefaultMessage();
    }

    @Test
    public void shouldAddColour() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMqMessage();

        sendAndProcessMqMessage(I0022_COLOUR_ADDED);
        assertReferenceDataIsAs(RESULT_COLOUR_ADDED);
    }

    @Test
    public void shouldRemoveColour() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMqMessage();

        sendAndProcessMqMessage(I0022_COLOUR_REMOVED);
        assertReferenceDataIsAs(RESULT_COLOUR_REMOVED);
    }

    @Test
    public void shouldChangeColourDescription() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMqMessage();

        sendAndProcessMqMessage(I0022_COLOUR_DESCRIPTION_CHANGED);
        assertReferenceDataIsAs(RESULT_COLOUR_DESCRIPTION_CHANGED);
    }

    @Test
    public void shouldAddColourDescription() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMqMessage();

        sendAndProcessMqMessage(I0022_COLOUR_DESCRIPTION_ADDED);
        assertReferenceDataIsAs(RESULT_COLOUR_DESCRIPTION_ADDED);
    }

    @Test
    public void shouldRemoveColourDescription() throws Exception {
        sendAndAssertDefaultMessage();

        prepareForNextMqMessage();

        sendAndProcessMqMessage(I0022_COLOUR_DESCRIPTION_REMOVED);
        assertReferenceDataIsAs(RESULT_COLOUR_DESCRIPTION_REMOVED);
    }

}

