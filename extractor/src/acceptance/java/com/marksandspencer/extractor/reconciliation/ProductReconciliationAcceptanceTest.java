package com.marksandspencer.extractor.reconciliation;


import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.reconciliation.ProductReconciliation;
import com.marksandspencer.extractor.factory.ProductReconciliationFactory;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import com.marksandspencer.extractor.repository.ProductReconciliationRepository;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.utils.files.FileUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.marksandspencer.helper.product.ParserUtils.isArticleCategoryToProcess;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("acceptanceTest")
@DirtiesContext
@EmbeddedKafka(topics = {"sample-topic"})
@TestPropertySource(properties = {"kafka.bootstrap-server=${spring.embedded.kafka.brokers}", "kafka.referenceDataDeltaEvent.enabled=false"})
public class ProductReconciliationAcceptanceTest {

	@Value("${kafka.i0016.topic}")
	private String topic;

	@Value("${kafka.timeout}")
	private int kafkaTimeout;

	@Resource
	private ProductRepository productRepository;

	@Autowired
	private ProductReconciliationRepository productReconciliationRepository;

	@Autowired
	private KafkaMessageParser kafkaMessageParser;

	@Autowired
	private Listener productExtractor;

	@Autowired
	public EmbeddedKafkaBroker embeddedKafka;

	private static KafkaTemplate<Product, String> template;

	private final List<ProductReconciliationAcceptanceTest.ProductMessage> messages = new ArrayList<>();

	private final List<Product> products = new ArrayList<>();

	@BeforeAll
	public static void setUpBeforeClass() {
		System.setProperty("appender", "logstashConsoleAppender");
		System.setProperty("elasticSearchUrl", "");
	}

	@BeforeEach
	public void setUpKafka() throws Exception {
		final Map<String, Object> senderProps = KafkaTestUtils.producerProps(embeddedKafka);
		final DefaultKafkaProducerFactory<Product, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
		template = new KafkaTemplate<>(pf);
	}

	@AfterEach
	public void tearDown() {
		final Set<String> ids = getUniqueProductIdsFromMessages();
		for (String id : ids) {
			productRepository.deleteById(id);
			productReconciliationRepository.deleteById(id);
		}
	}

	@Test
	@DisplayName("test to check if reconciliation data is created for a new product")
	public void addNewReconciliationData() throws Exception {

		addMessageFromFile("sample-product-reconciliation.xml");

		processMessagesIntoProducts();

		Optional<ProductReconciliation> reconciledProduct = productReconciliationRepository.findById("000000000021200085");

		Assertions.assertEquals(ProductReconciliationFactory.productReconciliation().getProductId(), reconciledProduct.get().getProductId());
		Assertions.assertEquals(ProductReconciliationFactory.getReconciledProduct_01().getIdocsProcessed().size(), reconciledProduct.get().getIdocsProcessed().size());
		Assertions.assertEquals(ProductReconciliationFactory.getReconciledProduct_01().getIdocsProcessed().get(0).getIdocNumber(), reconciledProduct.get().getIdocsProcessed().get(0).getIdocNumber());
		Assertions.assertEquals(ProductReconciliationFactory.getReconciledProduct_01().getIdocsProcessed().get(0).getMessageId(), reconciledProduct.get().getIdocsProcessed().get(0).getMessageId());
	}

	@Test
	@DisplayName("test to check if new idoc is added to existing reconciled product")
	public void addNewIdocToReconciledData() throws Exception {
		addMessageFromFile("sample-product-reconciliation.xml");

		processMessagesIntoProducts();

		addMessageFromFile("sample-product-newIdoc.xml");

		processMessagesIntoProducts();

		Optional<ProductReconciliation> reconciledProduct = productReconciliationRepository.findById("000000000021200085");

		Assertions.assertEquals(ProductReconciliationFactory.getReconciledProduct_01_updated().getProductId(), reconciledProduct.get().getProductId());
		Assertions.assertEquals(ProductReconciliationFactory.getReconciledProduct_01_updated().getIdocsProcessed().get(0).getIdocNumber(), reconciledProduct.get().getIdocsProcessed().get(0).getIdocNumber());
		Assertions.assertEquals(ProductReconciliationFactory.getReconciledProduct_01_updated().getIdocsProcessed().get(0).getMessageId(), reconciledProduct.get().getIdocsProcessed().get(0).getMessageId());

		Assertions.assertEquals(ProductReconciliationFactory.getReconciledProduct_01_updated().getIdocsProcessed().get(1).getIdocNumber(), reconciledProduct.get().getIdocsProcessed().get(1).getIdocNumber());
		Assertions.assertEquals(ProductReconciliationFactory.getReconciledProduct_01_updated().getIdocsProcessed().get(1).getMessageId(), reconciledProduct.get().getIdocsProcessed().get(1).getMessageId());
	}

