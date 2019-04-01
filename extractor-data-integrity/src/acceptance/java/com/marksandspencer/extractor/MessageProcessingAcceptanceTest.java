package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import com.marksandspencer.extractor.repository.DataIntegrityRepository;
import com.marksandspencer.utils.files.FileUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@ActiveProfiles("acceptanceTest")
@DirtiesContext
@EmbeddedKafka(topics = {"I0882"})
@TestPropertySource(properties = {"kafka.bootstrap-server=${spring.embedded.kafka.brokers}"})
public class MessageProcessingAcceptanceTest {

	private static final String FILE_NAME_PRODUCT = "sample-I0016.xml";

	private static final String FILE_NAME_LOCATION = "sample-I0006.xml";

	public static final String FILE_NAME_PRODUCT_MD_INTERFACE_MISSING = "sample-I0016-mdinterface-missing.xml";

	public static final String FILE_NAME_PRODUCT_DATE_RANGE_EXCEEDS_MAXIMUM = "sample-I0016-daterange-exceeds-maximum.xml";

	public static final String FILE_NAME_PRODUCT_INVALID_FRANCHISE_NAME = "sample-I0020-invalid-franchise.xml";

	@Value("${kafka.topic}")
	private String topic;

	@Value("${kafka.timeout}")
	private int kafkaTimeout;

	@Autowired
	private KafkaMessageParser kafkaMessageParser;

	@Autowired
	private Listener productExtractor;

	@Autowired
	private DataIntegrityRepository dataIntegrityRepository;

	@Autowired
	private EmbeddedKafkaBroker embeddedKafka;

	private static KafkaTemplate<DataIntegrityResult, String> template;

	private List<DataIntegrityResult> dataIntegrityResults = new ArrayList<>();

	private KafkaTemplate<DataIntegrityResult, String> buildKafkaTemplate() {
		Map<String, Object> senderProps = KafkaTestUtils.producerProps(embeddedKafka);
		ProducerFactory<DataIntegrityResult, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
		return new KafkaTemplate<>(pf);
	}

	@BeforeAll
	public static void setUpBeforeClass() {
		System.setProperty("appender", "logstashConsoleAppender");
		System.setProperty("elasticSearchUrl", "");
	}

	@BeforeEach
	public void setUp() {
		this.template = buildKafkaTemplate();
		this.template.setDefaultTopic(topic);
	}

	@AfterEach
	public void tearDown() {
		final Set<String> ids = getUniqueSourceTransactionIdsFromMessages();

		for (String id : ids) {
			dataIntegrityRepository.deleteById(id);
		}
	}

	@Test
	public void shouldAddOneDataIntegrityResultsForProductFromKafkaMessage() throws InterruptedException {
		addMessageToKafkaFromFile(FILE_NAME_PRODUCT);

		getDataIntegrityResultsList();

		assertNumberOfRepositoryEntries(1);

		assertProductData();
	}


	@Test
	public void shouldNotAddDataIntegrityResultsForLocationFromKafkaMessage() throws InterruptedException {
		addMessageToKafkaFromFile(FILE_NAME_LOCATION);

		getDataIntegrityResultsList();

		assertNumberOfRepositoryEntries(0);

		assertLocationData();
	}


	@Test
	public void shouldNotAddDataIntegrityResultsForMessageWithoutMdInterfaceFromKafkaMessage() throws InterruptedException {
		addMessageToKafkaFromFile(FILE_NAME_PRODUCT_MD_INTERFACE_MISSING);

		getDataIntegrityResultsList();

		assertNumberOfRepositoryEntries(0);
	}


	@Test
	public void shouldNotAddDataIntegrityResultsForMessageWithDateRangeExceedsMaximumFromKafkaMessage() throws InterruptedException {
		addMessageToKafkaFromFile(FILE_NAME_PRODUCT_DATE_RANGE_EXCEEDS_MAXIMUM);

		getDataIntegrityResultsList();

		assertNumberOfRepositoryEntries(0);
	}

	@Test
	public void shouldNotAddDataIntegrityResultsForMessageWithInvalidFranchiseNameFromKafkaMessage() throws InterruptedException {
		addMessageToKafkaFromFile(FILE_NAME_PRODUCT_INVALID_FRANCHISE_NAME);

		getDataIntegrityResultsList();

		assertNumberOfRepositoryEntries(0);
	}

	private void getDataIntegrityResultsList() {
		dataIntegrityResults = dataIntegrityRepository.findAll();
	}

	private void assertProductData() {
		assertEquals(0L, dataIntegrityResults.get(0).getiDocCountInMongo());
		assertEquals(9371L, dataIntegrityResults.get(0).getiDocCountInSap());
		assertNotNull(dataIntegrityResults.get(0).getLastUpdated());
	}

	private void assertLocationData() {
		assertEquals(0, dataIntegrityResults.size());
	}


	private void assertNumberOfRepositoryEntries(final int expectedEntries) throws InterruptedException {
		assertThat(dataIntegrityResults.size()).isEqualTo(expectedEntries);
	}

	private void addMessageToKafkaFromFile(final String fileName) throws InterruptedException {
		final String fileContents = FileUtils.readFile(fileName);
		putMessageOnKafka(fileContents);
	}


	private void putMessageOnKafka(final String message) throws InterruptedException {
		template.send(topic, message);
		productExtractor.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
		productExtractor.resetLatch();
	}


	private Set<String> getUniqueSourceTransactionIdsFromMessages() {
		final List<DataIntegrityResult> results = dataIntegrityRepository.findAll();
		return results.stream().map(result -> result.getSourceTransactionId()).collect(Collectors.toSet());
	}

}