package com.marksandspencer.extractor;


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

import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import static java.util.Arrays.asList;
import static org.awaitility.Awaitility.await;
import static org.junit.Assert.assertEquals;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest (webEnvironment = RANDOM_PORT, properties = {"spring.artemis.mode=embedded"} )
@EnableAutoConfiguration
@ActiveProfiles("acceptanceTest")
@EnableJms
@DirtiesContext
public class I0022MessageProcessingAcceptanceTest {

    private static final String I0022_COLOURS_E = "I022-color.xml";

    private static final String I0022_COLOURS_B = "I022-color-2.xml";

    private static final String I0022_PRIMARY_SIZE = "I022-size1.xml";

	private static final String I0022_SECONDARY_SIZE = "I022-size2.xml";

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
        resetMessages();
        mqListener.removeFinishedCallback(finishedCallback);
    }

    @AfterClass
    public static void tearDownAfterClass() {
        Hystrix.reset();
    }

    @Test
    public void processColoursMessage_E() throws Exception {
        sendAndAssertColourMessage(I0022_COLOURS_E, 0, 59);
    }

    @Test
    public void processColoursMessage_B() throws Exception {
        sendAndAssertColourMessage(I0022_COLOURS_B, 0, 59);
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

        sendAndAssertMessage(messageFile);

        long countAfter = repository.count();
        assertEquals(expectedCountAfter, countAfter);
    }

    private void sendAndAssertMessage(String messageFile) throws Exception {
        String fileContent = FileUtils.readFile(messageFile);

        jmsTemplate.convertAndSend(queue, fileContent);

        waitForCompletion(10000);
    }

    private void waitForCompletion(int sendMessageDelay) throws InterruptedException {
        await().atMost(sendMessageDelay, TimeUnit.MILLISECONDS)
                .until(this::hasMessageReceived);
    }

    private void setUpM30Records() {
        M030.M030Record english = new M030.M030Record();
        english.setLangKeyOneChar("E");
        english.setLangKeyTwoChar("EN");
        english.setLangKeyThreeChar("ENG");

        m030Service.save(asList(english));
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

}

