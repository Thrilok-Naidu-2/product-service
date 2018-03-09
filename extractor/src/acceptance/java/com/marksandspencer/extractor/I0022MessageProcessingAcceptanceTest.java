package com.marksandspencer.extractor;


import com.marksandspencer.extractor.configuration.TestMqConfig;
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
import org.springframework.jms.annotation.EnableJms;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import javax.inject.Inject;
import java.util.concurrent.TimeUnit;

import static java.util.Arrays.asList;
import static org.awaitility.Awaitility.await;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest (webEnvironment = RANDOM_PORT, properties = {"spring.artemis.mode=embedded"} )
@EnableAutoConfiguration
@ActiveProfiles("acceptanceTest")
@EnableJms
@DirtiesContext
public class I0022MessageProcessingAcceptanceTest {

    private static final String I0022_COLOURS = "I022-color.xml";

	private static final String I0022_PRIMARY_SIZE = "I022-size1.xml";

	private static final String I0022_SECONDARY_SIZE = "I022-size2.xml";

    @Autowired
    private JmsTemplate jmsTemplate;

    @Autowired
    private M030Service m030Service;

    @Inject
    private TestMqConfig testConfig;

    @Value("${mq.queue}")
    private String queue;

    @Before
    public void setup() {
        setUpM30Records();
    }

    @After
    public void tearDown() throws Exception {
    }

    @AfterClass
    public static void tearDownAfterClass() {
        Hystrix.reset();
    }

    @Test
    public void sendAndProcessColoursMessage() throws Exception {
        sendAndAssertMessage(I0022_COLOURS);
    }

    @Test
    public void sendAndProcessPrimarySize() throws Exception {
        sendAndAssertMessage(I0022_PRIMARY_SIZE);
    }

    @Test
    public void sendAndProcessSecondarySize() throws Exception {
        sendAndAssertMessage(I0022_SECONDARY_SIZE);
    }

    private void sendAndAssertMessage(String messageFile) throws Exception {
        String fileContent = FileUtils.readFile(messageFile);

        jmsTemplate.convertAndSend(queue, fileContent);

        waitForCompletion(5000, 5000);
    }

    private void waitForCompletion(int sendMessageDelay, int receiveMessageDelay ) throws InterruptedException {
        await().atMost(sendMessageDelay, TimeUnit.MILLISECONDS)
                .until(testConfig::hasReceivedMessages);
        Thread.sleep(receiveMessageDelay);  //additional wait for messages to be processed and database populated
    }

    private void setUpM30Records() {
        M030.M030Record english = new M030.M030Record();
        english.setLangKeyOneChar("E");
        english.setLangKeyTwoChar("EN");
        english.setLangKeyThreeChar("ENG");

        m030Service.save(asList(english));
    }

}

