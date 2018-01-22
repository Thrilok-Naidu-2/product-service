package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.utils.files.FileUtils;
import org.junit.After;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.rule.KafkaEmbedded;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.marksandspencer.helper.product.ParserUtils.isArticleCategoryToProcess;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("test")
public class KafkaIntegrationTest {

    private static final String FILE_NAME_PRODUCT = "sample-product.xml";

    private static final String FILE_NAME_PRODUCT_UPDATED = "sample-product-updated.xml";

    private static final String FILE_NAME_PRODUCT_OUTDATED = "sample-product-outdated.xml";

    private static final String FILE_NAME_PRODUCT_DUPLICATE_TIMESTAMP = "sample-product-duplicate.xml";

    private static final String FILE_NAME_PRODUCT_08_STATUS = "sample-product-08-status.xml";

    private static final String FILE_NAME_PRODUCT_NO_INTL_ARTICLE_NO = "sample-product-no-intl-article-no.xml";

    private static final String FILE_NAME_STATUS_04 = "sample-product-status-04.xml";

    private static final String FILE_NAME_STATUS_05 = "sample-product-status-05.xml";

    private static final String FILE_NAME_SUSPENDED_DATE = "sample-product-suspendedDate.xml";

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    @Resource
    private ProductRepository productRepository;

    @Autowired
    private KafkaMessageParser kafkaMessageParser;

    @Autowired
    private Listener productExtractor;

    @ClassRule
    public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

    private static KafkaTemplate<Product, String> template;

    private final List<ProductMessage> messages = new ArrayList<>();

    private final List<Product> products = new ArrayList<>();

    @BeforeClass
    public static void setUpBeforeClass() throws Exception {
        System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
        final Map<String, Object> senderProps = KafkaTestUtils.senderProps(embeddedKafka.getBrokersAsString());
        final DefaultKafkaProducerFactory<Product, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        template = new KafkaTemplate<>(pf);
    }

    @After
    public void tearDown() {
        final Set<String> ids = getUniqueProductIdsFromMessages();

        for (String id : ids) {
            //System.out.println("id to be deleted is :" + id);
            productRepository.delete(id);
        }
    }

    @Test
    public void shouldAddProductFromKafkaMessage() throws InterruptedException {
        addMessageFromFile(FILE_NAME_PRODUCT);

        processMessagesIntoProducts();

        assertNumberOfRepositoryUpdates(1);
    }

    @Test
    public void shouldUpdateProductFromKafkaMessage() throws InterruptedException {
        addMessageFromFile(FILE_NAME_PRODUCT);
        addMessageFromFile(FILE_NAME_PRODUCT_UPDATED);

        processMessagesIntoProducts();

        assertNumberOfRepositoryUpdates(2);
    }

    @Test
    public void shouldNotUpdateOutdatedProductFromKafkaMessage() throws InterruptedException {
        addMessageFromFile(FILE_NAME_PRODUCT);
        addMessageFromFile(FILE_NAME_PRODUCT_OUTDATED);

        processMessagesIntoProducts();

        assertNumberOfRepositoryUpdates(1);
    }

    @Test
    public void shouldUpdateDuplicateProductFromKafkaMessage() throws InterruptedException {
        addMessageFromFile(FILE_NAME_PRODUCT);
        addMessageFromFile(FILE_NAME_PRODUCT_DUPLICATE_TIMESTAMP);

        processMessagesIntoProducts();

        assertNumberOfRepositoryUpdates(2);
    }

    @Test
    public void shouldNotAddProductWithStatus08() throws InterruptedException {
        addMessageFromFile(FILE_NAME_PRODUCT_08_STATUS);

        processMessagesIntoProducts();

        assertNumberOfRepositoryUpdates(0);
    }

    @Test
    public void shouldDeleteExistingProductWithStatus08() throws InterruptedException {
        addMessageFromFile(FILE_NAME_PRODUCT);
        addMessageFromFile(FILE_NAME_PRODUCT_08_STATUS);

        processMessagesIntoProducts();

        assertNumberOfRepositoryDeletions(1);
    }

