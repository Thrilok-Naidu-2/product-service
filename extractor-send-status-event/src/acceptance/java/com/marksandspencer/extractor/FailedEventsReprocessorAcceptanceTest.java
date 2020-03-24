package com.marksandspencer.extractor;

import com.marksandspencer.extensions.KafkaContainerExtension;
import com.marksandspencer.extensions.MongoContainerExtension;
import com.marksandspencer.extractor.domain.event.ProductStatusEvent;
import com.marksandspencer.extractor.factory.events.ProductStatueEventFactory;
import com.marksandspencer.extractor.repository.FailedProductStatusEventRepository;
import com.marksandspencer.extractor.scheduler.FailedEventReprocessor;
import org.apache.kafka.clients.consumer.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;


import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;


import java.io.IOException;
import java.time.Duration;
import java.util.Collections;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;


@ExtendWith(SpringExtension.class)
@SpringBootTest
@DirtiesContext
@ActiveProfiles("acceptanceTest")
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration", "appender=logstashConsoleAppender", "elasticSearchUrl="})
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
		System.setProperty("appender", "logstashConsoleAppender");
		System.setProperty("elasticSearchUrl", "");
		System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
		System.setProperty("kafka.bootstrap-server", KAFKA_CONTAINER_EXTENSION.getBootstrapServer());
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

		final BlockingQueue<ConsumerRecord<String, String>> productStatusEventRecords = new LinkedBlockingQueue<>();
		Consumer<String, String> consumer = KAFKA_CONTAINER_EXTENSION.createConsumer();
		consumer.subscribe(Collections.singletonList(productStatusEventTopic));
		//failedEventReprocessor.reprocessFailedProductStatusEvents();
		final ConsumerRecords<String, String> receivedProductStatusEvent = consumer.poll(Duration.ofMillis(1000));
		for(ConsumerRecord record: receivedProductStatusEvent) {
			productStatusEventRecords.add(record);
		}
		pollKafkaTopicAndAssertEventData(productStatusEventRecords);
		consumer.close();
	}


	 private void pollKafkaTopicAndAssertEventData(final BlockingQueue<ConsumerRecord<String, String>> productStatusEventRecords) throws InterruptedException, IOException {
		ConsumerRecord<String, String> receivedProductStatusEvent = productStatusEventRecords.poll(1, TimeUnit.SECONDS);
		assertNotNull( receivedProductStatusEvent, "Product Status Event not sent");
		assertEquals( Collections.emptyList(), failedProductStatusEventRepository.findAll(), "Reprocessed event not deleted from db");
	}
}