	@Test
	@DisplayName("test to check if reconciled data is updated for same idoc")
	public void checkIfExistingReconciledDataIsUpdated() throws Exception {

		addMessageFromFile("sample-product-reconciliation.xml");

		processMessagesIntoProducts();

		addMessageFromFile("sample-product-reconciliation-new-messageId.xml");

		processMessagesIntoProducts();

		Optional<ProductReconciliation> reconciledProduct = productReconciliationRepository.findById("000000000021200085");

		Assertions.assertEquals(ProductReconciliationFactory.getReconciledProduct_newMessageId().getProductId(), reconciledProduct.get().getProductId());
		Assertions.assertEquals(ProductReconciliationFactory.getReconciledProduct_newMessageId().getIdocsProcessed().get(0).getIdocNumber(), reconciledProduct.get().getIdocsProcessed().get(0).getIdocNumber());
		Assertions.assertEquals(ProductReconciliationFactory.getReconciledProduct_newMessageId().getIdocsProcessed().get(0).getMessageId(), reconciledProduct.get().getIdocsProcessed().get(0).getMessageId());
	}


	private class ProductMessage {
		private final List<String> productIds;
		private final String message;
		public ProductMessage(final List<String> productIds, final String message) {
			this.productIds = productIds;
			this.message = message;
		}
		public List<String> getProductIds() {
			return productIds;
		}
		public String getMessage() {
			return message;
		}

	}

	private void addMessageFromFile(final String fileName) {
		final ProductReconciliationAcceptanceTest.ProductMessage message = buildProductMessageFromFile(fileName);
		messages.add(message);
	}

	private ProductReconciliationAcceptanceTest.ProductMessage buildProductMessageFromFile(final String fileName) {
		final String fileContents = FileUtils.readFile(fileName);
		final I0016Message i0016Message = getI0016FromMessage(fileContents);
		final List<String> productIds = getProductIdsFromArticles(i0016Message.getPayload().getArticleHeader().getArticles());
		return new ProductReconciliationAcceptanceTest.ProductMessage(productIds, fileContents);
	}

	private I0016Message getI0016FromMessage(final String message) {
		return (I0016Message) kafkaMessageParser.unmarshalI0016Message(message);
	}

	private List<String> getProductIdsFromArticles(final List<I0016Message.Article> articles) {
		return articles.stream()
				.filter(article -> isArticleCategoryToProcess(article.getArticleCategory()))
				.map(article -> article.getArticleNo())
				.collect(Collectors.toList());
	}

	private void processMessagesIntoProducts() throws InterruptedException {
		for (final ProductReconciliationAcceptanceTest.ProductMessage message : messages) {
			putMessageOnKafka(message.getMessage());
			products.addAll(findProductsInRepositoryByMessage(message));
		}
	}

	private void putMessageOnKafka(final String message) throws InterruptedException {
		template.send(topic, message);
		productExtractor.getI0016Latch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
		productExtractor.resetI0016Latch();
	}

	private List<Product> findProductsInRepositoryByMessage(final ProductReconciliationAcceptanceTest.ProductMessage message) {
		return message.getProductIds().stream().map(productId -> findByProductId(productId)).collect(Collectors.toList());
	}

	private Product findByProductId(final String productId) {
		return productRepository.findByProductId(productId);
	}

	private Set<String> getUniqueProductIdsFromMessages() {
		final Set<String> ids = new HashSet<>();
		for (ProductReconciliationAcceptanceTest.ProductMessage message : messages) {
			ids.addAll(message.getProductIds());
		}
		return ids;
	}

}
