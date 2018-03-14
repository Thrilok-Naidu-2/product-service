package com.marksandspencer.extractor.referencedata;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.mq.MqListener;
import com.marksandspencer.extractor.repository.ColourRepository;
import com.marksandspencer.extractor.repository.PrimarySizeRepository;
import com.marksandspencer.extractor.repository.SecondarySizeRepository;
import com.marksandspencer.utils.files.FileUtils;
import com.marksandspencer.utils.middleware.domain.M030;
import com.marksandspencer.utils.middleware.service.M030Service;
import com.netflix.hystrix.Hystrix;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.jms.annotation.EnableJms;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import static java.util.Arrays.asList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest (webEnvironment = RANDOM_PORT, properties = {"spring.artemis.mode=embedded"} )
@EnableAutoConfiguration
@ActiveProfiles("acceptanceTest")
@EnableJms
@DirtiesContext
public class I0022AllProcessingAcceptanceTest {

    private static final String I0022_COLOUR_DEFAULT = "referencedata/messages/I0022-colour-default.xml";

    private static final String I0022_COLOUR_DEFAULT_OTHER_MESSAGE_TYPE = "referencedata/messages/I0022-colour-other-message-type.xml";

    private static final String I0022_COLOUR_DEFAULT_WITH_WHITESPACE = "referencedata/messages/I0022-colour-with-whitespace.xml";

    private static final String I0022_COLOUR_GROUP_ADDED = "referencedata/messages/I0022-colour-group-added.xml";

    private static final String I0022_COLOUR_GROUP_REMOVED = "referencedata/messages/I0022-colour-group-removed.xml";

    private static final String I0022_COLOUR_GROUP_DESCRIPTION_CHANGED = "referencedata/messages/I0022-colour-group-description-changed.xml";

    private static final String I0022_COLOUR_GROUP_DESCRIPTION_ADDED = "referencedata/messages/I0022-colour-group-description-added.xml";

    private static final String I0022_COLOUR_GROUP_DESCRIPTION_REMOVED = "referencedata/messages/I0022-colour-group-description-removed.xml";

    private static final String I0022_COLOUR_ADDED = "referencedata/messages/I0022-colour-added.xml";

    private static final String I0022_COLOUR_REMOVED = "referencedata/messages/I0022-colour-removed.xml";

    private static final String I0022_COLOUR_DESCRIPTION_CHANGED = "referencedata/messages/I0022-colour-description-changed.xml";

    private static final String I0022_COLOUR_DESCRIPTION_ADDED = "referencedata/messages/I0022-colour-description-added.xml";

    private static final String I0022_COLOUR_DESCRIPTION_REMOVED = "referencedata/messages/I0022-colour-description-removed.xml";


    private static final String RESULT_COLOUR_DEFAULT = "referencedata/results/result-colour-default.json";

    private static final String RESULT_COLOUR_GROUP_ADDED = "referencedata/results/result-colour-group-added.json";

    private static final String RESULT_COLOUR_GROUP_REMOVED = "referencedata/results/result-colour-group-removed.json";

    private static final String RESULT_COLOUR_GROUP_DESCRIPTION_CHANGED = "referencedata/results/result-colour-group-description-changed.json";

    private static final String RESULT_COLOUR_GROUP_DESCRIPTION_ADDED = "referencedata/results/result-colour-group-description-added.json";

    private static final String RESULT_COLOUR_GROUP_DESCRIPTION_REMOVED = "referencedata/results/result-colour-group-description-removed.json";

    private static final String RESULT_COLOUR_ADDED = "referencedata/results/result-colour-added.json";

    private static final String RESULT_COLOUR_REMOVED = "referencedata/results/result-colour-removed.json";

    private static final String RESULT_COLOUR_DESCRIPTION_CHANGED = "referencedata/results/result-colour-description-changed.json";

    private static final String RESULT_COLOUR_DESCRIPTION_ADDED = "referencedata/results/result-colour-description-added.json";

    private static final String RESULT_COLOUR_DESCRIPTION_REMOVED = "referencedata/results/result-colour-description-removed.json";


    private static final String I0022_PRIMARY_SIZE = "referencedata/I022-size1.xml";

    private static final String I0022_SECONDARY_SIZE = "referencedata/I022-size2.xml";

    @Autowired
    private MqListener mqListener;

    @Autowired
    private JmsTemplate jmsTemplate;

