package com.marksandspencer.extractor.referencedata;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.domain.persistence.referencedata.ProductReferenceData;
import com.marksandspencer.extractor.mq.MqListener;
import com.marksandspencer.utils.files.FileUtils;
import com.marksandspencer.utils.middleware.domain.M030;
import com.marksandspencer.utils.middleware.service.M030Service;
import com.netflix.hystrix.Hystrix;
import org.apache.activemq.artemis.core.server.embedded.EmbeddedActiveMQ;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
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
@ActiveProfiles("acceptanceTest")
@EnableJms
@DirtiesContext
public abstract class AbstractReferenceDataAcceptanceTest<T extends ProductReferenceData> {

    protected static final int MAX_WAIT_FOR_MESSAGE_PROCESSING = 10000;

    @Autowired
    protected MqListener mqListener;

    @Autowired
    protected JmsTemplate jmsTemplate;

    @Autowired
    protected M030Service m030Service;

    @Autowired
    private EmbeddedActiveMQ embeddedActiveMQ;

    protected MongoRepository<T, String> repository;

    protected abstract MongoRepository<T, String> getRepository();

    protected abstract Class<T[]> getResultArrayClass();

    @Value("${mq.queue}")
    protected String queue;

    protected boolean messageReceived = false;

    protected Consumer<String> finishedCallback = this::mqMessageReceived;

    protected Class<T[]> resultArrayClass;

    @Before
    public void setup() {
        setUpM30Records();
        mqListener.addFinishedCallback(finishedCallback);
        repository = getRepository();
        resultArrayClass = getResultArrayClass();
    }

    @After
    public void tearDown() {
        repository.deleteAll();
        mqListener.removeFinishedCallback(finishedCallback);
        resetMessages();
    }

    @AfterClass
    public static void tearDownAfterClass() {
        Hystrix.reset();
    }


    protected void sendAndProcess(String messageFile) throws Exception {
        String fileContent = FileUtils.readFile(messageFile);

        jmsTemplate.convertAndSend(queue, fileContent);

        waitForCompletion(MAX_WAIT_FOR_MESSAGE_PROCESSING);
    }

    protected void waitForCompletion(int sendMessageDelay) {
        await().atMost(sendMessageDelay, TimeUnit.MILLISECONDS)
                .until(this::hasMessageReceived);
    }

    protected void setUpM30Records() {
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

    protected void mqMessageReceived(String messageId) {
        messageReceived = true;
    }

    protected boolean hasMessageReceived() {
        return messageReceived;
    }

    protected void resetMessages() {
        messageReceived = false;
    }

    protected List<T> getResults() {
        return repository.findAll();
    }

    protected void assertResultsAreAs(String jsonFileName) throws URISyntaxException, IOException {
        List<T> results = getResults();

        ObjectMapper mapper = new ObjectMapper();

        URL resource = this.getClass().getClassLoader().getResource(jsonFileName);

        List<T> expected = (List<T>) asList(mapper.readValue(new File(resource.toURI()), resultArrayClass));

        assertEquals(expected, results);

        results.forEach(cg -> assertThat(cg.getLastUpdated()).isNotNull());
    }

    protected void assertNoDataSaved() {
        assertEquals(0, repository.count());
    }

    protected void prepareForNextMessage() {
        resetMessages();
        assertTrue(repository.count() > 0);
    }


    //Left here because very useful when adding new testcases
    protected String getResultAsJson() throws JsonProcessingException {
        return asJson(getResults());
    }

    protected String asJson(List<T> response) throws JsonProcessingException {
        return new ObjectMapper().writeValueAsString(response);
    }

    /**
     * This is a workaround to stop re-sending messages that legitimately throw error during processing.
     * The broker re-sends them automatically that can effect the tests coming next since they may receive those messages that breaks those tests.
     * The ideal solution would be to configure the broker no to re-send failed messages but the way could not be found, during an allocated time.
     * If ever found, please replace the current solution with it.
     */
    protected void stopResendingErroredMessages() throws Exception {
        embeddedActiveMQ.stop();
        embeddedActiveMQ.start();
    }

}

