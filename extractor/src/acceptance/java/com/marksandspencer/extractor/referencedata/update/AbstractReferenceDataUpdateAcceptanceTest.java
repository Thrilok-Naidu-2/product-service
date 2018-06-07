package com.marksandspencer.extractor.referencedata.update;


import com.marksandspencer.extractor.cache.ReferenceDataCache;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.referencedata.ProductReferenceData;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.referencedata.AbstractReferenceDataAcceptanceTest;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.utils.files.FileUtils;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.rule.KafkaEmbedded;
import org.springframework.kafka.test.utils.KafkaTestUtils;

import java.util.Map;
import java.util.concurrent.TimeUnit;

public abstract class AbstractReferenceDataUpdateAcceptanceTest<T extends ProductReferenceData> extends AbstractReferenceDataAcceptanceTest<T> {

	@Value("${kafka.topic}")
	protected String topic;

	@Value("${kafka.timeout}")
	protected int kafkaTimeout;

	private static KafkaTemplate<Product, String> template;

	@ClassRule
	public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

	@Autowired
	protected Listener productExtractor;

	@Autowired
	protected ProductRepository productRepository;

	protected ReferenceDataCache cache;

	protected abstract ReferenceDataCache getCache();

	@BeforeClass
	public static void setupBeforeClass() {
		System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
		final Map<String, Object> senderProps = KafkaTestUtils.senderProps(embeddedKafka.getBrokersAsString());
		final DefaultKafkaProducerFactory<Product, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
		template = new KafkaTemplate<>(pf);
	}

	@Before
	@Override
	public void setup() {
		super.setup();
		cache = getCache();
	}

	@After
	@Override
	public void tearDown() {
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
		assertReferenceDataIsAs(expectedRefDataFile);
	}

}

