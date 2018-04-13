package com.marksandspencer.extractor.referencedata;


import com.marksandspencer.extractor.domain.persistence.Colour;
import com.marksandspencer.extractor.domain.persistence.ColourDescription;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.ProductEnums;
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

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertEquals;

@EnableAutoConfiguration
public class ColoursUpdateAcceptanceTest extends AbstractReferenceDataAcceptanceTest<ColourGroup> {

	private static final String I0022_COLOUR_DEFAULT = "referencedata/update/colour/messages/I0022-colour-default.xml";

	private static final String I0022_COLOUR_CHANGED_DESCRIPTION = "referencedata/update/colour/messages/I0022-colour-changed-description.xml";

	private static final String RESULT_COLOUR_DEFAULT = "referencedata/update/colour/results/result-colour-default.json";

	private static final String RESULT_COLOUR_CHANGED_DESCRIPTION = "referencedata/update/colour/results/result-colour-changed-description.json";

	private static final String I0016_PRODUCT_DEFAULT = "referencedata/update/colour/messages/I0016-product-default.xml";

	private static final String DEFAULT_PRODUCT_ID = "000000021200085999";

	private static final String DEFAULT_COLOUR_CODE = "G3";

	private static final String DEFAULT_COLOUR_DESCRIPTION = "DARK LILAC";

	private static final String CHANGED_COLOUR_DESCRIPTION = "DARK LILAC 2";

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
	protected MongoRepository<ColourGroup, String> getReferenceDataRepository() {
		return colourRepository;
	}

	@Override
	protected Class<ColourGroup[]> getReferenceDataArrayClass() {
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
		super.tearDown();
		productRepository.deleteAll();
	}

	@Test
	public void productParserShouldUseNewColourValuesThatChangedByNewI0022Message() throws Exception {
		//Setting the scene with default values
		sendAndAssertColourMessage(I0022_COLOUR_DEFAULT, RESULT_COLOUR_DEFAULT);

		sendProductMessage(I0016_PRODUCT_DEFAULT);

		assertColourDescriptionForDefaultProduct(DEFAULT_COLOUR_DESCRIPTION);

		//Sending the new colour values in new colour message
		sendAndAssertColourMessage(I0022_COLOUR_CHANGED_DESCRIPTION, RESULT_COLOUR_CHANGED_DESCRIPTION);

		//Product should not be updated yet
		assertColourDescriptionForDefaultProduct(DEFAULT_COLOUR_DESCRIPTION);

		//But should be updated when processing the next product message
		sendProductMessage(I0016_PRODUCT_DEFAULT);

		assertColourDescriptionForDefaultProduct(CHANGED_COLOUR_DESCRIPTION);
	}

	private void assertColourDescriptionForDefaultProduct(String descriptionText) {
		Product defaultProduct = productRepository.findOne(DEFAULT_PRODUCT_ID);

		List<Colour> colours = defaultProduct.getColours();
		assertEquals(1, colours.size());

		Colour colour = colours.get(0);

		String code = colour.getCode();
		assertEquals(DEFAULT_COLOUR_CODE, code);

		ProductEnums.ColourChart chart = colour.getChart();
		assertEquals(ProductEnums.ColourChart.MANDS, chart);

		List<ColourDescription> descriptions = colour.getDescriptions();
		assertEquals(1, descriptions.size());

		ColourDescription colourDescription = descriptions.get(0);
		String colourDescriptionText = colourDescription.getDescription();
		assertEquals(descriptionText, colourDescriptionText);
	}

	private void sendAndAssertColourMessage(String messageFile, String expectedColoursFile) throws Exception {
		sendAndProcessMqMessage(messageFile);
		assertReferenceDataIsAs(expectedColoursFile);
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

