package com.marksandspencer.extractor.referencedata;

import com.marksandspencer.extractor.domain.event.ReferenceDataDeltaEvent;
import com.marksandspencer.extractor.repository.referencedata.event.FailedReferenceDataDeltaEventRepository;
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

import static com.marksandspencer.extractor.factory.events.ReferenceDataDeltaEventFactory.buildColourReferenceDataDeltaEvent;
import static com.marksandspencer.extractor.factory.events.ReferenceDataDeltaEventFactory.buildPrimarySizeReferenceDataDeltaEvent;
import static com.marksandspencer.extractor.factory.events.ReferenceDataDeltaEventFactory.buildSecondarySizeReferenceDataDeltaEvent;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("acceptanceTest")
@DirtiesContext
public class FailedReferenceDataDeltaEventsProcessorAcceptanceTest {

	@Value("${kafka.referenceDataDeltaEvent.topic}")
	private String referenceDataDeltaEventTopic;

	@Value("${scheduler.delay.failedReferenceDataDeltaEventReprocessor}")
	private String failedReferenceDataDeltaEventReprocessorDelay;

	@Autowired
	FailedEventReprocessor failedEventReprocessor;

	@ClassRule
	public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

	private static KafkaMessageListenerContainer<String, String> referenceDataDeltaEventListenerContainer;

	@Autowired
	private FailedReferenceDataDeltaEventRepository failedReferenceDataDeltaEventRepository;

	@BeforeClass
	public static void setUpBeforeClass() {
		System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
		System.setProperty("appender", "logstashConsoleAppender");
		System.setProperty("elasticSearchUrl", "");
	}

	@Before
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
		assertNotNull("Reference Data delta event not sent", receivedReferenceDataDeltaEvent);
		assertEquals("Reprocessed event not deleted from db", Collections.emptyList(), failedReferenceDataDeltaEventRepository.findAll());
	}

}