    @Test
    public void shouldNotAddProductWithoutIntlArticleNo() throws InterruptedException {
        addMessageFromFile(FILE_NAME_PRODUCT_NO_INTL_ARTICLE_NO);

        processMessagesIntoProducts();

        assertNumberOfRepositoryUpdates(0);
    }

    @Test
    public void shouldDeleteExistingProductWithoutIntlArticleNo() throws InterruptedException {
        addMessageFromFile(FILE_NAME_PRODUCT);
        addMessageFromFile(FILE_NAME_PRODUCT_NO_INTL_ARTICLE_NO);

        processMessagesIntoProducts();

        assertNumberOfRepositoryDeletions(1);
    }

    @Test
    public void shouldSendUpdateEvent() throws InterruptedException {
        addMessageFromFile(FILE_NAME_STATUS_04);
        addMessageFromFile(FILE_NAME_STATUS_05);

        processMessagesIntoProducts();

        assertNumberOfRepositoryUpdates(1);
        //TODO - assert that the eventhub has been called
    }

    @Test
    public void shouldSendSuspendedDate() throws InterruptedException {
        addMessageFromFile(FILE_NAME_SUSPENDED_DATE);

        processMessagesIntoProducts();

        assertNumberOfRepositoryUpdates(1);
    }

    private void assertNumberOfRepositoryUpdates(final int expectedUpdates) throws InterruptedException {
        final Set<String> differingAttributes = getDifferingAttributeInProducts();
        assertThat(differingAttributes.size()).isEqualTo(expectedUpdates);
    }

    private void assertNumberOfRepositoryDeletions(final int expectedDeletions) throws InterruptedException {
        final Set<String> differingAttributes = getDifferingAttributeInProducts();
        final int deletions = products.size() - differingAttributes.size();
        assertThat(deletions).isEqualTo(expectedDeletions);
    }

    private void addMessageFromFile(final String fileName) {
        final ProductMessage message = buildProductMessageFromFile(fileName);
        messages.add(message);
    }

    private ProductMessage buildProductMessageFromFile(final String fileName) {
        final String fileContents = FileUtils.readFile(fileName);
        final I0016Message i0016Message = getI0016FromMessage(fileContents);
        final List<String> productIds = getProductIdsFromArticles(i0016Message.getPayload().getArticleHeader().getArticle());
        return new ProductMessage(productIds, fileContents);
    }

    private I0016Message getI0016FromMessage(final String message) {
        return (I0016Message) kafkaMessageParser.unmarshal(message);
    }

    private List<String> getProductIdsFromArticles(final List<I0016Message.Article> articles) {
        return articles.stream()
                .filter(article -> isArticleCategoryToProcess(article.getArticleCategory()))
                .map(article -> article.getArticleNo())
                .collect(Collectors.toList());
    }

    private void processMessagesIntoProducts() throws InterruptedException {
        for (final ProductMessage message : messages) {
            putMessageOnKafka(message.getMessage());
            products.addAll(findProductsInRepositoryByMessage(message));
        }
    }

    private List<Product> findProductsInRepositoryByMessage(final ProductMessage message) {
        return message.getProductIds().stream().map(productId -> findByProductId(productId)).collect(Collectors.toList());
    }

    private void putMessageOnKafka(final String message) throws InterruptedException {
        template.send(topic, message);
        productExtractor.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        productExtractor.resetLatch();
    }

    private Product findByProductId(final String productId) {
        return productRepository.findByProductId(productId);
    }

    private Set<String> getDifferingAttributeInProducts() {
        return products.stream()
                .filter(product -> product != null)
                .map(product -> product.getMerchandiseCat())
                .collect(Collectors.toSet());
    }

    private Set<String> getUniqueProductIdsFromMessages() {
        final Set<String> ids = new HashSet<>();
        for (ProductMessage message : messages) {
            ids.addAll(message.getProductIds());
        }
        return ids;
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
}
