package com.marksandspencer.stack;

import com.fasterxml.jackson.databind.JsonNode;
import com.marksandspencer.stack.configuration.ApplicationConfig;
import com.marksandspencer.stack.configuration.MqPrimaryConfig;
import com.marksandspencer.stack.domain.ProductPlaceholder;
import com.marksandspencer.stack.helper.HttpUtils;
import com.marksandspencer.stack.repository.ProductRepository;
import com.mongodb.BasicDBObject;
import org.apache.http.HttpResponse;
import org.apache.http.auth.AuthenticationException;
import org.json.JSONException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;

import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.Optional;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;

import static com.marksandspencer.stack.helper.JsonUtil.getJsonFromHttpResponse;
import static com.marksandspencer.utils.files.FileUtils.getDocumentFromFile;
import static com.marksandspencer.utils.files.FileUtils.getJsonFromFile;
import static com.marksandspencer.utils.files.FileUtils.serialize;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;


@ExtendWith(SpringExtension.class)
@DirtiesContext
@SpringBootTest(classes = {ApplicationConfig.class, MqPrimaryConfig.class})
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class StackTest {

    private final Logger log = LoggerFactory.getLogger(StackTest.class);

    private static final String EXPECTED_RESULT_JSON_FILENAME = "expected_result.json";

    private static final String EXPECTED_RESULT_MINIMAL_JSON_FILENAME = "expected_result_minimal.json";

    private static final String MESSAGE_XML_FILENAME = "sample-product.xml";

    private static final String MESSAGE_XML_MINIMAL_FILENAME = "sample-product-minimal.xml";

    private static final String MESSAGE_XML_PRODUCT_COLOR_FILENAME = "referencedata/input/sample-product-color.xml";

    private static final String MESSAGE_XML_I022_COLOR_FILENAME = "referencedata/input/sample-I022-color.xml";

    private static final String MESSAGE_XML_I022_COLOR_MODIFIED_FILENAME = "referencedata/input/sample-I022-color-modified.xml";

    private static final String EXPECTED_RESULT_PRODUCT_COLOR_JSON_FILENAME = "referencedata/responses/expected_result_product_color.json";

    private static final String EXPECTED_RESULT_PRODUCT_COLOR_MODIFIED_JSON_FILENAME = "referencedata/responses/expected_result_product_color_modified.json";

    private static final String COLOUR_COLLECTION = "ProductColour";

    private static final String MESSAGE_XML_PRODUCT_PRIMARY_SIZE_FILENAME = "referencedata/input/sample-product-primarysize.xml";

    private static final String MESSAGE_XML_I022_PRIMARY_SIZE_FILENAME = "referencedata/input/sample-I022-primarysize.xml";

    private static final String MESSAGE_XML_I022_PRIMARY_SIZE_MODIFIED_FILENAME = "referencedata/input/sample-I022-primarysize-modified.xml";

    private static final String EXPECTED_RESULT_PRODUCT_PRIMARY_SIZE_JSON_FILENAME = "referencedata/responses/expected_result_product_primarysize.json";

    private static final String EXPECTED_RESULT_PRODUCT_PRIMARY_SIZE_MODIFIED_JSON_FILENAME = "referencedata/responses/expected_result_product_primarysize_modified.json";

    private static final String PRIMARY_SIZE_COLLECTION = "ProductPrimarySize";

    private static final String BACKUP_COLLECTION_NAME_SUFFIX = "_Backup";

    private static final String FIELD_ID = "productId";

    private static final String PATH_BASE = "/api/products/v1/";

    private static final String PATH_ID = "id/";

    private static final int POLLING_INTERVAL_MS = 1000;

    private static final String OUTPUT_SCHEMA = "contract/raml/responses/get-product-200.schema.json";

    @Value("${wait.time}")
    private int waitTime;

    private final ApplicationConfig applicationConfig;

    private final ProductRepository productRepository;

    private final HttpUtils httpUtils;

    private final JmsTemplate jmsTemplate1;

    private final JmsTemplate jmsTemplate2;

    private final JmsTemplate jmsTemplateI022;

    private final MongoTemplate mongoTemplate;

    private String baseApiPath;

    private JsonNode expected;

    private String expectedId;

    private Document document;

    private HttpResponse response;

    private static final String SCHEMA_ERROR = "Response Schema mismatch";

    @BeforeAll
    public static void setUpEnvVars() {
        System.setProperty("com.ibm.mq.cfg.useIBMCipherMappings", "false");
    }

    @BeforeEach
    public void setup() {
        baseApiPath = applicationConfig.getEndpoint() + PATH_BASE;
    }

    @AfterAll
    public void tearDown() {
        productRepository.deleteById(expectedId);
    }

    @Autowired
    public StackTest(ApplicationConfig applicationConfig, ProductRepository productRepository, HttpUtils httpUtils, MongoTemplate mongoTemplate,
                     JmsTemplate jmsTemplate1, JmsTemplate jmsTemplate2, JmsTemplate jmsTemplateI022) {
        this.applicationConfig = applicationConfig;
        this.productRepository = productRepository;
        this.httpUtils = httpUtils;
        this.mongoTemplate = mongoTemplate;
        this.jmsTemplate1 = jmsTemplate1;
        this.jmsTemplate2 = jmsTemplate2;
        this.jmsTemplateI022 = jmsTemplateI022;
    }

    @Test
    public void shouldGetProductWhenMessageIsPushedToMQ1() throws TransformerException, AuthenticationException, IOException, InterruptedException, ParserConfigurationException, SAXException {
        useXmlFromFile(MESSAGE_XML_FILENAME);
        expectFromFile(EXPECTED_RESULT_JSON_FILENAME);

        assertExpectedNotInDatabase();

        sendToMQ1();
        pollRequests(PATH_ID + expectedId);

        assertResponseAsExpected();
    }

    @Test
    public void shouldGetProductWhenMessageIsPushedToMQ2() throws ParserConfigurationException, IOException, SAXException, TransformerException, AuthenticationException, InterruptedException {
        useXmlFromFile(MESSAGE_XML_FILENAME);
        expectFromFile(EXPECTED_RESULT_JSON_FILENAME);

        assertExpectedNotInDatabase();

        sendToMQ2();
        pollRequests(PATH_ID + expectedId);

        assertResponseAsExpected();
    }

    @Test
    public void shouldGetProductWhenMinimalMessageIsPushed() throws ParserConfigurationException, IOException, SAXException, TransformerException, AuthenticationException, InterruptedException {
        useXmlFromFile(MESSAGE_XML_MINIMAL_FILENAME);
        expectFromFile(EXPECTED_RESULT_MINIMAL_JSON_FILENAME);

        assertExpectedNotInDatabase();

        sendToMQ1();
        pollRequests(PATH_ID + expectedId);

        assertResponseAsExpected();
    }

    @Test
    public void shouldUpdateProductColorWhenReferenceDataModified() throws AuthenticationException,
            ParserConfigurationException, IOException, InterruptedException, TransformerException, SAXException {

        updateAndAssertReferenceData(
                MESSAGE_XML_PRODUCT_COLOR_FILENAME,
                MESSAGE_XML_I022_COLOR_FILENAME,
                MESSAGE_XML_I022_COLOR_MODIFIED_FILENAME,
                EXPECTED_RESULT_PRODUCT_COLOR_JSON_FILENAME,
                EXPECTED_RESULT_PRODUCT_COLOR_MODIFIED_JSON_FILENAME,
                COLOUR_COLLECTION
        );
    }

    @Test
    public void shouldUpdateProductPrimarySizeWhenReferenceDataModified() throws AuthenticationException,
            ParserConfigurationException, IOException, InterruptedException, TransformerException, SAXException {

        updateAndAssertReferenceData(
                MESSAGE_XML_PRODUCT_PRIMARY_SIZE_FILENAME,
                MESSAGE_XML_I022_PRIMARY_SIZE_FILENAME,
                MESSAGE_XML_I022_PRIMARY_SIZE_MODIFIED_FILENAME,
                EXPECTED_RESULT_PRODUCT_PRIMARY_SIZE_JSON_FILENAME,
                EXPECTED_RESULT_PRODUCT_PRIMARY_SIZE_MODIFIED_JSON_FILENAME,
                PRIMARY_SIZE_COLLECTION
        );
    }

    private void updateAndAssertReferenceData(String messageXmlProduct, String messageXmlReferenceDataFilename,
                                              String messageXmlReferenceDataModifiedFilename,
                                              String expectedResultProductJsonFilename,
                                              String expectedResultProductModifiedJsonFilename, String collectionName)
            throws ParserConfigurationException, IOException, SAXException,
            TransformerException, AuthenticationException, InterruptedException {

        backupAndClearReferenceData(collectionName);

        try {

            useXmlFromFile(messageXmlReferenceDataFilename);
            sendToI022MQ();

            useXmlFromFile(messageXmlProduct);
            expectFromFile(expectedResultProductJsonFilename);
            assertExpectedNotInDatabase();
            sendToMQ1();

            pollRequests(PATH_ID + expectedId);
            assertResponseAsExpected();

            useXmlFromFile(messageXmlReferenceDataModifiedFilename);
            expectFromFile(expectedResultProductModifiedJsonFilename);
            sendToI022MQ();

            pollRequests(PATH_ID + expectedId);
            assertResponseAsExpected();

        } finally {
            useXmlFromFile(messageXmlReferenceDataFilename);
            sendToI022MQ();
            restoreReferenceData(collectionName);
        }

    }

    private void restoreReferenceData(String collectionName) {

        final String backupCollectionName = getBackupCollectionName(collectionName);

        mongoTemplate.getCollection(backupCollectionName)
                .aggregate(Collections.singletonList(new BasicDBObject("$out", collectionName)));

        mongoTemplate.dropCollection(backupCollectionName);
    }

    private void backupAndClearReferenceData(String collectionName) {

        final String backupCollectionName = getBackupCollectionName(collectionName);

        mongoTemplate.getCollection(collectionName)
                .aggregate(Collections.singletonList(new BasicDBObject("$out", backupCollectionName)));

        mongoTemplate.remove(new Query(), collectionName);
    }

    private String getBackupCollectionName(String collectionName) {
        return collectionName + BACKUP_COLLECTION_NAME_SUFFIX;
    }

    private void sendToI022MQ() throws TransformerException {
        final String message = serialize(document);
        jmsTemplateI022.send(session -> session.createTextMessage(message));
    }

    private void expectFromFile(final String fileName) {
        expected = getJsonFromFile(fileName);
        expectedId = getProductId();
    }

    private void useXmlFromFile(final String fileName) throws ParserConfigurationException, SAXException, IOException {
        document = getDocumentFromFile(fileName);
    }

    private void sendToMQ1() throws TransformerException {
        final String message = serialize(document);
        jmsTemplate1.send(session -> session.createTextMessage(message));
    }

    private void sendToMQ2() throws TransformerException {
        final String message = serialize(document);
        jmsTemplate2.send(session -> session.createTextMessage(message));
    }

    private void pollRequests(final String path) throws InterruptedException, AuthenticationException, IOException {
        Instant start = getCurrentTime();
        Instant expired = start.plus(waitTime, ChronoUnit.SECONDS);
        response = null;
        log.info("Asleep");
        while (!isSuccessfulResponse() && expired.isAfter(getCurrentTime())) {
            sendRequest(path);
            Thread.sleep(POLLING_INTERVAL_MS);
        }
        log.info("Awake");
    }

    private Instant getCurrentTime() {
        return Instant.now();
    }

    private boolean isSuccessfulResponse() {
        return response != null && isResponseStatusSuccess();
    }

    private String getProductId() {
        return expected.get(FIELD_ID).asText();
    }

    private void sendRequest(final String path) throws AuthenticationException, IOException {
        response = httpUtils.sendRequest(baseApiPath + path);
    }

    private void assertExpectedNotInDatabase() {
        final Optional<ProductPlaceholder> product = productRepository.findById(expectedId);
        if (product.isPresent()) {
            log.info("WARNING: Product '{}' left in db, probably from previous failed test. This should not have happened, please investigate the reason... Deleting now ...", product.get().getProductId());
            productRepository.deleteById(expectedId);
        }
    }

    private void assertResponseAsExpected() throws IOException, JSONException {
        assertResponseStatusIsSuccess();
        assertResponseFieldsAsExpected();
    }

    private void assertResponseStatusIsSuccess() {
        assertTrue(isResponseStatusSuccess());
    }

    private void assertResponseFieldsAsExpected() throws JSONException, IOException {
        final JsonNode json = getJsonFromHttpResponse(response);
        //  No extra attributes, and non-strict array ordering
        JSONAssert.assertEquals(expected.toString(), json.toString(), JSONCompareMode.NON_EXTENSIBLE);
        assertThat(SCHEMA_ERROR, json.toString(), matchesJsonSchemaInClasspath(OUTPUT_SCHEMA));
    }

    private boolean isResponseStatusSuccess() {
        log.info("the response is: {}", response.getStatusLine().getStatusCode());
        return response.getStatusLine().getStatusCode() == HttpStatus.OK.value();
    }

}
