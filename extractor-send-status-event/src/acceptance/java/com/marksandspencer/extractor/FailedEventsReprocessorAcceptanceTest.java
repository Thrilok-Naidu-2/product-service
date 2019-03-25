package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.Product;
import com.marksandspencer.extractor.domain.event.ProductStatusEvent;
import com.marksandspencer.extractor.factory.events.ProductStatueEventFactory;
import com.marksandspencer.extractor.repository.FailedProductStatusEventRepository;
import com.marksandspencer.extractor.scheduler.FailedEventReprocessor;
import org.apache.kafka.clients.consumer.ConsumerRecord;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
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

@ExtendWith(SpringExtension.class)
@SpringBootTest
@DirtiesContext
@EmbeddedKafka(topics = {"sample-topic"})
@ActiveProfiles("acceptanceTest")
@TestPropertySource(properties = {"kafka.bootstrap-server=${spring.embedded.kafka.brokers}", "appender=logstashConsoleAppender", "elasticSearchUrl="})
public class FailedEventsReprocessorAcceptanceTest {

	@Value("${kafka.statusEvent.topic}")
	private String productStatusEventTopic;

	@Value("${scheduler.delay.failedStatusEventReprocessor}")
	private String failedStatusEventReprocessorDelay;

	@Autowired
	FailedEventReprocessor failedEventReprocessor;

	@Autowired
	private EmbeddedKafkaBroker embeddedKafka;

	private static KafkaTemplate<Product, String> template;

	private static KafkaMessageListenerContainer<String, String> productStatusEventListenerContainer;

	@Value("${kafka.topic}")
	private String topic;

	@Autowired
	private FailedProductStatusEventRepository failedProductStatusEventRepository;

	private KafkaTemplate<Product, String> buildKafkaTemplate() {
		Map<String, Object> senderProps = KafkaTestUtils.producerProps(embeddedKafka);
		ProducerFactory<Product, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
		return new KafkaTemplate<>(pf);
	}

	@BeforeAll
	public static void doFirst() {
		System.setProperty("appender", "logstashConsoleAppender");
		System.setProperty("elasticSearchUrl", "");
	}

	@BeforeEach
	public void setUp() {
		this.template = buildKafkaTemplate();
		this.template.setDefaultTopic(topic);
		buildTestFixure();
	}

	public void buildTestFixure() {
		ProductStatusEvent productStatusEvent = ProductStatueEventFactory.buildProductStatusEvent();
		failedProductStatusEventRepository.save(productStatusEvent);
	}

	@Test
	public void shouldReprocessFailedEvents() throws Exception {
		final BlockingQueue<ConsumerRecord<String, String>> productStatusEventRecords = new LinkedBlockingQueue<>();
		createKafkaConsumer("product_status_consumer_group", productStatusEventRecords);
		failedEventReprocessor.reprocessFailedProductStatusEvents();
		pollKafkaTopicAndAssertEventData(productStatusEventRecords);
	}

	private void createKafkaConsumer(final String consumerGroup, final BlockingQueue<ConsumerRecord<String, String>> productStatusEventRecords) throws Exception {
		final Map<String, Object> consumerProps = KafkaTestUtils.consumerProps(consumerGroup, "false", embeddedKafka);
		final DefaultKafkaConsumerFactory<String, String> consumerFactory = new DefaultKafkaConsumerFactory<>(consumerProps);
		ContainerProperties containerProperties = new ContainerProperties(productStatusEventTopic);
		productStatusEventListenerContainer = new KafkaMessageListenerContainer<>(consumerFactory, containerProperties);
		productStatusEventListenerContainer.setupMessageListener((MessageListener<String, String>) record -> productStatusEventRecords.add(record));
		productStatusEventListenerContainer.start();
		ContainerTestUtils.waitForAssignment(productStatusEventListenerContainer, 1);
	}

	private void pollKafkaTopicAndAssertEventData(final BlockingQueue<ConsumerRecord<String, String>> productStatusEventRecords) throws InterruptedException, IOException {
		ConsumerRecord<String, String> receivedProductStatusEvent = productStatusEventRecords.poll(1, TimeUnit.SECONDS);
		assertNotNull( receivedProductStatusEvent, "Product Status Event not sent");
		assertEquals( Collections.emptyList(), failedProductStatusEventRepository.findAll(), "Reprocessed event not deleted from db");
	}
}
