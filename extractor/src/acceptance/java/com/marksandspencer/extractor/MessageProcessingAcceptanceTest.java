package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.Colour;
import com.marksandspencer.extractor.domain.persistence.LegacySize;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.ProductEnums;
import com.marksandspencer.extractor.domain.persistence.ProductPack;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.domain.persistence.referencedata.PrimarySizeCategory;
import com.marksandspencer.extractor.domain.persistence.referencedata.SecondarySizeCategory;
import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeRange;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import com.marksandspencer.extractor.repository.ColourRepository;
import com.marksandspencer.extractor.repository.PrimarySizeRepository;
import com.marksandspencer.extractor.repository.ProductPackRepository;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.extractor.repository.SecondarySizeRepository;
import com.marksandspencer.extractor.service.ReferenceDataService;
import com.marksandspencer.utils.files.FileUtils;
import com.netflix.hystrix.Hystrix;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.rule.KafkaEmbedded;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.marksandspencer.helper.product.ParserUtils.isArticleCategoryToProcess;
import static com.marksandspencer.utils.logging.LoggingConstants.INSTANT_NOT_DEFINED;
import static com.marksandspencer.utils.logging.LoggingConstants.STRING_NOT_DEFINED;
import static java.util.Arrays.asList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("acceptanceTest")
@DirtiesContext
public class MessageProcessingAcceptanceTest {

    private static final String FILE_NAME_PRODUCT = "sample-product.xml";

    private static final String FILE_NAME_PRODUCT_UPDATED = "sample-product-updated.xml";

    private static final String FILE_NAME_PRODUCT_OUTDATED = "sample-product-outdated.xml";

    private static final String FILE_NAME_PRODUCT_DUPLICATE_TIMESTAMP = "sample-product-duplicate.xml";

    private static final String FILE_NAME_PRODUCT_08_STATUS = "sample-product-08-status.xml";

    private static final String FILE_NAME_PRODUCT_NO_INTL_ARTICLE_NO = "sample-product-no-intl-article-no.xml";

    private static final String FILE_NAME_STATUS_04 = "sample-product-status-04.xml";

    private static final String FILE_NAME_STATUS_05 = "sample-product-status-05.xml";

    private static final String FILE_NAME_SUSPENDED_DATE = "sample-product-suspendedDate.xml";

    private static final String FILE_NAME_MISSING_AUDIT_PARAMS = "sample-product-missing-audit-params.xml";

    private static final String FILE_NAME_NO_INTEGRATION_EXTENSION = "sample-product-missing-audit-params-and-integration-extension.xml";

    private static final String FILE_NAME_SIZE = "sample-product-size.xml";

    private static final String FILE_NAME_COLOUR = "sample-product-colour.xml";

    private static final String DEFAULT_MESSAGE_ID = "58C5FE66B1B62510E10080000A9020E8";

    private static final String DEFAULT_SOURCE_TRANSACTION_ID = "0000000011600593";

    private static final Instant DEFAULT_LAST_UPDATED_SOURCE = Instant.parse("2017-03-14T13:23:03Z");

    private static final LocalDate DEFAULT_CREATED_ON = LocalDate.parse("20110217", DateTimeFormatter.BASIC_ISO_DATE);

    private static final String CATEGORY_NAME = "SS001";

    private static final String CATEGORY_DESC = "SS001_DESC";

    private static final String CATEGORY_ID = "00001";

    private static final String COLOUR_CODE = "Y0";

    private static final String COLOUR_DESC_1 = "BLACK";

    private static final String COLOUR_DESC_2 = "BLACK_FR";

    private static final String COLOUR_ID_1 = "ID1";

    private static final String COLOUR_ID_2 = "ID2";


    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    @Resource
    private ProductRepository productRepository;

    @Autowired
    private ProductPackRepository productPackRepository;

    @Autowired
    private KafkaMessageParser kafkaMessageParser;

    @Autowired
    private Listener productExtractor;

