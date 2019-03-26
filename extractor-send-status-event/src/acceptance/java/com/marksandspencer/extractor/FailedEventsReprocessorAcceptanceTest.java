package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.Product;
import com.marksandspencer.extractor.domain.event.ProductStatusEvent;
import com.marksandspencer.extractor.factory.events.ProductStatueEventFactory;
import com.marksandspencer.extractor.repository.FailedProductStatusEventRepository;
import com.marksandspencer.extractor.scheduler.FailedEventReprocessor;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.KafkaMessageListenerContainer;
import org.springframework.kafka.listener.MessageListener;
import org.springframework.kafka.listener.config.ContainerProperties;
import org.springframework.kafka.test.rule.KafkaEmbedded;
import org.springframework.kafka.test.utils.ContainerTestUtils;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.IOException;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("acceptanceTest")
@DirtiesContext
public class FailedEventsReprocessorAcceptanceTest {

	@Value("${kafka.statusEvent.topic}")
	private String productStatusEventTopic;

	@Value("${scheduler.delay.failedStatusEventReprocessor}")
	private String failedStatusEventReprocessorDelay;

	@Autowired
	FailedEventReprocessor failedEventReprocessor;

	@ClassRule
	public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

	private static KafkaTemplate<Product, String> template;

	private static KafkaMessageListenerContainer<String, String> productStatusEventListenerContainer;

	@Autowired
	private FailedProductStatusEventRepository failedProductStatusEventRepository;

	@BeforeClass
	public static void setUpBeforeClass() throws Exception {
		System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
		System.setProperty("appender", "logstashConsoleAppender");
		System.setProperty("elasticSearchUrl", "");
		final Map<String, Object> senderProps = KafkaTestUtils.senderProps(embeddedKafka.getBrokersAsString());
		final DefaultKafkaProducerFactory<Product, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
		template = new KafkaTemplate<>(pf);
	}

	@Before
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
		assertNotNull("Product Status Event not sent", receivedProductStatusEvent);
		assertEquals("Reprocessed event not deleted from db", Collections.emptyList(), failedProductStatusEventRepository.findAll());
	}
}
