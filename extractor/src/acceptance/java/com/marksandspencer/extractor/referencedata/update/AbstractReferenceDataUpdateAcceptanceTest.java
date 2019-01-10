package com.marksandspencer.extractor.referencedata.update;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.cache.ReferenceDataCache;
import com.marksandspencer.extractor.domain.event.ReferenceDataDeltaEvent;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.referencedata.ProductReferenceData;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.referencedata.AbstractReferenceDataAcceptanceTest;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.utils.files.FileUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.KafkaMessageListenerContainer;
import org.springframework.kafka.listener.MessageListener;
import org.springframework.kafka.listener.config.ContainerProperties;
import org.springframework.kafka.test.utils.ContainerTestUtils;
import org.springframework.kafka.test.utils.KafkaTestUtils;

import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

public abstract class AbstractReferenceDataUpdateAcceptanceTest<T extends ProductReferenceData> extends AbstractReferenceDataAcceptanceTest<T> {

	@Value("${kafka.topic}")
	protected String topic;

	@Value("${kafka.timeout}")
	protected int kafkaTimeout;

	@Value("${kafka.referenceDataDeltaEvent.topic}")
	protected String referenceDataDeltaEventTopic;

	private static KafkaTemplate<Product, String> template;

	@Autowired
	protected Listener productExtractor;

	@Autowired
	protected ProductRepository productRepository;

	protected ReferenceDataCache cache;

	protected abstract ReferenceDataCache getCache();

	@BeforeClass
	public static void setupBeforeClass() {
		final Map<String, Object> senderProps = KafkaTestUtils.senderProps(embeddedKafka.getBrokersAsString());
		System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
		System.setProperty("kafka.referenceDataDeltaEvent.enabled", "true");
		final DefaultKafkaProducerFactory<Product, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
		template = new KafkaTemplate<>(pf);
	}

	@Before
	@Override
	public void setup() {
		super.setup();
		cache = getCache();
	}

	@AfterClass
	public static void tearDownAfterClass() throws Exception {
		System.setProperty("kafka.referenceDataDeltaEvent.enabled", "false");
	}

	@After
	@Override
	public void tearDown() throws Exception {
		super.tearDown();
		productRepository.deleteAll();
		cache.clear();
	}

	protected void sendProductMessage(String fileName) throws Exception {
		final String fileContents = FileUtils.readFile(fileName);
		putMessageOnKafka(fileContents);
	}

	protected void putMessageOnKafka(final String message) throws InterruptedException {
		template.send(topic, message);
		productExtractor.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
		productExtractor.resetLatch();
	}

	protected void sendAndAssertReferenceDataMessage(String refDataMessageFile, String expectedRefDataFile) throws Exception {
		sendAndProcessMqMessage(refDataMessageFile);
		Thread.sleep(500);
		assertReferenceDataIsAs(expectedRefDataFile);
	}

	protected void createKafkaConsumer(final String consumerGroup, final BlockingQueue<ConsumerRecord<String, String>> referenceDataDeltaEventRecords) throws Exception {
		final Map<String, Object> consumerProps = KafkaTestUtils.consumerProps(consumerGroup, "false", embeddedKafka);
		final DefaultKafkaConsumerFactory<String, String> consumerFactory = new DefaultKafkaConsumerFactory<>(consumerProps);
		ContainerProperties containerProperties = new ContainerProperties(referenceDataDeltaEventTopic);
		KafkaMessageListenerContainer<String, String> referenceDataDeltaEventListenerContainer = new KafkaMessageListenerContainer<>(consumerFactory, containerProperties);
		referenceDataDeltaEventListenerContainer.setupMessageListener((MessageListener<String, String>) record -> referenceDataDeltaEventRecords.add(record));
		referenceDataDeltaEventListenerContainer.start();
		ContainerTestUtils.waitForAssignment(referenceDataDeltaEventListenerContainer, 1);
	}

	protected ReferenceDataDeltaEvent pollKafkaTopicAndGetEventData(BlockingQueue<ConsumerRecord<String, String>> referenceDataDeltaEventRecords) throws Exception {
		ConsumerRecord<String, String> receivedReferenceDataDeltaEvent = getKafkaMessage(referenceDataDeltaEventRecords);
		assertNotNull("Reference Data Delta Event not sent", receivedReferenceDataDeltaEvent);
		return new ObjectMapper().readValue(receivedReferenceDataDeltaEvent.value(), ReferenceDataDeltaEvent.class);
	}

	protected void pollKafkaTopicAndAssertNoEventSent(BlockingQueue<ConsumerRecord<String, String>> referenceDataDeltaEventRecords) throws Exception {
		ConsumerRecord<String, String> receivedReferenceDataDeltaEvent = getKafkaMessage(referenceDataDeltaEventRecords);
		assertNull("Reference Data Delta Event should not be sent", receivedReferenceDataDeltaEvent);
	}

	private ConsumerRecord<String, String> getKafkaMessage(BlockingQueue<ConsumerRecord<String, String>> referenceDataDeltaEventRecords) throws Exception {
		return referenceDataDeltaEventRecords.poll(1, TimeUnit.SECONDS);
	}
}

