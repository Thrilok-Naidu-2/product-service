package com.marksandspencer.extractor;

import com.marksandspencer.domain.ChangeTypeEnums;
import com.marksandspencer.domain.EventMetaData;
import com.marksandspencer.eventhub.service.EventHubService;
import com.marksandspencer.events.integrity.domain.EventHistory;
import com.marksandspencer.events.integrity.service.EventIntegrityService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.domain.event.EventEnums;
import com.marksandspencer.extractor.domain.event.ProductStatusEvent;
import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.Colour;
import com.marksandspencer.extractor.domain.persistence.LegacySize;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.ProductEnums;
import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import com.marksandspencer.extractor.domain.persistence.deletedupc.ProductDeleted;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.domain.persistence.referencedata.PrimarySizeCategory;
import com.marksandspencer.extractor.domain.persistence.referencedata.SecondarySizeCategory;
import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeRange;
import com.marksandspencer.extractor.factory.events.EventHistoryFactory;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import com.marksandspencer.extractor.repository.ProductDeletedRepository;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.extractor.repository.referencedata.ColourRepository;
import com.marksandspencer.extractor.repository.referencedata.PrimarySizeRepository;
import com.marksandspencer.extractor.repository.referencedata.SecondarySizeRepository;
import com.marksandspencer.utils.files.FileUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.After;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.KafkaMessageListenerContainer;
import org.springframework.kafka.listener.MessageListener;
import org.springframework.kafka.listener.config.ContainerProperties;
import org.springframework.kafka.test.rule.KafkaEmbedded;
import org.springframework.kafka.test.utils.ContainerTestUtils;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import java.io.IOException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.marksandspencer.helper.product.ParserUtils.isArticleCategoryToProcess;
import static com.marksandspencer.utils.logging.LoggingConstants.INSTANT_NOT_DEFINED;
import static com.marksandspencer.utils.logging.LoggingConstants.STRING_NOT_DEFINED;
import static java.util.Arrays.asList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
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

    private static final String FILE_NAME_PRODUCT_08_STATUS_FORNOT = "sample-product-08-status-fornot.xml";

    private static final String FILE_NAME_PRODUCT_NO_INTL_ARTICLE_NO = "sample-product-no-intl-article-no.xml";

    private static final String FILE_NAME_PRODUCT_NO_INTL_ARTICLE_NO_STATUS8 = "sample-product-no-intl-article-no-status8.xml";

    private static final String FILE_NAME_STATUS_04 = "sample-product-status-04.xml";

    private static final String FILE_NAME_STATUS_05 = "sample-product-status-05.xml";

    private static final String FILE_NAME_SUSPENDED_DATE = "sample-product-suspendedDate.xml";

    private static final String FILE_NAME_MISSING_AUDIT_PARAMS = "sample-product-missing-audit-params.xml";

    private static final String FILE_NAME_NO_INTEGRATION_EXTENSION = "sample-product-missing-audit-params-and-integration-extension.xml";

    private static final String FILE_NAME_SIZE = "sample-product-size.xml";

    private static final String FILE_NAME_COLOUR = "sample-product-colour.xml";

    private static final String FILE_NAME_PRODUCT_BOM = "sample-product-bom.xml";

    private static final String FILE_NAME_PRODUCT_MINIMAL = "sample-product-minimal.xml";

    private static final String FILE_NAME_PRODUCT_SINGLE_ARTICLE = "sample-product-single-article.xml";

    private static final String FILE_NAME_PRODUCT_SINGLE_ARTICLE_OLD_TIMESTAMP = "sample-product-outdated-single-article.xml";

    private static final String FILE_NAME_PRODUCT_SINGLE_ARTICLE_DUPLICATE_TIMESTAMP = "sample-product-duplicate-single-article.xml";

    private static final String DEFAULT_MESSAGE_ID = "58C5FE66B1B62510E10080000A9020E8";

    private static final String DEFAULT_SOURCE_TRANSACTION_ID = "0000000011600593";

    private static final Instant DEFAULT_LAST_UPDATED_SOURCE = Instant.parse("2017-03-14T13:23:03Z");

    private static final LocalDate DEFAULT_CREATED_ON = LocalDate.parse("20110217", DateTimeFormatter.BASIC_ISO_DATE);

    private static final String COLOUR_CODE = "Y0";

    private static final String COLOUR_DESC_1 = "BLACK";

    private static final String COLOUR_DESC_2 = "BLACK_FR";

    private static final String COLOUR_ID_1 = "ID1";

    private static final String COLOUR_ID_2 = "ID2";

    private static final String PRIMARY_SIZE_DESC = "Leg lengths";

    private static final String SECONDARY_SIZE_DESC = "Leg lengths Secondary";

    private static final String DELETED_PRODUCT_ID = "000000021200085999";

    private static final String DELETED_PRODUCT_MESSAGE_ID = "58C5FE66B1B62510E10080000A9020E8";

    private static final Instant DELETED_PRODUCT_LAST_UPDATE_SOURCE = Instant.parse("2018-06-22T13:23:03Z");

    private static final String  DELETED_PRODUCT_SOURCE_TRANSACTION_ID = "0000000011600593";

    private static final String  DELETED_PRODUCT_STATUS_1 = "08";

    private static final String DELETED_PRODUCT_ASSORTMENT_TYPE = "ClothingAndHome";

    private static final String DELETED_PRODUCT_BARCODE = "06478636";

    private static final EventHistory EVENT_HISTORY = EventHistoryFactory.buildEventHistory();

    private static final String EVENT_HUB_EXCEPTION_MESSAGE = "Unexpected Exception thrown calling eventhub";

    private static KafkaMessageListenerContainer<String, String> productStatusEventListenerContainer;

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    @Value("${kafka.statusEvent.topic}")
    private String productStatusEventTopic;

    @Resource
    private ProductRepository productRepository;

    @Resource
    private ProductDeletedRepository productDeletedRepository;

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

    @MockBean(name = "eventHubService")
    EventHubService eventHubService;

    @MockBean(name = "eventIntegrityService")
    EventIntegrityService eventIntegrityService;

    @ClassRule
    public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

    private static KafkaTemplate<Product, String> template;

    private final List<ProductMessage> messages = new ArrayList<>();

    private final List<Product> products = new ArrayList<>();

    private final List<ProductDeleted> deletedProducts = new ArrayList<>();

    private static final String LANGUAGE_EN = "EN";

    private static final String LANGUAGE_FR = "FR";

    private String pathToProduct = "product-service-local.dev.platform.mnscorp.net/api/products/v1/details/id/";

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
            productRepository.delete(id);
            productDeletedRepository.delete(id);
        }

        colourRepository.delete(colourRepository.findAll());
        primarySizeRepository.delete(primarySizeRepository.findAll());
        secondarySizeRepository.delete(secondarySizeRepository.findAll());

    }

    @Test
    public void shouldAddProductFromKafkaMessage() throws InterruptedException {
        addMessageFromFile(FILE_NAME_PRODUCT);

        processMessagesIntoProducts();

        assertNumberOfRepositoryUpdates(1);
    }

    @Test
    public void shouldUpdateProductFromKafkaMessage() throws InterruptedException {

        shouldUpdateProduct(FILE_NAME_PRODUCT, FILE_NAME_PRODUCT_UPDATED);
    }


    @Test
    public void shouldUpdateProductWithSingleArticleMessageFromKafka() throws InterruptedException {

        shouldUpdateProduct(FILE_NAME_PRODUCT_SINGLE_ARTICLE_OLD_TIMESTAMP, FILE_NAME_PRODUCT_SINGLE_ARTICLE);

    }

    @Test
    public void shouldNotUpdateOutdatedProductFromKafkaMessage() throws InterruptedException {

        shouldNotUpdateOutdatedProduct(FILE_NAME_PRODUCT, FILE_NAME_PRODUCT_OUTDATED);

    }

    @Test
    public void shouldNotUpdateOutdatedProductWithSingleArticleMessageFromKafka() throws InterruptedException {

        shouldNotUpdateOutdatedProduct(FILE_NAME_PRODUCT_SINGLE_ARTICLE, FILE_NAME_PRODUCT_SINGLE_ARTICLE_OLD_TIMESTAMP);

    }

    @Test
    public void shouldUpdateDuplicateProductWithSingleArticleMessageFromKafka() throws InterruptedException {

        shouldUpdateProduct(FILE_NAME_PRODUCT_SINGLE_ARTICLE, FILE_NAME_PRODUCT_SINGLE_ARTICLE_DUPLICATE_TIMESTAMP);
    }

    @Test
    public void shouldUpdateDuplicateProductFromKafkaMessage() throws InterruptedException {

        shouldUpdateProduct(FILE_NAME_PRODUCT, FILE_NAME_PRODUCT_DUPLICATE_TIMESTAMP);

    }

    @Test
    public void shouldProcessProductWithStatus08AsExpected() throws InterruptedException {
        addMessageFromFile(FILE_NAME_PRODUCT_08_STATUS);

        processMessagesIntoProducts();
        setDeletedProductsFromMessages();

        assertNumberOfRepositoryUpdates(0);
        assertNumberOfProductDeletedRepositoryAdditions(1);
    }

    @Test
    public void shouldDeleteExistingProductWithStatus08() throws InterruptedException {
        addMessageFromFile(FILE_NAME_PRODUCT);
        addMessageFromFile(FILE_NAME_PRODUCT_08_STATUS);

        processMessagesIntoProducts();

        setDeletedProductsFromMessages();

        assertNumberOfRepositoryDeletions(1);
        assertNumberOfProductDeletedRepositoryAdditions(1);

        ProductDeleted productDeleted = deletedProducts.get(0);
        assertDeletedProduct(productDeleted, DELETED_PRODUCT_ID, DELETED_PRODUCT_MESSAGE_ID, DELETED_PRODUCT_LAST_UPDATE_SOURCE, DELETED_PRODUCT_SOURCE_TRANSACTION_ID, DELETED_PRODUCT_STATUS_1, DELETED_PRODUCT_ASSORTMENT_TYPE, DELETED_PRODUCT_BARCODE);
    }

    @Test
    public void shouldDeleteNotAlreadyExistingProductWithStatus08() throws InterruptedException {
        addMessageFromFile(FILE_NAME_PRODUCT_NO_INTL_ARTICLE_NO_STATUS8);
        addMessageFromFile(FILE_NAME_PRODUCT);

        processMessagesIntoProducts();

        setDeletedProductsFromMessages();

        assertNumberOfRepositoryDeletions(1);
        assertNumberOfProductDeletedRepositoryAdditions(1);
        ProductDeleted productDeleted = deletedProducts.get(0);
        assertDeletedProductWithoutBarcode(productDeleted, "000000021200085111", DELETED_PRODUCT_MESSAGE_ID, DELETED_PRODUCT_LAST_UPDATE_SOURCE, DELETED_PRODUCT_SOURCE_TRANSACTION_ID, DELETED_PRODUCT_STATUS_1, DELETED_PRODUCT_ASSORTMENT_TYPE);
    }


    @Test
    public void shouldAddProductWithoutIntlArticleNo() throws InterruptedException {
        addMessageFromFile(FILE_NAME_PRODUCT_NO_INTL_ARTICLE_NO);

        processMessagesIntoProducts();

        assertNumberOfRepositoryUpdates(1);
    }

    @Test
    public void shouldHandleExistingProductWithUPCAndIncomingArticleMissingUPC() throws InterruptedException {
        addMessageFromFile(FILE_NAME_PRODUCT);
        addMessageFromFile(FILE_NAME_PRODUCT_NO_INTL_ARTICLE_NO);

        processMessagesIntoProducts();
        setDeletedProductsFromMessages();

        assertNumberOfRepositoryUpdates(1);
        assertNumberOfProductDeletedRepositoryAdditions(0);

    }

    @Test
    public void shouldHandleExistingProductAndIncomingArticleMissingUPC() throws InterruptedException {

        addMessageFromFile(FILE_NAME_PRODUCT_NO_INTL_ARTICLE_NO);
        addMessageFromFile(FILE_NAME_PRODUCT_NO_INTL_ARTICLE_NO);

        processMessagesIntoProducts();
        setDeletedProductsFromMessages();

        assertNumberOfRepositoryUpdates(1);
        assertNumberOfProductDeletedRepositoryAdditions(0);
    }

    @Test
    public void shouldHandleNotExistingProductAndIncomingArticleMissingUPC() throws InterruptedException {

        addMessageFromFile(FILE_NAME_PRODUCT_NO_INTL_ARTICLE_NO_STATUS8);
        addMessageFromFile(FILE_NAME_PRODUCT);
        System.out.println("messages from xml " + messages.toString());
        System.out.println("messages size " + messages.size());
        processMessagesIntoProducts();
        setDeletedProductsFromMessages();

        assertNumberOfRepositoryUpdates(1);
        assertNumberOfProductDeletedRepositoryAdditions(1);

    }

    @Test
    public void shouldHandleDuplicatedProductWithHavingExistingDeletedProduct() throws InterruptedException {
        addMessageFromFile(FILE_NAME_PRODUCT);
        addMessageFromFile(FILE_NAME_PRODUCT_08_STATUS);
        addMessageFromFile(FILE_NAME_PRODUCT);

        processMessagesIntoProducts();
        setDeletedProductsFromMessages();

        assertNumberOfRepositoryUpdates(1);
        assertNumberOfProductDeletedRepositoryAdditions(1);

        assertNull(findByProductId(products.get(0).getProductId()));
        ProductDeleted productDeleted = deletedProducts.get(0);
        assertDeletedProduct(productDeleted, DELETED_PRODUCT_ID, DELETED_PRODUCT_MESSAGE_ID, DELETED_PRODUCT_LAST_UPDATE_SOURCE, DELETED_PRODUCT_SOURCE_TRANSACTION_ID, DELETED_PRODUCT_STATUS_1, DELETED_PRODUCT_ASSORTMENT_TYPE, DELETED_PRODUCT_BARCODE);

    }

    @Test
    public void shouldSendUpdateEvent() throws InterruptedException {
        givenEventsHaveBeenSentBefore(false);
        addMessageFromFile(FILE_NAME_STATUS_04);
        addMessageFromFile(FILE_NAME_STATUS_05);

        processMessagesIntoProducts();

        assertNumberOfRepositoryUpdates(1);
        //TODO - assert that the eventhub has been called
        try {
            verify(eventHubService).sendEvent(any(EventMetaData.class), eq(EventEnums.PRODUCT_C_AND_H.value()), eq(ChangeTypeEnums.UPDATE));
        } catch (Exception e) {
            fail(EVENT_HUB_EXCEPTION_MESSAGE);
        }
    }

    @Test
    public void shouldNotSendDuplicateUpdateEvent() throws InterruptedException {
        givenEventsHaveBeenSentBefore(true);
        addMessageFromFile(FILE_NAME_STATUS_04);
        addMessageFromFile(FILE_NAME_STATUS_05);

        processMessagesIntoProducts();

        try {
            verify(eventHubService, never()).sendEvent(any(EventMetaData.class), any(), any());
        } catch (Exception e) {
            fail(EVENT_HUB_EXCEPTION_MESSAGE);
        }
    }

    @Test
    public void shouldSendUpcDeleteEvent() throws InterruptedException {
        givenEventsHaveBeenSentBefore(false);


        addMessageFromFile(FILE_NAME_PRODUCT);
        addMessageFromFile(FILE_NAME_PRODUCT_NO_INTL_ARTICLE_NO);

        processMessagesIntoProducts();

        try {
            verify(eventHubService).sendEvent(any(EventMetaData.class), eq(EventEnums.PRODUCT_UPC_DELETE_EVENT.value()), eq(ChangeTypeEnums.DELETE));
        } catch (Exception e) {
            fail(EVENT_HUB_EXCEPTION_MESSAGE);
        }
    }

    @Test
    public void shouldSendDeleteEvent() throws InterruptedException {
        givenEventsHaveBeenSentBefore(false);

        addMessageFromFile(FILE_NAME_PRODUCT);
        addMessageFromFile(FILE_NAME_PRODUCT_08_STATUS);

        processMessagesIntoProducts();

        try {
            verify(eventHubService).sendEvent(any(EventMetaData.class), eq(EventEnums.PRODUCT_DELETE_EVENT.value()), eq(ChangeTypeEnums.DELETE));
        } catch (Exception e) {
            fail(EVENT_HUB_EXCEPTION_MESSAGE);
        }
    }

    @Test
    public void shouldNotSendDuplicateDeleteEvent() throws InterruptedException {
        givenEventsHaveBeenSentBefore(true);

        addMessageFromFile(FILE_NAME_PRODUCT);
        addMessageFromFile(FILE_NAME_PRODUCT_08_STATUS);

        processMessagesIntoProducts();

        try {
            verify(eventHubService, never()).sendEvent(any(EventMetaData.class), any(), any());
        } catch (Exception e) {
            fail(EVENT_HUB_EXCEPTION_MESSAGE);
        }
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
        final Size primarySize = new Size("02", "07",  asList(new SizeDescription(LANGUAGE_EN, PRIMARY_SIZE_DESC, "000004")));
        primarySizeCategory.setRanges(asList(new SizeRange("00010", "R2", asList(primarySize))));
        primarySizeRepository.save(primarySizeCategory);

        final SecondarySizeCategory secondarySizeCategory = new SecondarySizeCategory();
        final Size secondarySize = new Size("03", "08", asList(new SizeDescription(LANGUAGE_EN, SECONDARY_SIZE_DESC, "000005" )));
        secondarySizeCategory.setRanges(asList(new SizeRange("00011", "P2", asList(secondarySize))));
        secondarySizeRepository.save(secondarySizeCategory);

        sendAndProcessSingleMessage(FILE_NAME_SIZE);

        Product product = products.get(0);
        Product.Size size  = product.getSize();
        LegacySize legacySize = product.getLegacySize();

        assertEquals(PRIMARY_SIZE_DESC, size.getPrimarySizeDesc());
        assertEquals(Integer.valueOf(7), size.getPrimarySizePosition());
        assertEquals(SECONDARY_SIZE_DESC, size.getSecondarySizeDesc());
        assertEquals(Integer.valueOf(8), size.getSecondarySizePosition());
        assertEquals("R2", legacySize.getPrimarySizeRange());
        assertEquals(Integer.valueOf(2), legacySize.getPrimarySizeIndex());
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
    public void shouldAddProductBomDetailsFromKafkaMessage() throws InterruptedException {
        addMessageFromFile(FILE_NAME_PRODUCT_BOM);

        processMessagesIntoProducts();

        assertNumberOfRepositoryUpdates(1);
    }

    @Test
    public void shouldAddMinimalProductDetailsFromKafkaMessage() throws InterruptedException {
        addMessageFromFile(FILE_NAME_PRODUCT_MINIMAL);

        processMessagesIntoProducts();

        assertNumberOfRepositoryUpdates(1);
    }

    @Test
    public void shouldAddProductHierarchiesFromKafkaMessage() throws InterruptedException {

        sendAndProcessSingleMessage(FILE_NAME_PRODUCT);

        Product product = products.get(0);
        List<ProductHierarchy> productHierarchies =  products.get(0).getProductHierarchies();
        assertEquals(8, productHierarchies.size());
        assertProductHierarchyValues(productHierarchies.get(0), "G8-T0441V", "08", "PANASONIC");
        assertProductHierarchyValues(productHierarchies.get(1), "G7-T0456", "07", "HOME THEATRE");
        assertProductHierarchyValues(productHierarchies.get(2), "G6-T048", "06", "HOME VIDEO");
        assertProductHierarchyValues(productHierarchies.get(3), "G5-T04", "05", "TECHNOLOGY");
        assertProductHierarchyValues(productHierarchies.get(4), "G4-30", "04", "Gifting");
        assertProductHierarchyValues(productHierarchies.get(5), "G3-05", "03", "HOME FURNISHINGS");
        assertProductHierarchyValues(productHierarchies.get(6), "G2-GM", "02", "GM1");
        assertProductHierarchyValues(productHierarchies.get(7), "MS", "01", "M&S Active Hierarchy");
    }

    @Test
    public void shouldSendProductStatusEvent() throws Exception {

        final BlockingQueue<ConsumerRecord<String, String>> productStatusEventRecords = new LinkedBlockingQueue<>();

        createKafkaConsumer("product_status_consumer_group", productStatusEventRecords);

        addMessageFromFile(FILE_NAME_STATUS_04);
        addMessageFromFile(FILE_NAME_STATUS_05);

        processMessagesIntoProducts();

        pollKafkaTopicAndAssertEventData(productStatusEventRecords);
    }

    private void assertProductHierarchyValues(ProductHierarchy productHierarchy, String nodeId, String level, String nodeDescription) {
        assertEquals(productHierarchy.getNodeId(), nodeId);
        assertEquals(productHierarchy.getLevel(), level);
        assertEquals(productHierarchy.getNodeDescription(), nodeDescription);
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

    private void assertNumberOfProductDeletedRepositoryAdditions(final int expectedAdditions) throws InterruptedException {
        assertEquals(expectedAdditions, productDeletedRepository.count());
    }

    private void addMessageFromFile(final String fileName) {
        final ProductMessage message = buildProductMessageFromFile(fileName);
        messages.add(message);
    }

    private ProductMessage buildProductMessageFromFile(final String fileName) {
        final String fileContents = FileUtils.readFile(fileName);
        final I0016Message i0016Message = getI0016FromMessage(fileContents);
        final List<String> productIds = getProductIdsFromArticles(i0016Message.getPayload().getArticleHeader().getArticles());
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

    private void setDeletedProductsFromMessages() throws InterruptedException {
        for (final ProductMessage message : messages) {
            deletedProducts.addAll(findDeletedProductsInRepositoryByMessage(message));
        }
    }

    private List<Product> findProductsInRepositoryByMessage(final ProductMessage message) {
        return message.getProductIds().stream().map(productId -> findByProductId(productId)).collect(Collectors.toList());
    }

    private List<ProductDeleted> findDeletedProductsInRepositoryByMessage(final ProductMessage message) {
        return message.getProductIds().stream().map(productId -> findByDeletedProductId(productId)).distinct().collect(Collectors.toList());
    }

    private void putMessageOnKafka(final String message) throws InterruptedException {
        template.send(topic, message);
        productExtractor.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        productExtractor.resetLatch();
    }

    private Product findByProductId(final String productId) {
        return productRepository.findByProductId(productId);
    }

    private ProductDeleted findByDeletedProductId(final String productId) {
        return productDeletedRepository.findByProductId(productId);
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

    public void shouldUpdateProduct(final String productFile, final String updatedProductFile) throws InterruptedException {

        addMessageFromFile(productFile);
        addMessageFromFile(updatedProductFile);

        processMessagesIntoProducts();

        assertNumberOfRepositoryUpdates(2);
    }

    public void shouldNotUpdateOutdatedProduct(final String productFile, final String outdatedProductFile) throws InterruptedException {

        addMessageFromFile(productFile);
        addMessageFromFile(outdatedProductFile);

        processMessagesIntoProducts();

        assertNumberOfRepositoryUpdates(1);
    }

    private void assertDeletedProduct(ProductDeleted productDeleted, String productId, String messageId, Instant lastUpdateSource, String sourceTransactionId, String status, String assortmentType, String barcode) {
        assertEquals(productId, productDeleted.getProductId());
        assertEquals(messageId, productDeleted.getMessageId());
        assertEquals(lastUpdateSource, productDeleted.getLastUpdatedSource());
        assertEquals(sourceTransactionId, productDeleted.getSourceTransactionId());
        assertEquals(status, productDeleted.getStatus());
        assertEquals(assortmentType, productDeleted.getAssortmentListType().value());
        assertEquals(barcode, productDeleted.getVersion().get(0).getBarcodes().getUpc().get(0));

    }

    private void assertDeletedProductWithoutBarcode(ProductDeleted productDeleted, String productId, String messageId, Instant lastUpdateSource, String sourceTransactionId, String status, String assortmentType) {
        assertEquals(productId, productDeleted.getProductId());
        assertEquals(messageId, productDeleted.getMessageId());
        assertEquals(lastUpdateSource, productDeleted.getLastUpdatedSource());
        assertEquals(sourceTransactionId, productDeleted.getSourceTransactionId());
        assertEquals(status, productDeleted.getStatus());
        assertEquals(assortmentType, productDeleted.getAssortmentListType().value());

    }


    private void givenEventsHaveBeenSentBefore(final boolean arePreviouslySentEvents) {
        when(eventIntegrityService.getEventHistory(any())).thenReturn(EVENT_HISTORY);
        when(eventIntegrityService.isEventToSend(any(), any(), any())).thenReturn(!arePreviouslySentEvents);
    }

    private void createKafkaConsumer(final String consumerGroup, final BlockingQueue<ConsumerRecord<String, String>> productStatusEventRecords) throws Exception {
        final Map<String, Object> consumerProps = KafkaTestUtils.consumerProps(consumerGroup, "false", embeddedKafka);
        final DefaultKafkaConsumerFactory<String, String> consumerFactory = new DefaultKafkaConsumerFactory<>(consumerProps);
        ContainerProperties containerProperties = new ContainerProperties(productStatusEventTopic);
        productStatusEventListenerContainer = new KafkaMessageListenerContainer<>(consumerFactory, containerProperties);
        productStatusEventListenerContainer.setupMessageListener((MessageListener<String, String>) record -> productStatusEventRecords.add(record));
        productStatusEventListenerContainer.start();
        ContainerTestUtils.waitForAssignment(productStatusEventListenerContainer, 1);
    }

    private void pollKafkaTopicAndAssertEventData(final BlockingQueue<ConsumerRecord<String, String>> productStatusEventRecords) throws InterruptedException, IOException {

        //Assert event is sent when the new message is received
        ConsumerRecord<String, String> receivedProductStatusEvent1 = productStatusEventRecords.poll(1, TimeUnit.SECONDS);
        assertNotNull("Product Status Event not sent", receivedProductStatusEvent1);
        ProductStatusEvent productStatusEvent1 = new ObjectMapper().readValue(receivedProductStatusEvent1.value(), ProductStatusEvent.class);
        assertStatusEventData(products.get(0), productStatusEvent1);

        ConsumerRecord<String, String> receivedProductStatusEvent2 = productStatusEventRecords.poll(1, TimeUnit.SECONDS);
        assertNotNull("Product Status Event not sent", receivedProductStatusEvent2);
        ProductStatusEvent productStatusEvent2 = new ObjectMapper().readValue(receivedProductStatusEvent2.value(), ProductStatusEvent.class);
        assertStatusEventData(products.get(1), productStatusEvent2);
    }

    private void assertStatusEventData(Product product, ProductStatusEvent productStatusEvent) {
        assertEquals(EventEnums.PRODUCT_STATUS_EVENT.value(), productStatusEvent.getEventName());
        assertEquals(ChangeTypeEnums.UPDATE.value(), productStatusEvent.getEventType());
        assertNotNull(productStatusEvent.getEventId());
        assertNotNull(productStatusEvent.getEventTime());
        assertEquals(pathToProduct + product.getProductId(), productStatusEvent.getEventUrl());

        assertEquals(product.getProductId(), productStatusEvent.getEventMessages().get(0).getProductId());
        assertEquals(product.getAssortmentListType().value(), productStatusEvent.getEventMessages().get(0).getAssortmentListType());
        assertEquals(product.getStatus(), productStatusEvent.getEventMessages().get(0).getStatus());
        assertEquals(product.getVersion().get(0).getBarcodes().getUpc(), productStatusEvent.getEventMessages().get(0).getVersion().get(0).getBarcodes().getUpc());
        assertEquals(product.getLastUpdatedSource(), productStatusEvent.getEventMessages().get(0).getLastUpdatedSource());
    }
}
