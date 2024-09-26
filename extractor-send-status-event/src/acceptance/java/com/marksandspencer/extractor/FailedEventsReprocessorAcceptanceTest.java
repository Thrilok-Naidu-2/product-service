package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.event.ProductStatusEvent;
import com.marksandspencer.extractor.factory.ProductStatueEventFactory;
import com.marksandspencer.extractor.repository.FailedProductStatusEventRepository;
import com.marksandspencer.extractor.scheduler.FailedEventReprocessor;
import com.marksandspencer.test.utils.extensions.services.containers.KafkaContainerExtension;
import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.common.TopicPartition;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.io.IOException;
import java.time.Duration;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;



@SpringBootTest
@ExtendWith(SpringExtension.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class FailedEventsReprocessorAcceptanceTest {

    @Value("${kafka.statusEvent.topic}")
    private String productStatusEventTopic;

    @Value("${scheduler.delay.failedStatusEventReprocessor}")
    private String failedStatusEventReprocessorDelay;

    @Autowired
    FailedEventReprocessor failedEventReprocessor;


    @Value("${kafka.topic}")
    private String topic;

    @Autowired
    private FailedProductStatusEventRepository failedProductStatusEventRepository;

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();

    @RegisterExtension
    public static final KafkaContainerExtension KAFKA_CONTAINER_EXTENSION = new KafkaContainerExtension();



    @BeforeAll
    public static void doFirst() {
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
        System.setProperty("spring.kafka.bootstrap-servers", KAFKA_CONTAINER_EXTENSION.getBootstrapServer());
    }

    @BeforeEach
    public void setUp() {
        KAFKA_CONTAINER_EXTENSION.createProducer();
        buildTestFixure();
    }

    public void buildTestFixure() {
        ProductStatusEvent productStatusEvent = ProductStatueEventFactory.buildProductStatusEvent();
        failedProductStatusEventRepository.save(productStatusEvent);
    }

    @Test
    public void shouldReprocessFailedEvents() throws Exception {

        Consumer<String, String> consumer = KAFKA_CONTAINER_EXTENSION.createConsumer();
        consumer.subscribe(Collections.singletonList(productStatusEventTopic));
        failedEventReprocessor.reprocessFailedProductStatusEvents();

        final int giveUp = 1;
        int noRecordsCount = 0;
        while (true) {
            final ConsumerRecords<String, String> receivedProductStatusEvent = consumer.poll(Duration.ofMillis(1000));

            if (receivedProductStatusEvent.count() == 0) {
                noRecordsCount++;
                if (noRecordsCount > giveUp) {
                    break;
                } else {
                    continue;
                }
            }

            assertEquals(receivedProductStatusEvent.isEmpty(), false);
            pollKafkaTopicAndAssertEventData(receivedProductStatusEvent);

            consumer.commitAsync();

        }
        consumer.close();
    }


    private void pollKafkaTopicAndAssertEventData(final ConsumerRecords<String, String> receivedProductStatusEvent) throws InterruptedException, IOException {

        assertNotNull(receivedProductStatusEvent.records(new TopicPartition(productStatusEventTopic, 0)).get(0), "Product Status Event not sent");
        assertEquals(Collections.emptyList(), failedProductStatusEventRepository.findAll(), "Reprocessed event not deleted from db");
    }
}
