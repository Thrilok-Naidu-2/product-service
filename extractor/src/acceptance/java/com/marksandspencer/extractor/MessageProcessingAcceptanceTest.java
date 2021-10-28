package com.marksandspencer.extractor;

import com.marksandspencer.extractor.exception.ValidationException;
import com.marksandspencer.test.utils.extensions.services.containers.KafkaContainerExtension;
import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import com.marksandspencer.extractor.domain.event.EventEnums;
import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.Colour;
import com.marksandspencer.extractor.domain.persistence.LegacySize;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.ProductEnums;
import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import com.marksandspencer.extractor.domain.persistence.Tariffs;
import com.marksandspencer.extractor.domain.persistence.deletedupc.ProductDeleted;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.domain.persistence.referencedata.PrimarySizeCategory;
import com.marksandspencer.extractor.domain.persistence.referencedata.SecondarySizeCategory;
import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeRange;
import com.marksandspencer.extractor.enums.HazardousMaterialDescriptionEnum;
import com.marksandspencer.extractor.enums.RecordTypeDescriptionEnum;
import com.marksandspencer.extractor.enums.RecordTypeEnum;
import com.marksandspencer.extractor.factory.events.EventHistoryFactory;
import com.marksandspencer.extractor.handler.event.ProductUpdateEventHandler;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import com.marksandspencer.extractor.repository.ProductDeletedRepository;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.extractor.repository.referencedata.ColourRepository;
import com.marksandspencer.extractor.repository.referencedata.PrimarySizeRepository;
import com.marksandspencer.extractor.repository.referencedata.SecondarySizeRepository;
import com.marksandspencer.kafkaeventhub.domain.enums.ChangeTypeEnums;
import com.marksandspencer.kafkaeventhub.domain.event.CloudEvent;
import com.marksandspencer.kafkaeventhub.domain.event.EventMetaData;
import com.marksandspencer.kafkaeventhub.domain.eventintegrity.EventHistory;
import com.marksandspencer.kafkaeventhub.handler.KafkaEventHubService;
import com.marksandspencer.kafkaeventhub.service.KafkaCloudEventService;
import com.marksandspencer.kafkaeventhub.service.KafkaEventIntegrityService;
import com.marksandspencer.utils.files.FileUtils;
import com.marksandspencer.utils.logging.LoggingConstants;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import javax.annotation.Resource;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.marksandspencer.helper.product.ParserUtils.isArticleCategoryToProcess;
import static com.marksandspencer.utils.logging.LoggingConstants.INSTANT_NOT_DEFINED;
import static com.marksandspencer.utils.logging.LoggingConstants.STRING_NOT_DEFINED;
import static java.util.Arrays.asList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest (webEnvironment = RANDOM_PORT )
@ActiveProfiles("acceptanceTest")
@DirtiesContext
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration", "kafka.referenceDataDeltaEvent.enabled=false"})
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

    private static final String FILE_NAME_PRODUCT_BOM = "sample-product-bom.xml";

    private static final String FILE_NAME_PRODUCT_UPDATED_FOR_EVENT = "sample-product-updated-for-event.xml";

    private static final String FILE_NAME_PRODUCT_MINIMAL = "sample-product-minimal.xml";

    private static final String FILE_NAME_PRODUCT_SINGLE_ARTICLE = "sample-product-single-article.xml";

    private static final String FILE_NAME_PRODUCT_SINGLE_ARTICLE_OLD_TIMESTAMP = "sample-product-outdated-single-article.xml";

    private static final String FILE_NAME_PRODUCT_SINGLE_ARTICLE_DUPLICATE_TIMESTAMP = "sample-product-duplicate-single-article.xml";

    private static final String FILE_NAME_PRODUCT_SINGLE_UOMARTTEXT_FR = "sample-product-single-uomarttext-fr.xml";

    private static final String FILE_NAME_PRODUCT_MULTIPLE_UOMARTTEXT = "sample-product-multiple-uomarttext.xml";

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

    private static final String SHORT_CODE_Z3 = "00000000";

    private static final String EAN13_Z4 = "00000001";

    private static final String EAN13_Z5 = "00000002";

    private static final String EAN13_Z6 = "00000003";

    private static final String EAN13_Z7 = "00000004";

    private static final String EAN13_Z8 = "00000005";

    private static final String EAN13_ZE = "00000006";

    private static final String EAN13_ZI = "00000007";

    private static final String EAN8_ZB = "00000008";

    private static final String EAN8_ZC = "00000009";

    private static final String UPC_Z1 = "00000010";

    private static final String UPC_Z2 = "00000011";

    private static final String UPC_Z9 = "00000012";

    private static final String UPC_ZA = "00000013";

    private static final String UPC_ZF = "00000014";

    private static final String UPCA_ZD = "00000015";

    private static final EventHistory EVENT_HISTORY = EventHistoryFactory.buildEventHistory();

    private static final String KAFKA_EVENT_HUB_EXCEPTION_MESSAGE = "Unexpected Exception thrown calling kafka eventhub";

    private static final String FILE_NAME_PRODUCT_EAN_ZF = "sample-product_ean_ZF.xml";

    private static final String FILE_NAME_PRODUCT_VERSION = "sample-product-version.xml";

    private static final String FILE_WITH_BARCODE = "sample-product-with-barcode.xml";

    private static final LocalDate START_DATE = LocalDate.parse("20120802", DateTimeFormatter.BASIC_ISO_DATE);

    private static final LocalDate START_DATE1 = LocalDate.parse("20130820", DateTimeFormatter.BASIC_ISO_DATE);

    private static final LocalDate START_DATE2 = LocalDate.parse("20200101", DateTimeFormatter.BASIC_ISO_DATE);

    private static final LocalDate END_DATE = LocalDate.parse("99991231", DateTimeFormatter.BASIC_ISO_DATE);

    private static final LocalDate END_DATE1 = LocalDate.parse("20191231", DateTimeFormatter.BASIC_ISO_DATE);

    private static final String HAZARDOUS_MATERIAL_NO_NAIL_POLISH = "1263";

    private static final String FILE_NAME_HAZARDOUS_MATERIAL_NO_NAIL_POLISH = "sample-product-hazardous-material-no-nail-polish.xml";

    private static final String HAZARDOUS_MATERIAL_NO_OXIDISING = "1479";

    private static final String FILE_NAME_HAZARDOUS_MATERIAL_NO_OXIDISING = "sample-product-hazardous-material-no-oxidising.xml";

    private static final String HAZARDOUS_MATERIAL_NO_PERFUME_CLASS = "1266";

    private static final String FILE_NAME_HAZARDOUS_MATERIAL_NO_PERFUME_CLASS  = "sample-product-hazardous-material-no-perfume.xml";

    private static final String HAZARDOUS_MATERIAL_NO_AEROSOL = "1950";

    private static final String FILE_NAME_HAZARDOUS_MATERIAL_NO_AEROSOL = "sample-product-hazardous-material-no-aerosol.xml";

    private static final String HAZARDOUS_MATERIAL_NO_HARMFUL = "1973";

    private static final String FILE_NAME_HAZARDOUS_MATERIAL_NO_HARMFUL = "sample-product-hazardous-material-no-harmful.xml";

    private static final String HAZARDOUS_MATERIAL_NO_HIGHLY_FLAMMABLE = "3164";

    private static final String FILE_NAME_HAZARDOUS_MATERIAL_NO_HIGHLY_FLAMMABLE = "sample-product-hazardous-material-no-highly-flammable.xml";

    private static final String HAZARDOUS_MATERIAL_NO_CORROSIVE = "3260";

    private static final String FILE_NAME_HAZARDOUS_MATERIAL_NO_CORROSIVE = "sample-product-hazardous-material-no-corrosive.xml";

    private static final String HAZARDOUS_MATERIAL_NO_LITHIUM_IRON_BATTERIES = "3481";

    private static final String FILE_NAME_HAZARDOUS_MATERIAL_NO_LITHIUM_IRON_BATTERIES = "sample-product-hazardous-material-no-lithium-iron-batteries.xml";

    private static final String FILE_NAME_HAZARDOUS_MATERIAL_NO_NOT_DEFINED = "sample-product-hazardous-material-no-not-defined.xml";



    @Value("${kafka.i0016.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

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

    @Autowired
    private ProductUpdateEventHandler productUpdateEventHandler;

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();

    @RegisterExtension
    public static final KafkaContainerExtension KAFKA_CONTAINER_EXTENSION = new KafkaContainerExtension();

    @MockBean(name = "kafkaEventHubService")
    KafkaEventHubService kafkaEventHubService;

    @MockBean(name = "eventIntegrityService")
    KafkaEventIntegrityService eventIntegrityService;

    @MockBean
    private KafkaCloudEventService kafkaCloudEventService;


    private final List<ProductMessage> messages = new ArrayList<>();

    private final List<Product> products = new ArrayList<>();

    private final List<ProductDeleted> deletedProducts = new ArrayList<>();

    private static final String LANGUAGE_EN = "EN";

    private static final String LANGUAGE_FR = "FR";

    private static final String DESC_TYPE_LONG = "LONG";

    private static final String DESC_TYPE_TILL = "TILL";

    @BeforeAll
    public static void setUpBeforeClass() {
        System.setProperty("appender", "logstashConsoleAppender");
        System.setProperty("elasticSearchUrl", "");
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
        System.setProperty("kafka.bootstrap-server", KAFKA_CONTAINER_EXTENSION.getBootstrapServer());
    }

    @BeforeEach
    public void setUpKafka() throws Exception {
        KAFKA_CONTAINER_EXTENSION.createProducer();
    }

    @AfterEach
    public void tearDown() {
        final Set<String> ids = getUniqueProductIdsFromMessages();

        for (String id : ids) {
            productRepository.deleteById(id);
            productDeletedRepository.deleteById(id);
        }

        colourRepository.deleteAll(colourRepository.findAll());
        primarySizeRepository.deleteAll(primarySizeRepository.findAll());
        secondarySizeRepository.deleteAll(secondarySizeRepository.findAll());
    }

    @Test
    public void shouldAddProductFromKafkaMessage() throws InterruptedException {
        addMessageFromFile(FILE_NAME_PRODUCT);

        processMessagesIntoProducts();

        assertNumberOfRepositoryUpdates(1);
    }

    @Test
    public void shouldAddProductWithEANCategoryZFFromKafkaMessage() throws InterruptedException {
        addMessageFromFile(FILE_NAME_PRODUCT_EAN_ZF);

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
        addMessageFromFile(FILE_NAME_PRODUCT_08_STATUS);

        processMessagesIntoProducts();

        setDeletedProductsFromMessages();

        assertNumberOfRepositoryDeletions(1);
        assertNumberOfProductDeletedRepositoryAdditions(1);
        ProductDeleted productDeleted = deletedProducts.get(0);
        assertDeletedProductWithoutBarcode(productDeleted, DELETED_PRODUCT_ID, DELETED_PRODUCT_MESSAGE_ID, DELETED_PRODUCT_LAST_UPDATE_SOURCE, DELETED_PRODUCT_SOURCE_TRANSACTION_ID, DELETED_PRODUCT_STATUS_1, DELETED_PRODUCT_ASSORTMENT_TYPE);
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
            verify(kafkaEventHubService).sendEvent(any(EventMetaData.class), eq(EventEnums.PRODUCT_C_AND_H.value()), eq(ChangeTypeEnums.UPDATE));
        } catch (Exception e) {
            fail(KAFKA_EVENT_HUB_EXCEPTION_MESSAGE);
        }
    }

    @Test
    public void shouldNotSendDuplicateUpdateEvent() throws InterruptedException {
        givenEventsHaveBeenSentBefore(true);
        addMessageFromFile(FILE_NAME_STATUS_04);
        addMessageFromFile(FILE_NAME_STATUS_05);

        processMessagesIntoProducts();

        try {
            verify(kafkaEventHubService, never()).sendEvent(any(EventMetaData.class), any(), any());
        } catch (Exception e) {
            fail(KAFKA_EVENT_HUB_EXCEPTION_MESSAGE);
        }
    }

    @Test
    public void shouldSendUpcDeleteEvent() throws InterruptedException {
        givenEventsHaveBeenSentBefore(false);


        addMessageFromFile(FILE_NAME_PRODUCT);
        addMessageFromFile(FILE_NAME_PRODUCT_NO_INTL_ARTICLE_NO);

        processMessagesIntoProducts();

        try {
            verify(kafkaEventHubService).sendEvent(any(EventMetaData.class), eq(EventEnums.PRODUCT_UPC_DELETE_EVENT.value()), eq(ChangeTypeEnums.DELETE));
        } catch (Exception e) {
            fail(KAFKA_EVENT_HUB_EXCEPTION_MESSAGE);
        }
    }

    @Test
    public void shouldSendDeleteEvent() throws InterruptedException {
        givenEventsHaveBeenSentBefore(false);

        addMessageFromFile(FILE_NAME_PRODUCT);
        addMessageFromFile(FILE_NAME_PRODUCT_08_STATUS);

        processMessagesIntoProducts();

        try {
            verify(kafkaEventHubService).sendEvent(any(EventMetaData.class), eq(EventEnums.PRODUCT_DELETE_EVENT.value()), eq(ChangeTypeEnums.DELETE));
        } catch (Exception e) {
            fail(KAFKA_EVENT_HUB_EXCEPTION_MESSAGE);
        }
    }

    @Test
    public void shouldSendDeleteEventForNotExistingArticleWithStatus8() throws InterruptedException {
        givenEventsHaveBeenSentBefore(false);

        addMessageFromFile(FILE_NAME_PRODUCT_08_STATUS);

        processMessagesIntoProducts();

        try {
            verify(kafkaEventHubService).sendEvent(any(EventMetaData.class), eq(EventEnums.PRODUCT_DELETE_EVENT.value()), eq(ChangeTypeEnums.DELETE));
        } catch (Exception e) {
            fail(KAFKA_EVENT_HUB_EXCEPTION_MESSAGE);
        }
    }

    @Test
    public void shouldNotSendDuplicateDeleteEvent() throws InterruptedException {
        givenEventsHaveBeenSentBefore(true);

        addMessageFromFile(FILE_NAME_PRODUCT);
        addMessageFromFile(FILE_NAME_PRODUCT_08_STATUS);

        processMessagesIntoProducts();

        try {
            verify(kafkaEventHubService, never()).sendEvent(any(EventMetaData.class), any(), any());
        } catch (Exception e) {
            fail(KAFKA_EVENT_HUB_EXCEPTION_MESSAGE);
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
    public void shouldCreateVersion() throws InterruptedException {

        addMessageFromFile(FILE_NAME_PRODUCT_VERSION);

        processMessagesIntoProducts();
        Product product = products.get(0);

        assertThat(270).isEqualTo(product.getVersion().get(0).getDrainedWeight());
        assertThat(270).isEqualTo(product.getVersion().get(0).getUnitNetWeight());
        assertThat(300).isEqualTo(product.getVersion().get(1).getDrainedWeight());
        assertThat(300).isEqualTo(product.getVersion().get(1).getUnitNetWeight());
        assertThat(START_DATE2).isEqualTo(product.getVersion().get(0).getRepStartDate());
        assertThat(END_DATE).isEqualTo(product.getVersion().get(0).getRepEndDate());
        assertThat(0).isEqualTo(product.getVersion().get(0).getVersion());
        assertThat(270).isEqualTo(product.getVersion().get(2).getDrainedWeight());
        assertThat(270).isEqualTo(product.getVersion().get(2).getUnitNetWeight());
        assertThat(START_DATE2).isEqualTo(product.getVersion().get(2).getRepStartDate());
        assertThat(END_DATE).isEqualTo(product.getVersion().get(2).getRepEndDate());
        assertThat(product.getVersion().get(1).getVersion()).isNotEqualTo(product.getVersion().get(2).getVersion());
        assertNotNull(product);


    }

    @Test
    public void shouldPersistEnTillDescriptionIfPresent() throws InterruptedException {

        addMessageFromFile(FILE_NAME_PRODUCT_MULTIPLE_UOMARTTEXT);

        processMessagesIntoProducts();
        Product product = products.get(0);
        assertThat(DESC_TYPE_LONG.equals(product.getProductDescriptions().get(0).getTextDescType().toString()));
        assertThat(DESC_TYPE_TILL.equals(product.getProductDescriptions().get(1).getTextDescType().toString()));
        assertThat(LANGUAGE_EN.equals(product.getProductDescriptions().get(1).getTextLanguage()));
    }

    @Test
    public void shouldPersistOtherTillDescriptionIfEnNotPresent() throws InterruptedException {

        addMessageFromFile(FILE_NAME_PRODUCT_SINGLE_UOMARTTEXT_FR);

        processMessagesIntoProducts();
        Product product = products.get(0);
        assertThat(DESC_TYPE_LONG.equals(product.getProductDescriptions().get(0).getTextDescType().toString()));
        assertThat(DESC_TYPE_TILL.equals(product.getProductDescriptions().get(1).getTextDescType().toString()));
        assertThat(LANGUAGE_FR.equals(product.getProductDescriptions().get(1).getTextLanguage()));
    }

    @Test
    public void shouldCreateOrderStartDateAndEndDate() throws InterruptedException {

        addMessageFromFile(FILE_NAME_COLOUR);

        processMessagesIntoProducts();
        Product product = products.get(0);
        assertThat(START_DATE.isEqual(product.getDemandPlanning().get(0).getActiveForOrderingStart()));
        assertThat(END_DATE.isEqual(product.getDemandPlanning().get(0).getActiveForOrderingEnd()));
    }

    @Test
    public void shouldCreateNullOrderStartDateAndEndDate() throws InterruptedException {

        addMessageFromFile(FILE_NAME_COLOUR);

        processMessagesIntoProducts();
        Product product = products.get(0);
        assertNull(product.getDemandPlanning().get(1).getActiveForOrderingStart());
        assertNull(product.getDemandPlanning().get(1).getActiveForOrderingEnd());
    }

    @Test
    public void shouldAddBarcodeFromMessage() throws InterruptedException {

        addMessageFromFile(FILE_WITH_BARCODE);

        processMessagesIntoProducts();
        Product product = products.get(0);
        assertEquals(product.getVersion().get(0).getBarcodes().getShortCode().get(0), SHORT_CODE_Z3);
        assertEquals(product.getVersion().get(0).getBarcodes().getEan13().get(0), EAN13_Z4);
        assertEquals(product.getVersion().get(0).getBarcodes().getEan13().get(1), EAN13_Z5);
        assertEquals(product.getVersion().get(0).getBarcodes().getEan13().get(2), EAN13_Z6);
        assertEquals(product.getVersion().get(0).getBarcodes().getEan13().get(3), EAN13_Z7);
        assertEquals(product.getVersion().get(0).getBarcodes().getEan13().get(4), EAN13_Z8);
        assertEquals(product.getVersion().get(0).getBarcodes().getEan13().get(5), EAN13_ZE);
        assertEquals(product.getVersion().get(0).getBarcodes().getEan13().get(6), EAN13_ZI);
        assertEquals(product.getVersion().get(0).getBarcodes().getEan8().get(0), EAN8_ZB);
        assertEquals(product.getVersion().get(0).getBarcodes().getEan8().get(1), EAN8_ZC);
        assertEquals(product.getVersion().get(0).getBarcodes().getUpc().get(0), UPC_Z1);
        assertEquals(product.getVersion().get(0).getBarcodes().getUpc().get(1), UPC_Z2);
        assertEquals(product.getVersion().get(0).getBarcodes().getUpc().get(2), UPC_Z9);
        assertEquals(product.getVersion().get(0).getBarcodes().getUpc().get(3), UPC_ZA);
        assertEquals(product.getVersion().get(0).getBarcodes().getUpc().get(4), UPC_ZF);
        assertEquals(product.getVersion().get(0).getBarcodes().getUpcA().get(0), UPCA_ZD);
    }

    @Test
    public void shouldSetHazardousMaterialNoAndDescriptionForNailPolishClass() throws InterruptedException {

        addMessageFromFile(FILE_NAME_HAZARDOUS_MATERIAL_NO_NAIL_POLISH);

        processMessagesIntoProducts();
        Product product = products.get(0);
        assertEquals(product.getProperties().getHazardousMaterialNumber(), HAZARDOUS_MATERIAL_NO_NAIL_POLISH);
        assertEquals(product.getProperties().getHazardousMaterialDescription(), HazardousMaterialDescriptionEnum.NAIL_POLISH);
    }

    @Test
    public void shouldSetHazardousMaterialNoAndDescriptionForNailPerfumeClass() throws InterruptedException {

        addMessageFromFile(FILE_NAME_HAZARDOUS_MATERIAL_NO_PERFUME_CLASS);

        processMessagesIntoProducts();
        Product product = products.get(0);
        assertEquals(product.getProperties().getHazardousMaterialNumber(), HAZARDOUS_MATERIAL_NO_PERFUME_CLASS);
        assertEquals(product.getProperties().getHazardousMaterialDescription(), HazardousMaterialDescriptionEnum.PERFUME);
    }

    @Test
    public void shouldSetHazardousMaterialNoAndDescriptionForOxidising() throws InterruptedException {

        addMessageFromFile(FILE_NAME_HAZARDOUS_MATERIAL_NO_OXIDISING);

        processMessagesIntoProducts();
        Product product = products.get(0);
        assertEquals(product.getProperties().getHazardousMaterialNumber(), HAZARDOUS_MATERIAL_NO_OXIDISING);
        assertEquals(product.getProperties().getHazardousMaterialDescription(), HazardousMaterialDescriptionEnum.OXIDISING);
    }

    @Test
    public void shouldSetHazardousMaterialNoAndDescriptionForAerosol() throws InterruptedException {

        addMessageFromFile(FILE_NAME_HAZARDOUS_MATERIAL_NO_AEROSOL);

        processMessagesIntoProducts();
        Product product = products.get(0);
        assertEquals(product.getProperties().getHazardousMaterialNumber(), HAZARDOUS_MATERIAL_NO_AEROSOL);
        assertEquals(product.getProperties().getHazardousMaterialDescription(), HazardousMaterialDescriptionEnum.AEROSOL);
    }

    @Test
    public void shouldSetHazardousMaterialNoAndDescriptionForHarmful() throws InterruptedException {

        addMessageFromFile(FILE_NAME_HAZARDOUS_MATERIAL_NO_HARMFUL);

        processMessagesIntoProducts();
        Product product = products.get(0);
        assertEquals(product.getProperties().getHazardousMaterialNumber(), HAZARDOUS_MATERIAL_NO_HARMFUL);
        assertEquals(product.getProperties().getHazardousMaterialDescription(), HazardousMaterialDescriptionEnum.HARMFUL_IRRITANT);
    }

    @Test
    public void shouldSetHazardousMaterialNoAndDescriptionForHighlyFlammable() throws InterruptedException {

        addMessageFromFile(FILE_NAME_HAZARDOUS_MATERIAL_NO_HIGHLY_FLAMMABLE);

        processMessagesIntoProducts();
        Product product = products.get(0);
        assertEquals(product.getProperties().getHazardousMaterialNumber(), HAZARDOUS_MATERIAL_NO_HIGHLY_FLAMMABLE);
        assertEquals(product.getProperties().getHazardousMaterialDescription(), HazardousMaterialDescriptionEnum.HIGHLY_FLAMMABLE);
    }

    @Test
    public void shouldSetHazardousMaterialNoAndDescriptionForCorrosive() throws InterruptedException {

        addMessageFromFile(FILE_NAME_HAZARDOUS_MATERIAL_NO_CORROSIVE);

        processMessagesIntoProducts();
        Product product = products.get(0);
        assertEquals(product.getProperties().getHazardousMaterialNumber(), HAZARDOUS_MATERIAL_NO_CORROSIVE);
        assertEquals(product.getProperties().getHazardousMaterialDescription(), HazardousMaterialDescriptionEnum.CORROSIVE);
    }

    @Test
    public void shouldSetHazardousMaterialNoAndDescriptionForLithiumIronBatteries() throws InterruptedException {

        addMessageFromFile(FILE_NAME_HAZARDOUS_MATERIAL_NO_LITHIUM_IRON_BATTERIES);

        processMessagesIntoProducts();
        Product product = products.get(0);
        assertEquals(product.getProperties().getHazardousMaterialNumber(), HAZARDOUS_MATERIAL_NO_LITHIUM_IRON_BATTERIES);
        assertEquals(product.getProperties().getHazardousMaterialDescription(), HazardousMaterialDescriptionEnum.LITHIUM_ION_BATTERIES);
    }

    @Test
    public void shouldSetHazardousMaterialNoAndDescriptionForNotDefined() throws InterruptedException {

        addMessageFromFile(FILE_NAME_HAZARDOUS_MATERIAL_NO_NOT_DEFINED);

        processMessagesIntoProducts();
        Product product = products.get(0);
        assertEquals(product.getProperties().getHazardousMaterialNumber(), LoggingConstants.STRING_NOT_DEFINED);
        assertEquals(product.getProperties().getHazardousMaterialDescription(), HazardousMaterialDescriptionEnum.NOT_DEFINED);
    }

    @Test
    public void shouldSetBrandIdFromMessage() throws InterruptedException {
        addMessageFromFile(FILE_NAME_PRODUCT);

        processMessagesIntoProducts();
        Product product = products.get(0);
        assertEquals("000", product.getBrandId());
    }

    @Test
    public void shouldSetBrandDescFromMessage() throws InterruptedException {
        addMessageFromFile(FILE_NAME_PRODUCT);

        processMessagesIntoProducts();
        Product product = products.get(0);
        assertEquals("M&S Brand", product.getBrandDesc());
    }

    @Test
    public void shouldSetTariffsFromMessage() throws InterruptedException {
        addMessageFromFile(FILE_NAME_PRODUCT);

        processMessagesIntoProducts();
        Product product = products.get(0);

        Assertions.assertNotNull(product.getCustoms().getTariffs());
        List<Tariffs> tariffs = product.getCustoms().getTariffs();

        Assertions.assertNotNull(product);
        assertEquals("005", tariffs.get(0).getFunction());
        assertEquals("GB", tariffs.get(0).getCountryCode());
        assertEquals(RecordTypeEnum.TARIFF_01, tariffs.get(0).getRecordType());
        assertEquals(RecordTypeDescriptionEnum.COMMODITY_CODE, tariffs.get(0).getRecordTypeDescription());
        assertEquals(LocalDate.parse("2020-10-08"), tariffs.get(0).getTariff().get(0).getStartDate());
        assertEquals(LocalDate.parse("2020-11-08"), tariffs.get(0).getTariff().get(0).getEndDate());
        assertEquals("XX", tariffs.get(0).getTariff().get(0).getTariffCode());

        assertEquals(RecordTypeEnum.TARIFF_02, tariffs.get(1).getRecordType());
        assertEquals(RecordTypeDescriptionEnum.EXCISE_DUTY, tariffs.get(1).getRecordTypeDescription());

        assertEquals(RecordTypeEnum.TARIFF_03, tariffs.get(2).getRecordType());
        assertEquals(RecordTypeDescriptionEnum.MEURSING_CODE, tariffs.get(2).getRecordTypeDescription());

        assertEquals(RecordTypeEnum.NOT_DEFINED, tariffs.get(3).getRecordType());
        assertEquals(RecordTypeDescriptionEnum.NOT_DEFINED, tariffs.get(3).getRecordTypeDescription());

    }

    @Test
    public void shouldSendBomsChangeCloudEvent() throws Exception {
        productUpdateEventHandler.setSendProductChangeEvents(false);
        productUpdateEventHandler.setSendBomsChangeEvents(true);
        productUpdateEventHandler.setSendStatusChangeEvents(false);

        addMessageFromFile(FILE_NAME_PRODUCT_BOM);
        processMessagesIntoProducts();
        addMessageFromFile(FILE_NAME_PRODUCT_UPDATED_FOR_EVENT);
        processMessagesIntoProducts();

        try {
            verify(kafkaCloudEventService, times(2)).emitCloudEvent(any(CloudEvent.class), any(), eq(false));
        } catch (Exception e) {
            fail(KAFKA_EVENT_HUB_EXCEPTION_MESSAGE);
        }
    }

    @Test
    public void shouldSendProductChangeCloudEvent() throws Exception {
        productUpdateEventHandler.setSendProductChangeEvents(true);
        productUpdateEventHandler.setSendBomsChangeEvents(false);
        productUpdateEventHandler.setSendStatusChangeEvents(false);

        addMessageFromFile(FILE_NAME_PRODUCT_BOM);
        processMessagesIntoProducts();
        addMessageFromFile(FILE_NAME_PRODUCT_UPDATED_FOR_EVENT);
        processMessagesIntoProducts();

        try {
            verify(kafkaCloudEventService, times(2)).emitCloudEvent(any(CloudEvent.class), any(), eq(false));
        } catch (Exception e) {
            fail(KAFKA_EVENT_HUB_EXCEPTION_MESSAGE);
        }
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
        return (I0016Message) kafkaMessageParser.unmarshalI0016Message(message);
    }

    private List<String> getProductIdsFromArticles(final List<I0016Message.Article> articles) {
        return articles.stream()
                .filter(article -> {
                    try {
                        return isArticleCategoryToProcess(article.getArticleCategory());
                    } catch (ValidationException validationException) {
                        return false;
                    }
                })
                .map(article -> article.getArticleNo())
                .collect(Collectors.toList());
    }

    private void processMessagesIntoProducts() throws InterruptedException {
        for (final ProductMessage message : messages) {
            KAFKA_CONTAINER_EXTENSION.runProducer(topic, message.getMessage());
            productExtractor.getI0016Latch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
            productExtractor.resetI0016Latch();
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

}
