package com.marksandspencer.extractor.referencedata;

import com.marksandspencer.extractor.domain.event.ReferenceDataDeltaEvent;
import com.marksandspencer.extractor.repository.referencedata.event.FailedReferenceDataDeltaEventRepository;
import com.marksandspencer.extractor.scheduler.FailedEventReprocessor;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.listener.ContainerProperties;
import org.springframework.kafka.listener.KafkaMessageListenerContainer;
import org.springframework.kafka.listener.MessageListener;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.ContainerTestUtils;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.io.IOException;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static com.marksandspencer.extractor.factory.events.ReferenceDataDeltaEventFactory.buildColourReferenceDataDeltaEvent;
import static com.marksandspencer.extractor.factory.events.ReferenceDataDeltaEventFactory.buildPrimarySizeReferenceDataDeltaEvent;
import static com.marksandspencer.extractor.factory.events.ReferenceDataDeltaEventFactory.buildSecondarySizeReferenceDataDeltaEvent;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("acceptanceTest")
@DirtiesContext
@EmbeddedKafka(topics = {"sample-topic"})
@TestPropertySource(properties = {"kafka.bootstrap-server=${spring.embedded.kafka.brokers}"})
public class FailedReferenceDataDeltaEventsProcessorAcceptanceTest {

    private static KafkaMessageListenerContainer<String, String> referenceDataDeltaEventListenerContainer;

    @Autowired
    public EmbeddedKafkaBroker embeddedKafka;

    @Autowired
    FailedEventReprocessor failedEventReprocessor;

    @Value("${kafka.referenceDataDeltaEvent.topic}")
    private String referenceDataDeltaEventTopic;

    @Value("${scheduler.delay.failedReferenceDataDeltaEventReprocessor}")
    private String failedReferenceDataDeltaEventReprocessorDelay;

    @Autowired
    private FailedReferenceDataDeltaEventRepository failedReferenceDataDeltaEventRepository;

    @BeforeAll
    public static void setUpBeforeClass() {
        System.setProperty("appender", "logstashConsoleAppender");
        System.setProperty("elasticSearchUrl", "");
    }

    @BeforeEach
    public void buildTestFixure() {
        ReferenceDataDeltaEvent primarySizeReferenceDataDeltaEvent = buildPrimarySizeReferenceDataDeltaEvent();
        ReferenceDataDeltaEvent secondarySizeReferenceDataDeltaEvent = buildSecondarySizeReferenceDataDeltaEvent();
        ReferenceDataDeltaEvent colourReferenceDataDeltaEvent = buildColourReferenceDataDeltaEvent();
        failedReferenceDataDeltaEventRepository.save(primarySizeReferenceDataDeltaEvent);
        failedReferenceDataDeltaEventRepository.save(secondarySizeReferenceDataDeltaEvent);
        failedReferenceDataDeltaEventRepository.save(colourReferenceDataDeltaEvent);
    }

    @Test
    public void shouldReprocessFailedEvents() throws Exception {
        final BlockingQueue<ConsumerRecord<String, String>> referenceDataDeltaEventRecords = new LinkedBlockingQueue<>();
        createKafkaConsumer("reference_data_delta_consumer_group", referenceDataDeltaEventRecords);
        failedEventReprocessor.reprocessFailedReferenceDataDeltaEvents();
        pollKafkaTopicAndAssertEventData(referenceDataDeltaEventRecords);
    }

    private void createKafkaConsumer(final String consumerGroup, final BlockingQueue<ConsumerRecord<String, String>> referenceDataDeltaEventRecords) throws Exception {
        final Map<String, Object> consumerProps = KafkaTestUtils.consumerProps(consumerGroup, "false", embeddedKafka);
        final DefaultKafkaConsumerFactory<String, String> consumerFactory = new DefaultKafkaConsumerFactory<>(consumerProps);
        ContainerProperties containerProperties = new ContainerProperties(referenceDataDeltaEventTopic);
        referenceDataDeltaEventListenerContainer = new KafkaMessageListenerContainer<>(consumerFactory, containerProperties);
        referenceDataDeltaEventListenerContainer.setupMessageListener((MessageListener<String, String>) record -> referenceDataDeltaEventRecords.add(record));
        referenceDataDeltaEventListenerContainer.start();
        ContainerTestUtils.waitForAssignment(referenceDataDeltaEventListenerContainer, 1);
    }

    private void pollKafkaTopicAndAssertEventData(final BlockingQueue<ConsumerRecord<String, String>> ReferenceDataDeltaEventRecords) throws InterruptedException, IOException {
        ConsumerRecord<String, String> receivedReferenceDataDeltaEvent = ReferenceDataDeltaEventRecords.poll(1, TimeUnit.SECONDS);
        assertNotNull(receivedReferenceDataDeltaEvent, "Reference Data delta event not sent");
        assertEquals(Collections.emptyList(), failedReferenceDataDeltaEventRepository.findAll(), "Reprocessed event not deleted from db");
    }

}