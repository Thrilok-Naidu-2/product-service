package com.marksandspencer.extractor.referencedata;


import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.repository.ColourRepository;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.utils.files.FileUtils;
import org.junit.After;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.rule.KafkaEmbedded;
import org.springframework.kafka.test.utils.KafkaTestUtils;

import java.util.Map;
import java.util.concurrent.TimeUnit;

@EnableAutoConfiguration
public class ColoursUpdateAcceptanceTest extends AbstractReferenceDataAcceptanceTest<ColourGroup> {

    private static final String I0022_COLOUR_DEFAULT = "referencedata/update/colour/messages/I0022-colour-default.xml";

    private static final String RESULT_COLOUR_DEFAULT = "referencedata/update/colour/results/result-colour-default.json";

	private static final String FILE_NAME_PRODUCT = "referencedata/update/colour/messages/I0016-product-default.xml";

	@Value("${kafka.topic}")
	private String topic;

	@Value("${kafka.timeout}")
	private int kafkaTimeout;

	private static KafkaTemplate<Product, String> template;

	@ClassRule
	public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

	@Autowired
	private Listener productExtractor;

	@Autowired
	private ProductRepository productRepository;

	@Autowired
    private ColourRepository colourRepository;

	@Override
	protected MongoRepository<ColourGroup, String> getRepository() {
		return colourRepository;
	}

	@Override
	protected Class<ColourGroup[]> getResultArrayClass() {
		return ColourGroup[].class;
	}

	@BeforeClass
	public static void setupBeforeClass() {
		System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
		final Map<String, Object> senderProps = KafkaTestUtils.senderProps(embeddedKafka.getBrokersAsString());
		final DefaultKafkaProducerFactory<Product, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
		template = new KafkaTemplate<>(pf);
	}

	@After
	@Override
	public void tearDown() {
//		super.tearDown();
//		productRepository.deleteAll();
	}

	@Test
    public void shouldAddColours() throws Exception {
        sendAndAssertDefaultMessage();
    }

    private void sendAndAssertDefaultMessage() throws Exception {
        sendAndProcess(I0022_COLOUR_DEFAULT);
        assertResultsAreAs(RESULT_COLOUR_DEFAULT);
    }

	@Test
	public void shouldAddProduct() throws Exception {
		sendProductMessage(FILE_NAME_PRODUCT);
	}

	private void sendProductMessage(String fileName) throws Exception {
		final String fileContents = FileUtils.readFile(fileName);
		putMessageOnKafka(fileContents);
	}

	private void putMessageOnKafka(final String message) throws InterruptedException {
		template.send(topic, message);
		productExtractor.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
		productExtractor.resetLatch();
	}

}