    @Autowired
    ColourRepository colourRepository;

    @Autowired
    PrimarySizeRepository primarySizeRepository;

    @Autowired
    SecondarySizeRepository secondarySizeRepository;

    @ClassRule
    public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

    private static KafkaTemplate<Product, String> template;

    private final List<ProductMessage> messages = new ArrayList<>();

    private final List<ProductMessage> messagesPack = new ArrayList<>();

    private final List<Product> products = new ArrayList<>();

    private final List<ProductPack> productPacks = new ArrayList<>();

    private static final String LANGUAGE_EN = "EN";

    private static final String LANGUAGE_FR = "FR";

    @Mock
    ReferenceDataService referenceDataService;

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

        colourRepository.delete(colourRepository.findAll());
        primarySizeRepository.delete(primarySizeRepository.findAll());
        secondarySizeRepository.delete(secondarySizeRepository.findAll());

    }

    @AfterClass
    public static void tearDownAfterClass() {
        Hystrix.reset();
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

    @Test
    public void shouldSetAuditFieldsFromMessage() throws InterruptedException {
        sendAndProcessDefaultMessage();

        Product product = products.get(0);

        assertEquals(DEFAULT_MESSAGE_ID, product.getMessageId());
        assertEquals(DEFAULT_SOURCE_TRANSACTION_ID, product.getSourceTransactionId());
        assertEquals(DEFAULT_LAST_UPDATED_SOURCE, product.getLastUpdatedSource());
    }

    @Test
    public void shouldSetAuditFieldsToNotDefinedIfNotInMessage() throws InterruptedException {
        sendAndProcessSingleMessage(FILE_NAME_MISSING_AUDIT_PARAMS);

        assertNotDefinedAuditFields();
    }

    @Test
    public void shouldSetAuditFieldsToNotDefinedIfNotInMessageAndWithoutIntegrationExtension() throws InterruptedException {
        sendAndProcessSingleMessage(FILE_NAME_NO_INTEGRATION_EXTENSION);

        assertNotDefinedAuditFields();
    }

    private void assertNotDefinedAuditFields() {
        Product product = products.get(0);

        assertEquals(STRING_NOT_DEFINED, product.getMessageId());
        assertEquals(STRING_NOT_DEFINED, product.getSourceTransactionId());
        assertEquals(INSTANT_NOT_DEFINED, product.getLastUpdatedSource());

        assertNotNull(product.getLastUpdated());
    }

    @Test
    public void shouldSetLastUpdatedAuditFieldWhenRecordCreated() throws InterruptedException {
        Instant startTime = Instant.now();

        sendAndProcessDefaultMessage();

        Instant endTime = Instant.now();

        Instant lastUpdated = products.get(0).getLastUpdated();

        assertTimeBetween(lastUpdated, startTime, endTime);
    }

    @Test
    public void shouldSetLastUpdatedAuditFieldWhenRecordUpdated() throws InterruptedException {
        Instant timeBeforeCreate = Instant.now();

        sendAndProcessDefaultMessage();

        Instant timeAfterCreate = Instant.now();

        Instant lastUpdated = products.get(0).getLastUpdated();

        assertTimeBetween(lastUpdated, timeBeforeCreate, timeAfterCreate);

        products.clear();
        messages.clear();

        sendAndProcessDefaultMessage();

        Instant timeAfterUpdate = Instant.now();

        lastUpdated = products.get(0).getLastUpdated();

        assertTimeBetween(lastUpdated, timeAfterCreate, timeAfterUpdate);
    }

    @Test
    public void shouldSetCreatedOn() throws InterruptedException {
        sendAndProcessDefaultMessage();

        assertEquals(DEFAULT_CREATED_ON, products.get(0).getCreatedOn());
    }

    @Test
    public void shouldSetSizeAndLegacySizeFieldsFromMessage() throws InterruptedException {

        final PrimarySizeCategory primarySizeCategory = new PrimarySizeCategory();
        final Size primarySize = new Size("01", "07",  asList(new SizeDescription(LANGUAGE_EN,  "Leg lengths", "000002")));
        primarySizeCategory.setRanges(asList(new SizeRange("00001", "R2", asList(primarySize))));
        primarySizeRepository.save(primarySizeCategory);

        final SecondarySizeCategory secondarySizeCategory = new SecondarySizeCategory();
        final Size secondarySize = new Size("01", "08", asList(new SizeDescription(LANGUAGE_EN,  "Leg lengths Secondary", "000003" )));
        secondarySizeCategory.setRanges(asList(new SizeRange("00001", "P2", asList(secondarySize))));
        secondarySizeRepository.save(secondarySizeCategory);

        sendAndProcessSingleMessage(FILE_NAME_SIZE);

        Product product = products.get(0);
        Product.Size size  = product.getSize();
        LegacySize legacySize = product.getLegacySize();

        assertEquals("Leg lengths", size.getPrimarySizeDesc());
        assertEquals(7, size.getPrimarySizePosition());
        assertEquals("Leg lengths Secondary", size.getSecondarySizeDesc());
        assertEquals(8, size.getSecondarySizePosition());
        assertEquals("R2", legacySize.getPrimarySizeRange());
        assertEquals(2, legacySize.getPrimarySizeIndex());
        assertEquals("P2", legacySize.getSecondarySizeRange());
        assertEquals(Integer.valueOf(3), legacySize.getSecondarySizeIndex());
    }

    @Test
    public void shouldSetColourDescriptionFieldsFromMessage() throws InterruptedException {
        final ColourDescription colourDescription1 = new ColourDescription(LANGUAGE_EN, COLOUR_DESC_1, COLOUR_ID_1);
        final ColourDescription colourDescription2 = new ColourDescription(LANGUAGE_FR, COLOUR_DESC_2, COLOUR_ID_2);

        final com.marksandspencer.extractor.domain.persistence.referencedata.Colour colourRef = new com.marksandspencer.extractor.domain.persistence.referencedata.Colour(COLOUR_CODE, asList(colourDescription1, colourDescription2 ));
        ColourGroup colourGroup = new  ColourGroup();
        colourGroup.setColours(asList(colourRef));
        colourRepository.save(colourGroup);

        sendAndProcessSingleMessage(FILE_NAME_COLOUR);

        Product product = products.get(0);
        Colour colour =  products.get(0).getColours().get(0);

        assertEquals(COLOUR_CODE, product.getColourCode());
        assertEquals(COLOUR_DESC_1, product.getColourDesc());
        assertEquals(1, product.getColours().size());
        assertEquals(ProductEnums.ColourChart.MANDS, colour.getChart());
        assertEquals(COLOUR_CODE, colour.getCode());
        assertEquals(2, colour.getDescriptions().size());
        assertEquals(COLOUR_DESC_1, colour.getDescriptions().get(0).getDescription());
        assertEquals(LANGUAGE_EN, colour.getDescriptions().get(0).getLanguage());
        assertEquals(COLOUR_DESC_2, colour.getDescriptions().get(1).getDescription());
        assertEquals(LANGUAGE_FR, colour.getDescriptions().get(1).getLanguage());
    }

    @Test
    public void shouldAddProductPackFromKafkaMessage() throws InterruptedException {
        addMessageFromFileForPack(FILE_NAME_PRODUCT);

        processMessagesIntoProductPacks();

        assertNumberOfRepositoryUpdatesForPack(1);
    }

    @Test
    public void shouldUpdateProductPackFromKafkaMessage() throws InterruptedException {
        addMessageFromFileForPack(FILE_NAME_PRODUCT);
        addMessageFromFileForPack(FILE_NAME_PRODUCT_UPDATED);

        processMessagesIntoProductPacks();

        assertNumberOfRepositoryUpdatesForPack(2);
    }

    @Test
    public void shouldDeleteProductPackWhenDeletingProduct() throws InterruptedException {
        addMessageFromFileForPack(FILE_NAME_PRODUCT);
        addMessageFromFileForPack(FILE_NAME_PRODUCT_08_STATUS);

        processMessagesIntoProductPacks();

        assertNumberOfRepositoryDeletionsForPack(1);
    }

    @Test
    public void shouldNotUpdateOutdatedProductPackFromKafkaMessage() throws InterruptedException {
        addMessageFromFileForPack(FILE_NAME_PRODUCT);
        addMessageFromFileForPack(FILE_NAME_PRODUCT_OUTDATED);

        processMessagesIntoProductPacks();

        assertNumberOfRepositoryUpdatesForPack(1);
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

    private void assertNumberOfRepositoryUpdatesForPack(final int expectedUpdates) throws InterruptedException {
        final Set<Integer> differingAttributes = getDifferingAttributeInProductPacks();
        assertThat(differingAttributes.size()).isEqualTo(expectedUpdates);
    }

    private void assertNumberOfRepositoryDeletionsForPack(final int expectedDeletions) throws InterruptedException {
        final Set<Integer> differingAttributes = getDifferingAttributeInProductPacks();
        final int deletions = productPacks.size() - differingAttributes.size();
        assertThat(deletions).isEqualTo(expectedDeletions);
    }

    private void addMessageFromFile(final String fileName) {
        final ProductMessage message = buildProductMessageFromFile(fileName);
        messages.add(message);
    }

    private void addMessageFromFileForPack(final String fileName) {
        final ProductMessage message = buildProductMessageFromFile(fileName);
        messagesPack.add(message);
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

    private void processMessagesIntoProductPacks() throws InterruptedException {
        for (final ProductMessage message : messagesPack) {
            putMessageOnKafka(message.getMessage());
            productPacks.addAll(findProductPacksInRepositoryByMessage(message));
        }
    }

    private List<Product> findProductsInRepositoryByMessage(final ProductMessage message) {
        return message.getProductIds().stream().map(productId -> findByProductId(productId)).collect(Collectors.toList());
    }

    private List<ProductPack> findProductPacksInRepositoryByMessage(final ProductMessage message) {
        return message.getProductIds().stream().map(productId -> findByProductPackByProductId(productId)).collect(Collectors.toList());
    }

    private void putMessageOnKafka(final String message) throws InterruptedException {
        template.send(topic, message);
        productExtractor.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        productExtractor.resetLatch();
    }

    private Product findByProductId(final String productId) {
        return productRepository.findByProductId(productId);
    }

    private ProductPack findByProductPackByProductId(final String productId) {
        return productPackRepository.findByProductId(productId);
    }

    private Set<String> getDifferingAttributeInProducts() {
        return products.stream()
                .filter(product -> product != null)
                .map(product -> product.getMerchandiseCat())
                .collect(Collectors.toSet());
    }

    private Set<Integer> getDifferingAttributeInProductPacks() {
        return productPacks.stream()
                .filter(productPack -> productPack != null)
                .map(productPack -> productPack.getQuantityUnits())
                .collect(Collectors.toSet());
    }

    private Set<String> getUniqueProductIdsFromMessages() {
        final Set<String> ids = new HashSet<>();
        for (ProductMessage message : messages) {
            ids.addAll(message.getProductIds());
        }
        return ids;
    }

    private void sendAndProcessDefaultMessage() throws InterruptedException {
        sendAndProcessSingleMessage(FILE_NAME_PRODUCT);
    }

    private void sendAndProcessSingleMessage(String messageFileName) throws InterruptedException {
        addMessageFromFile(messageFileName);

        processMessagesIntoProducts();

        assertNumberOfRepositoryUpdates(1);
    }

    private void assertTimeBetween(Instant time, Instant startTime, Instant endTime) {
        assertNotNull(time);
        assertFalse(time.isBefore(startTime));
        assertFalse(time.isAfter(endTime));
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