    @Autowired
    private M030Service m030Service;

    @Autowired
    private ColourRepository colourRepository;

    @Autowired
    private PrimarySizeRepository primarySizeRepository;

    @Autowired
    private SecondarySizeRepository secondarySizeRepository;

    @Value("${mq.queue}")
    private String queue;

    private boolean messageReceived = false;

    private Consumer<String> finishedCallback = this::mqMessageReceived;

    @Before
    public void setup() {
        setUpM30Records();
        mqListener.addFinishedCallback(finishedCallback);
    }

    @After
    public void tearDown() {
        colourRepository.deleteAll();
        primarySizeRepository.deleteAll();
        secondarySizeRepository.deleteAll();
        mqListener.removeFinishedCallback(finishedCallback);
        resetMessages();
    }

    @AfterClass
    public static void tearDownAfterClass() {
        Hystrix.reset();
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

    @Test
    public void processPrimarySize() throws Exception {
        sendAndAssertPrimarySizeMessage(I0022_PRIMARY_SIZE, 0, 24);
    }

    @Test
    public void processSecondarySize() throws Exception {
        sendAndAssertSecondarySizeMessage(I0022_SECONDARY_SIZE, 0, 4);
    }

    private void sendAndAssertColourMessage(String messageFile, int expectedCountBefore, int expectedCountAfter) throws Exception {
        sendAndAssert(messageFile, colourRepository, expectedCountBefore, expectedCountAfter);
    }

    private void sendAndAssertPrimarySizeMessage(String messageFile, int expectedCountBefore, int expectedCountAfter) throws Exception {
        sendAndAssert(messageFile, primarySizeRepository, expectedCountBefore, expectedCountAfter);
    }

    private void sendAndAssertSecondarySizeMessage(String messageFile, int expectedCountBefore, int expectedCountAfter) throws Exception {
        sendAndAssert(messageFile, secondarySizeRepository, expectedCountBefore, expectedCountAfter);
    }

    private void sendAndAssert(String messageFile, MongoRepository repository, int expectedCountBefore, int expectedCountAfter) throws Exception {
        long countBefore = repository.count();
        assertEquals(expectedCountBefore, countBefore);

        sendAndProcess(messageFile);

        long countAfter = repository.count();
        assertEquals(expectedCountAfter, countAfter);
    }

    private void sendAndProcess(String messageFile) throws Exception {
        String fileContent = FileUtils.readFile(messageFile);

        jmsTemplate.convertAndSend(queue, fileContent);

        waitForCompletion(10000);
    }

    private void waitForCompletion(int sendMessageDelay) {
        await().atMost(sendMessageDelay, TimeUnit.MILLISECONDS)
                .until(this::hasMessageReceived);
    }

    private void setUpM30Records() {
        M030.M030Record english = new M030.M030Record();
        english.setLangKeyOneChar("E");
        english.setLangKeyTwoChar("EN");
        english.setLangKeyThreeChar("ENG");

        M030.M030Record french = new M030.M030Record();
        french.setLangKeyOneChar("F");
        french.setLangKeyTwoChar("FR");
        french.setLangKeyThreeChar("FRE");

        m030Service.save(asList(english, french));
    }

    private void mqMessageReceived(String messageId) {
        messageReceived = true;
    }

    private boolean hasMessageReceived() {
        return messageReceived;
    }

    private void resetMessages() {
        messageReceived = false;
    }

    private List<ColourGroup> getResults() {
        return colourRepository.findAll();
    }

    private void assertResultsAreAs(String jsonFileName) throws URISyntaxException, IOException {
        List<ColourGroup> results = getResults();

        ObjectMapper mapper = new ObjectMapper();

        URL resource = this.getClass().getClassLoader().getResource(jsonFileName);

        List<ColourGroup> expected = asList(mapper.readValue(new File(resource.toURI()), ColourGroup[].class));

        assertEquals(expected, results);

        results.forEach(cg -> assertThat(cg.getLastUpdated()).isNotNull());
    }

    private void prepareForNextMessage() {
        resetMessages();
        assertTrue(colourRepository.count() > 0);
    }


    //Left here because very useful when adding new testcases
    private String getResultAsJson() throws JsonProcessingException {
        return asJson(getResults());
    }

    private String asJson(List<ColourGroup> response) throws JsonProcessingException {
        return new ObjectMapper().writeValueAsString(response);
    }

}

