package com.marksandspencer.extractor.referencedata;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.domain.persistence.referencedata.ProductReferenceData;
import com.marksandspencer.extractor.handler.referencedata.validate.ReferenceDataChangeValidator;
import com.marksandspencer.extractor.mq.MqListener;
import com.marksandspencer.utils.files.FileUtils;
import com.marksandspencer.utils.middleware.domain.M030;
import com.marksandspencer.utils.middleware.service.M030Service;
import org.apache.activemq.artemis.core.server.embedded.EmbeddedActiveMQ;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.jms.annotation.EnableJms;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.util.ReflectionUtils;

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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest (webEnvironment = RANDOM_PORT, properties = {"spring.artemis.mode=embedded"} )
@ActiveProfiles("acceptanceTest")
@EnableJms
@DirtiesContext
@EmbeddedKafka
@TestPropertySource(properties = {"kafka.bootstrap-server=${spring.embedded.kafka.brokers}", "referenceDataDelta.maxChangePercentage.colour=999", "referenceDataDelta.maxChangePercentage.primarySize=999", "referenceDataDelta.maxChangePercentage.secondarySize=999"})
public abstract class AbstractReferenceDataAcceptanceTest<T extends ProductReferenceData> {

    protected static final int MAX_WAIT_FOR_MQ_MESSAGE_PROCESSING = 30000;

    @Autowired
    ApplicationContext applicationContext;

    @Autowired
    protected MqListener mqListener;

    @Autowired
    protected JmsTemplate jmsTemplate;

    @Autowired
    protected M030Service m030Service;

    @Autowired
    private EmbeddedActiveMQ embeddedActiveMQ;

    protected MongoRepository<T, String> referenceDataRepository;

    protected abstract MongoRepository<T, String> getReferenceDataRepository();

    protected abstract Class<T[]> getReferenceDataArrayClass();

    @Autowired
    public EmbeddedKafkaBroker embeddedKafka;

    @Value("${mq.queue}")
    protected String queue;

    protected boolean mqMessageReceived = false;

    protected Consumer<String> mqMessageFinishedCallback = this::mqMessageReceived;

    protected Class<T[]> referenceDataArrayClass;

    @BeforeAll
    public static void setUpBeforeClass() {
        System.setProperty("appender", "logstashConsoleAppender");
        System.setProperty("elasticSearchUrl", "");
    }

    @BeforeEach
    public void setup() {
        setUpM30Records();
        mqListener.addFinishedCallback(mqMessageFinishedCallback);
        referenceDataRepository = getReferenceDataRepository();
        referenceDataArrayClass = getReferenceDataArrayClass();
    }

    @AfterEach
    public void tearDown() throws Exception {
        referenceDataRepository.deleteAll();
        mqListener.removeFinishedCallback(mqMessageFinishedCallback);
        resetMqMessages();
    }

    protected void sendAndProcessMqMessage(String messageFile) throws Exception {

        sendMqMessage(messageFile);

        waitForCompletion(MAX_WAIT_FOR_MQ_MESSAGE_PROCESSING);
    }

    protected void sendMqMessage(String messageFile) throws Exception {
        String fileContent = FileUtils.readFile(messageFile);

        jmsTemplate.convertAndSend(queue, fileContent);
    }

    protected void waitForCompletion(int sendMessageDelay) {
        await().atMost(sendMessageDelay, TimeUnit.MILLISECONDS)
                .until(this::hasMqMessageReceived);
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
        mqMessageReceived = true;
    }

    protected boolean hasMqMessageReceived() {
        return mqMessageReceived;
    }

    protected void resetMqMessages() {
        mqMessageReceived = false;
    }

    protected List<T> getReferenceData() {
        return referenceDataRepository.findAll();
    }

    protected void assertReferenceDataIsAs(String jsonFileName) throws URISyntaxException, IOException {
        List<T> referenceData = getReferenceData();

        ObjectMapper mapper = new ObjectMapper();

        URL resource = this.getClass().getClassLoader().getResource(jsonFileName);

        List<T> expected = (List<T>) asList(mapper.readValue(new File(resource.toURI()), referenceDataArrayClass));

        assertEquals(expected, referenceData);

        referenceData.forEach(cg -> assertThat(cg.getLastUpdated()).isNotNull());
    }

    protected void assertNoReferenceDataSaved() {
        assertEquals(0, referenceDataRepository.count());
    }

    protected void prepareForNextMqMessage() {
        resetMqMessages();
        assertTrue(referenceDataRepository.count() > 0);
    }

    //Left here because very useful when adding new testcases
    protected String getReferenceDataAsJson() throws JsonProcessingException {
        return asJson(getReferenceData());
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
    protected void stopResendingErroredMqMessages() throws Exception {
        embeddedActiveMQ.stop();
        embeddedActiveMQ.start();
    }

    protected void setDeltaMaxChangePercentage(int thresholdPercentage, Class referenceDataChangeValidator) throws NoSuchFieldException {
        ReflectionUtils.setField(ReferenceDataChangeValidator.class.getField("maxChangePercentage"), applicationContext.getBean(referenceDataChangeValidator), thresholdPercentage);
    }

    protected void setProductMaxChangePercentage(int thresholdPercentage, Class referenceDataChangeValidator) throws NoSuchFieldException {
        ReflectionUtils.setField(ReferenceDataChangeValidator.class.getField("maxProductChangePercentage"), applicationContext.getBean(referenceDataChangeValidator), thresholdPercentage);
    }
}