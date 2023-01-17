package com.marksandspencer.extractor;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.marksandspencer.eventgenerator.domain.event.FirstliveEvent;
import com.marksandspencer.eventgenerator.domain.kafka.RawEvent;
import com.marksandspencer.eventgenerator.kafka.Listener;
import com.marksandspencer.eventgenerator.parser.KafkaMessageParser;
import com.marksandspencer.test.utils.extensions.services.containers.KafkaContainerExtension;
import com.marksandspencer.utils.files.FileUtils;
import factory.ProductFirstliveFactory;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.common.TopicPartition;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static com.marksandspencer.utils.json.util.JsonUtil.getJsonNodeFromObject;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;


@SpringBootTest(webEnvironment = RANDOM_PORT)
@DirtiesContext
@ActiveProfiles("test")
@ExtendWith(SpringExtension.class)
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
public class MessageProcessingAcceptanceTest  {

	private static final String SAMPLE_INPUT_EVENT = "raw-event-sample.json";

	private static final String ID = "8263C0DFEA000000012B022C0100296E5A10047AF84B82B15940858F8B4759CF2BF192463C5F6964003C62393335653134362D383733392D343362632D396165342D656363623734666631656463000004";

	private static final String EXPECTED_PRODUCT_ID = "111111111100011124";

	private static final String SCHEMA_ERROR = "OutputEvent format mismatch";

	private static final String OUTPUT_EVENT_SCHEMA = "product-firstlive-event-sample.json";
	
	@RegisterExtension
	public static final KafkaContainerExtension KAFKA_CONTAINER_EXTENSION = new KafkaContainerExtension();

	@Value("${kafka.source-event-topic}")
	private String topic;

	@Value("${kafka.timeout}")
	private int kafkaTimeout;

	@Value("${kafka.dest-event-topic}")
	private String productFirstliveOutputEventTopic;

	@Autowired
	private KafkaMessageParser kafkaMessageParser;

	@Autowired
	private Listener listener;


	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private final List<RawEvent> messages = new ArrayList<>();


	@BeforeAll
	public static void doFirst() {
		System.setProperty("appender", "logstashConsoleAppender");
		System.setProperty("elasticSearchUrl", "");
		System.setProperty("kafka.bootstrap-server", KAFKA_CONTAINER_EXTENSION.getBootstrapServer());
	}

	@BeforeEach
	public void setUp() {
		KAFKA_CONTAINER_EXTENSION.createProducer();
	}

	@Test
	public void shouldSendProductFirstliveEvent() throws Exception {

		Consumer<String, String> consumer = KAFKA_CONTAINER_EXTENSION.createConsumer();
		consumer.subscribe(Collections.singletonList(productFirstliveOutputEventTopic));

		final String productFirstliveInputEvent = FileUtils.readFile(SAMPLE_INPUT_EVENT);
		putMessageOnKafka(topic, productFirstliveInputEvent);
		listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
		Thread.sleep(1000);

		final int giveUp = 1;
		int noRecordsCount = 0;
		while (true) {
			final ConsumerRecords<String, String> receivedProductFirstliveEvent = consumer.poll(Duration.ofMillis(1000));
			if (receivedProductFirstliveEvent.count() == 0) {
				noRecordsCount++;
				if (noRecordsCount > giveUp) {
					break;
				} else {
					continue;
				}
			}
			assertEquals(receivedProductFirstliveEvent.isEmpty() , false);
			pollKafkaTopicAndAssertEventData(receivedProductFirstliveEvent);

			consumer.commitAsync();

		}

		consumer.close();
	}

	private void putMessageOnKafka(final String topic, final String message) throws Exception {
		Thread.sleep(5000);
		KAFKA_CONTAINER_EXTENSION.runProducer(topic, message);
	}


	private void pollKafkaTopicAndAssertEventData(final ConsumerRecords<String, String> receivedProductFirstliveEvent) throws InterruptedException, IOException {
		//Assert event is sent when the new message is received
		assertNotNull(receivedProductFirstliveEvent.records(new TopicPartition(productFirstliveOutputEventTopic, 0)).get(0), "Product firstlive Event not sent");
		FirstliveEvent firstliveEvent = new ObjectMapper()
				.registerModule(new JavaTimeModule())
				.readValue(receivedProductFirstliveEvent.records(new TopicPartition(productFirstliveOutputEventTopic, 0)).get(0).value(), FirstliveEvent.class);
		assertEventData(firstliveEvent);

	}


	private void assertEventData(FirstliveEvent firstliveEvent) throws JsonProcessingException {
		testOutputEventSchema(firstliveEvent);
		assertEquals(ID, firstliveEvent.getId());
		assertNotNull(firstliveEvent.getData());
		assertEquals(EXPECTED_PRODUCT_ID, firstliveEvent.getData().getProductId());
	}



	private void testOutputEventSchema(FirstliveEvent firstliveEvent) {

		final JsonNode eventOutputJson = getJsonNodeFromObject(firstliveEvent);

		FirstliveEvent expectedProductFirstliveEvent = ProductFirstliveFactory.buildEvent();
		final JsonNode expectedEventOutputJson = getJsonNodeFromObject(expectedProductFirstliveEvent);
		assertThat(SCHEMA_ERROR, eventOutputJson.toString(), matchesJsonSchemaInClasspath(OUTPUT_EVENT_SCHEMA));

	}

}
