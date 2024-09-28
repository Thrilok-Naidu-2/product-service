package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.factory.DataIntegrityResultFactory;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import com.marksandspencer.extractor.repository.DataIntegrityRepository;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.helper.product.DataReconciliationHelper;
import com.marksandspencer.test.utils.extensions.services.containers.KafkaContainerExtension;
import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import com.marksandspencer.utils.files.FileUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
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

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@DirtiesContext
@TestPropertySource(properties = {"ksqlDB.api-key=aRandomDummyApiKey", "ksqlDB.secret=aRandomDummySecret"})
public class MessageProcessingAcceptanceTest {

    private static final String FILE_NAME_PRODUCT = "sample-I0016.xml";

    private static final String FILE_NAME_LOCATION = "sample-I0006.xml";

    public static final String FILE_NAME_PRODUCT_MD_INTERFACE_MISSING = "sample-I0016-mdinterface-missing.xml";

    public static final String FILE_NAME_PRODUCT_DATE_RANGE_EXCEEDS_MAXIMUM = "sample-I0016-daterange-exceeds-maximum.xml";

    public static final String FILE_NAME_PRODUCT_INVALID_FRANCHISE_NAME = "sample-I0020-invalid-franchise.xml";

    private static final Logger log = LoggerFactory.getLogger(MessageProcessingAcceptanceTest.class);

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout:600000}")
    private int kafkaTimeout;

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();

    @RegisterExtension
    public static final KafkaContainerExtension KAFKA_CONTAINER_EXTENSION = new KafkaContainerExtension();
    
    @Autowired
    private KafkaMessageParser kafkaMessageParser;

    @Autowired
    private Listener productExtractor;

    @Autowired
    private DataIntegrityRepository dataIntegrityRepository;

    @Autowired
    private ProductRepository productRepository;

    private List<DataIntegrityResult> dataIntegrityResults = new ArrayList<>();

    private static final String DATA_INTEGRITY_ID = "ZMDB_ARTMAS05_0000001261199303";

    public static final Instant lastUpdated = DataReconciliationHelper.getInstantForDateTime("12.10.2018 08:36:03", "dd.MM.yyyy HH:mm:ss");


    @Value("${scheduler.timezone}")
    private String timeZone;

    @Value("${scheduler.retentionPeriod}")
    private long retentionPeriod;


    @BeforeAll
    public static void setUpBeforeClass() {
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
        System.setProperty("spring.kafka.bootstrap-servers", KAFKA_CONTAINER_EXTENSION.getBootstrapServer());
    }

    @BeforeEach
    public void setUp() {
        KAFKA_CONTAINER_EXTENSION.createProducer();
    }

    private DataIntegrityResult createDataIntegrityResultForScheduler() {
        DataIntegrityResult dataIntegrityResult = new DataIntegrityResult();
        dataIntegrityResult.setSourceTransactionId(DATA_INTEGRITY_ID);
        dataIntegrityResult.setLastUpdated(lastUpdated);
        return dataIntegrityResult;
    }

    @AfterEach
    public void tearDown() {
        final Set<String> ids = getUniqueSourceTransactionIdsFromMessages();
        log.info("Ids are {}", ids);
        for (String id : ids) {
            dataIntegrityRepository.deleteById(id);
        }
    }

    @Test
    public void testDataIntegrityScheduler() {
        dataIntegrityRepository.save(createDataIntegrityResultForScheduler());
        Instant purgeLimit = LocalDateTime.now(ZoneId.of(timeZone)).minusDays(retentionPeriod).toInstant(ZoneOffset.UTC);

        List<DataIntegrityResult> dataIntegrityResultsList = dataIntegrityRepository.findByLastUpdatedLessThan(purgeLimit);
        assertEquals(1, dataIntegrityResultsList.size());
    }

    @Test
    public void shouldAddOneDataIntegrityResultsForProductFromKafkaMessage() throws InterruptedException {

        productRepository.saveAll(DataIntegrityResultFactory.createProductData());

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

        Assertions.assertEquals(5, dataIntegrityResults.get(0).getiDocCountInMongo());
        Assertions.assertEquals(9371, dataIntegrityResults.get(0).getiDocCountInSap());
        Assertions.assertEquals(32, dataIntegrityResults.get(0).getAdditionalIDocsInSap().size());

        Assertions.assertEquals(16, dataIntegrityResults.get(0).getVarArticleCountInSap());
        Assertions.assertEquals(5, dataIntegrityResults.get(0).getVarArticleCountInMongo());
        Assertions.assertEquals(11, dataIntegrityResults.get(0).getAdditionalVarArticlesInSap().size());

        Assertions.assertEquals(35, dataIntegrityResults.get(0).getSingleOrSSArticleCountInSap());
        Assertions.assertEquals(5, dataIntegrityResults.get(0).getSingleOrSSArticleCountInMongo());
        Assertions.assertEquals(30, dataIntegrityResults.get(0).getAdditionalSingleOrSSArticlesInSap().size());

    }

    private void assertLocationData() {
        assertEquals(0, dataIntegrityResults.size());
    }


    private void assertNumberOfRepositoryEntries(final int expectedEntries) {
        assertThat(dataIntegrityResults.size()).isEqualTo(expectedEntries);
    }

    private void addMessageToKafkaFromFile(final String fileName) throws InterruptedException {
        final String fileContents = FileUtils.readFile(fileName);
        KAFKA_CONTAINER_EXTENSION.runProducer(topic, fileContents);
        productExtractor.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        productExtractor.resetLatch();
    }


    private Set<String> getUniqueSourceTransactionIdsFromMessages() {
        final List<DataIntegrityResult> results = dataIntegrityRepository.findAll();
        return results.stream().map(DataIntegrityResult::getSourceTransactionId).collect(Collectors.toSet());
    }

}
