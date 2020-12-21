package com.marksandspencer.extractor.referencedata;

import com.marksandspencer.extensions.services.containers.KafkaContainerExtension;
import com.marksandspencer.extensions.services.containers.MongoContainerExtension;
import com.marksandspencer.extractor.domain.event.ReferenceDataDeltaEvent;
import com.marksandspencer.extractor.repository.referencedata.event.FailedReferenceDataDeltaEventRepository;
import com.marksandspencer.extractor.scheduler.FailedEventReprocessor;
//import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.common.TopicPartition;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.listener.KafkaMessageListenerContainer;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.io.IOException;
//import java.time.Duration;
import java.time.Duration;
import java.util.Collections;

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
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
public class FailedReferenceDataDeltaEventsProcessorAcceptanceTest {

    private static KafkaMessageListenerContainer<String, String> referenceDataDeltaEventListenerContainer;


    @Autowired
    FailedEventReprocessor failedEventReprocessor;

    @Value("${kafka.referenceDataDeltaEvent.topic}")
    private String referenceDataDeltaEventTopic;

    @Value("${scheduler.delay.failedReferenceDataDeltaEventReprocessor}")
    private String failedReferenceDataDeltaEventReprocessorDelay;

    @Autowired
    private FailedReferenceDataDeltaEventRepository failedReferenceDataDeltaEventRepository;

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();

    @RegisterExtension
    public static final KafkaContainerExtension KAFKA_CONTAINER_EXTENSION = new KafkaContainerExtension();

    @BeforeAll
    public static void setUpBeforeClass() {
        System.setProperty("appender", "logstashConsoleAppender");
        System.setProperty("elasticSearchUrl", "");
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
        System.setProperty("kafka.bootstrap-server", KAFKA_CONTAINER_EXTENSION.getBootstrapServer());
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

    //enable after the container test slowness issue is resolved in MFS-4483
     @Test
    public void shouldReprocessFailedEvents() throws Exception {

        Consumer<String, String> consumer = KAFKA_CONTAINER_EXTENSION.createConsumer();
        consumer.subscribe(Collections.singletonList(referenceDataDeltaEventTopic));
        failedEventReprocessor.reprocessFailedReferenceDataDeltaEvents();
        final int giveUp = 1;
        int noRecordsCount = 0;
        while (true) {
            final ConsumerRecords<String, String> receivedReferenceDataDeltaEvent = consumer.poll(Duration.ofMillis(1000));

            if (receivedReferenceDataDeltaEvent.count() == 0) {
                noRecordsCount++;
                if (noRecordsCount > giveUp) {
                    break;
                } else {
                    continue;
                }
            }

            pollKafkaTopicAndAssertEventData(receivedReferenceDataDeltaEvent);

            consumer.commitAsync();

        }
        consumer.close();

    }


    private void pollKafkaTopicAndAssertEventData(final ConsumerRecords<String, String> receivedReferenceDataDeltaEvent) throws InterruptedException, IOException {

        assertNotNull(receivedReferenceDataDeltaEvent.records(new TopicPartition(referenceDataDeltaEventTopic, 0)).get(0), "Reference Data delta event not sent");
        assertEquals(Collections.emptyList(), failedReferenceDataDeltaEventRepository.findAll(), "Reprocessed event not deleted from db");
    }

}
