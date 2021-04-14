package com.marksandspencer.extractor;

import com.marksandspencer.extensions.KafkaContainerExtension;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import org.junit.Test;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;


@SpringBootTest(webEnvironment = RANDOM_PORT)
@DirtiesContext
@ExtendWith(SpringExtension.class)
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
public class MessageProcessingAcceptanceTest {

	private static final String SAMPLE_INPUT_EVENT = "input-event-sample.json";

	private static final String ID = "8260080C7E0000003A2B022C0100296E5A10046B764F4FF50D483E9366C1640CB5F9D2463C5F6964003C303030303030303030303231313234353338000004";

	private static final String EXPECTED_PACK_ID = "000000020026058002DIS";

	private static final String EXPECTED_IDOC_NO = "0000001973169098";

	private static final String SCHEMA_ERROR = "OutputEvent format mismatch";

	private static final String OUTPUT_EVENT_SCHEMA = "output-event-schema.json";

	private static final String INVALID_OUTPUT_EVENT_SAMPLE = "output-event-sample-invalid.json";


	@RegisterExtension
	public static final KafkaContainerExtension KAFKA_CONTAINER_EXTENSION = new KafkaContainerExtension();

	@Value("${kafka.source-event-topic}")
	private String topic;

	@Value("${kafka.timeout}")
	private int kafkaTimeout;

	@Value("${kafka.dest-event-topic}")
	private String productPackOutputEventTopic;

	@Autowired
	private KafkaMessageParser kafkaMessageParser;

	@Autowired
	private Listener productPackListener;


	private final Logger logger = LoggerFactory.getLogger(this.getClass());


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
	public void shouldCheckFailure() {
		assertEquals("1", "0");
	}

}


