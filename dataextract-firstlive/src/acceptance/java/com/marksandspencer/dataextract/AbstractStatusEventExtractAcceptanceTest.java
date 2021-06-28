package com.marksandspencer.dataextract;

import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.dataextract.configuration.DataExtractBlobContext;
import com.marksandspencer.dataextract.configuration.ProcessingConfig;
import com.marksandspencer.dataextract.configuration.ProductConfig;
import com.marksandspencer.dataextract.configuration.UserConfig;
import com.marksandspencer.dataextract.domain.ProductStatusEvent;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.domain.status.ExtractStatus;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.StatusEventRepository;
import com.marksandspencer.dataextract.testutils.StatusEventFactory;
import com.marksandspencer.dataextract.testutils.TestConstant;
import com.marksandspencer.test.utils.raml.RamlValidator;
import io.restassured.RestAssured;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.parsing.Parser;
import io.restassured.response.Response;
import io.restassured.response.ValidatableResponse;
import org.apache.http.HttpStatus;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.zip.GZIPInputStream;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.FAILED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;
import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.when;
import static java.time.temporal.ChronoUnit.HOURS;
import static java.util.Arrays.stream;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.startsWith;


import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
@ActiveProfiles("acceptancetest")
@DirtiesContext
public abstract class AbstractStatusEventExtractAcceptanceTest {

    public static final String USAGE_MESSAGE = "The current test is designed to be run against an empty collection. Use in memory mongo OR a dedicated db instance with empty collection OR refactor the test.";

    protected static final String RESOURCE_URL_HEAD = "https://esdevdataextractblob.blob.core.windows.net";

    protected static final String STATUS_FIELD = "status";

    protected static final String RESOURCE_URL_FIELD = "resourceUrl";

    protected static final String ZIPPED_RESOURCE_URL_FIELD = "zippedResourceUrl";

    protected static final String STARTED_TIME_FIELD = "started";

    protected static final String EXPECTED_TIME_FIELD = "expected";

    protected static final String CREATED_TIME_FIELD = "created";

    protected static final String EXPIRY_TIME_FIELD = "expires";

    protected static final String EXTRACT_CONTENT_SCHEMA_JSON = "contract/raml/responses/product-status-event-extract.schema.json";

    protected static final String IN_PROGRESS_RESPONSE_SCHEMA_JSON = "contract/raml/responses/get-dataextract-inprogress-response.schema.json";

    protected static final String COMPLETED_RESPONSE_SCHEMA_JSON = "contract/raml/responses/get-dataextract-completed-response.schema.json";

    protected static final int NUM_OF_PRODUCT_STATUS_EVENT = 1;

    protected static final String TEST_ID_BASE = "0000";

    protected static final String PRODUCT_STATUS_EVENT_ID_BASE = TEST_ID_BASE + "1";

    private static final String RAML_FOLDER_PATH = "contract/raml-deref/";

    private static final String[] SCHEMA_EXTENSIONS = {"schema.json"};

    @LocalServerPort
    protected int port;

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();

    @BeforeAll
    public static void setUpEnvVars() throws Exception {
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
    }

    @Autowired
    protected ProductConfig productConfig;

    @Autowired
    protected DataExtractStatusRepository dataExtractStatusRepository;

    @Autowired
    protected StatusEventRepository productRepository;

    @Autowired
    protected UserConfig userConfig;

    protected List<ProductStatusEvent> productStatusEvents = new ArrayList<>(NUM_OF_PRODUCT_STATUS_EVENT);

    protected abstract String getExtractName();

    protected abstract String getRequestPath();

    protected abstract DataExtractBlobContext getBlobContext();

    protected abstract DataExtractBlobContext getZippedBlobContext();

    protected abstract ProcessingConfig getProcessingConfig();

    protected abstract Collection<ProductStatusEvent> getExpectedProducts();

    @BeforeEach
    public void setup() {
        setAuthentication();
        assertEmptyCollection();
        buildTestFixture();
    }

    @AfterEach
    public void teardown() {
        clearUpTestFixure();
    }

    @Test
    public void shouldStartExtractionWhenFirstExtract() {
        givenFirstExtract();

        sendExtractRequestAndAssertStartedResponse();

        //Not to affect the subsequent tests
        waitForCompletion();
    }

    @Test
    public void shouldStartExtractionWhenExtractExpired() {
        givenExtractExpired();

        sendExtractRequestAndAssertStartedResponse();

        //Not to effect the subsequent tests
        waitForCompletion();
    }

    private void sendExtractRequestAndAssertStartedResponse() {
        ValidatableResponse body =
                when()
                        .get(getPath())
                .then()
                        .statusCode(HttpStatus.SC_ACCEPTED)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(IN_PROGRESS_RESPONSE_SCHEMA_JSON))
                        .body(STATUS_FIELD, is(STARTED.name()))
                        .body(RESOURCE_URL_FIELD, startsWith(getResourceUrlHead()))
                        .body(ZIPPED_RESOURCE_URL_FIELD, startsWith(getZippedResourceUrlHead()));

        assertStartAndExpectedTime(body);
    }

    @Test
    public void shouldNotifyAboutOngoingExtractionWhenExtractStarted() {
        givenExtractStarted();

        sendExtractRequestAndAssertInProgressResponse();
    }

    private void sendExtractRequestAndAssertInProgressResponse() {
        ValidatableResponse body =
                when()
                        .get(getPath())
                .then()
                        .statusCode(HttpStatus.SC_ACCEPTED)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(IN_PROGRESS_RESPONSE_SCHEMA_JSON))
                        .body(STATUS_FIELD, is(ExtractStatus.IN_PROGRESS.name()))
                        .body(RESOURCE_URL_FIELD, startsWith(getResourceUrlHead()))
                        .body(ZIPPED_RESOURCE_URL_FIELD, startsWith(getZippedResourceUrlHead()));

        assertStartAndExpectedTime(body);
    }

    @Test
    public void shouldProvideCompletedMessageWhenExtractionCompletedAndNotExpired() {
        givenFirstExtract();

        startExtraction();

        waitForCompletion();

        sendExtractRequestAndAssertCompletedResponse();
    }

    @Test
    public void shouldProvideValidBlobUrlInCompletedMessage() throws IOException {
        givenFirstExtract();

        startExtraction();

        waitForCompletion();

        ValidatableResponse completedMessage = sendExtractRequestAndAssertCompletedResponse();

        String sasUri = getSasUri(completedMessage);

        ValidatableResponse blobContent =
                when()
                    .get(sasUri)
                .then()
                    .statusCode(HttpStatus.SC_OK)
                    .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(EXTRACT_CONTENT_SCHEMA_JSON));

        ProductStatusEvent[] products =
                blobContent
                        .defaultParser(Parser.JSON) //need to specify the JSON parser explicitly because the response comes back as application/octet-stream
                        .extract().as(ProductStatusEvent[].class);

        Collection<ProductStatusEvent> expectedProducts = getExpectedProducts();

        assertThat(products.length, is(expectedProducts.size()));
    }

    @Test
    public void shouldProvideValidZippedBlobUrlInCompletedMessage() throws IOException {
        givenFirstExtract();

        startExtraction();

        waitForCompletion();

        ValidatableResponse completedMessage = sendExtractRequestAndAssertCompletedResponse();

        String sasZippedUri = getSasZippedUri(completedMessage);

        Response response =
                when()
                        .get(sasZippedUri)
                        .then()
                        .statusCode(HttpStatus.SC_OK)
                        .extract()
                        .response();

        String content = extractUnZipValidateAndReturnContent(response);

        ObjectMapper mapper = new ObjectMapper();

        ProductStatusEvent[] products = mapper.readValue(content, ProductStatusEvent[].class);

        Collection<ProductStatusEvent> expectedProducts = getExpectedProducts();

        assertThat(products.length, is(expectedProducts.size()));
    }

    private String extractUnZipValidateAndReturnContent(Response response) throws IOException {
        byte[] contentAsByte = response.asByteArray();

        String content = "";
        try (
                GZIPInputStream gzis = new GZIPInputStream(new ByteArrayInputStream(contentAsByte));
                InputStreamReader reader = new InputStreamReader(gzis);
                BufferedReader in = new BufferedReader(reader)
        ) {
            String read;
            while ((read = in.readLine()) != null) {
                content = content + read;
            }
        }

        JsonSchemaValidator jsonSchemaValidator = JsonSchemaValidator.matchesJsonSchemaInClasspath(EXTRACT_CONTENT_SCHEMA_JSON);

        assertTrue(jsonSchemaValidator.matches(content));

        return content;
    }

    private ValidatableResponse sendExtractRequestAndAssertCompletedResponse() {
        ValidatableResponse completedMessage =
                when()
                        .get(getPath())
                .then()
                        .statusCode(HttpStatus.SC_CREATED)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(COMPLETED_RESPONSE_SCHEMA_JSON))
                        .body(STATUS_FIELD, is(COMPLETED.name()))
                        .body(RESOURCE_URL_FIELD, startsWith(getResourceUrlHead()))
                        .body(ZIPPED_RESOURCE_URL_FIELD, startsWith(getZippedResourceUrlHead()));

        assertCreatedAndExpiryTime(completedMessage);

        return completedMessage;
    }

    protected void setAuthentication() {
        final UserConfig.User user = userConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());
    }

    private void assertEmptyCollection() {
        long numOfProductsBeforeTest = productRepository.count();
        assertThat(USAGE_MESSAGE, numOfProductsBeforeTest, is(0L));
    }

    private void buildTestFixture() {
        createTestProducts();
        ensureStatusEmpty();
    }

    private void createTestProducts() {
        createTestProducts("ClothingAndHome", NUM_OF_PRODUCT_STATUS_EVENT, PRODUCT_STATUS_EVENT_ID_BASE, productStatusEvents);
        setConsumerInformationNumberOfServing(productStatusEvents.get(0));
    }

    private void createTestProducts(String type, int number, String idBase, Collection<ProductStatusEvent> testProducts) {
        for (int index = 0; index < number; index++) {
            ProductStatusEvent testProduct = createTestProduct(idBase + (index + 1), type);
            testProducts.add(testProduct);
        }
    }

    private ProductStatusEvent createTestProduct(String id, String type) {
        ProductStatusEvent testProduct = StatusEventFactory.getDefaultProduct();
        testProduct.setProductId(id);
        testProduct.setAssortmentListType(type);
        testProduct.setFirstStatusEvent(true);
        productRepository.save(testProduct);
        return testProduct;
    }

    private void clearUpTestFixure() {
        deleteTestProducts();
        ensureStatusEmpty();
    }

    private void setConsumerInformationNumberOfServing(ProductStatusEvent testProduct) {
        productRepository.save(testProduct);
    }

    private void deleteTestProducts() {
        productRepository.deleteAll(productStatusEvents);
    }

    private String getPath() {
        return productConfig.getEndpoint() + ":" + port + getRequestPath();
    }

    private String getSasUri(ValidatableResponse body) throws UnsupportedEncodingException {
        String sasUri = body.extract().path(RESOURCE_URL_FIELD);

        return URLDecoder.decode(sasUri, "UTF-8");
    }

    private String getSasZippedUri(ValidatableResponse body) throws UnsupportedEncodingException {
        String sasZipUri = body.extract().path(ZIPPED_RESOURCE_URL_FIELD);

        return URLDecoder.decode(sasZipUri, "UTF-8");
    }

    private void givenFirstExtract() {
        ensureStatusEmpty();
    }

    private void givenExtractExpired() {
        ensureStatusEmpty();

        DataExtractStatus dataExtractStatus  = new DataExtractStatus(getExtractName(), getTimeOutsideInterval(), COMPLETED, TestConstant.DATAEXTRACT_FIRSTLIVE_URL);
        dataExtractStatusRepository.save(dataExtractStatus);
    }

    private void givenExtractStarted() {
        ensureStatusEmpty();

        DataExtractStatus dataExtractStatus  = new DataExtractStatus(getExtractName(), getCurrentTime(), STARTED, TestConstant.DATAEXTRACT_FIRSTLIVE_URL);
        dataExtractStatusRepository.save(dataExtractStatus);
    }

    private void ensureStatusEmpty() {
        DataExtractStatus dataExtractStatus  = dataExtractStatusRepository.findByExtractNameAndExtractUrl(getExtractName(), TestConstant.DATAEXTRACT_FIRSTLIVE_URL);
        if (dataExtractStatus != null) {
            dataExtractStatusRepository.deleteById(dataExtractStatus.getId());
        }
    }

    private Instant getTimeOutsideInterval() {
        return Instant.now().minus(getProcessingConfig().getExtractInterval() + 3, HOURS);
    }

    private Instant getCurrentTime() {
        return Instant.now();
    }

    private void startExtraction() {
        sendExtractRequestAndAssertStartedResponse();
    }

    private void waitForCompletion() {
        Instant start = getCurrentTime();
        int waitingTimeInsSec =  getProcessingConfig().getEstimatedTimeToCreateInSec() * 3;
        Instant expired = start.plus(waitingTimeInsSec, ChronoUnit.SECONDS);

        while (expired.isAfter(getCurrentTime())) {
            try {
                Thread.sleep( 1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
                fail("Waiting for extraction completion has been interrupted unexpectedly.");
            }

            DataExtractStatus dataExtractStatus  = dataExtractStatusRepository.findByExtractName(getExtractName());
            if (dataExtractStatus.getExtractStatus().equals(COMPLETED)) {
                return;
            } else if (dataExtractStatus.getExtractStatus().equals(FAILED)) {
                fail("Extract failed");
            }
        }

        fail("Extraction has not completed within the expected time frame.");
    }

    private void assertStartAndExpectedTime(ValidatableResponse body) {
        String started = body.extract().path(STARTED_TIME_FIELD);
        String expected = body.extract().path(EXPECTED_TIME_FIELD);

        Instant startedAt = Instant.parse(started);
        Instant expectedAt = Instant.parse(expected);

        assertEquals(getProcessingConfig().getEstimatedTimeToCreateInSec(), ChronoUnit.SECONDS.between(startedAt, expectedAt));
    }

    private void assertCreatedAndExpiryTime(ValidatableResponse body) {
        String created = body.extract().path(CREATED_TIME_FIELD);
        String expires = body.extract().path(EXPIRY_TIME_FIELD);

        Instant createdAt = Instant.parse(created);
        Instant expiresAt = Instant.parse(expires);

        assertEquals(getProcessingConfig().getExtractInterval(), ChronoUnit.HOURS.between(createdAt, expiresAt));
    }

    private String getResourceUrlHead() {
        return RESOURCE_URL_HEAD + "/" + getBlobContext().getContainerName() + "/" + getBlobContext().getBlobName();
    }

    private String getZippedResourceUrlHead() {
        return RESOURCE_URL_HEAD + "/" + getZippedBlobContext().getContainerName() + "/" + getZippedBlobContext().getBlobName();
    }

    protected <T> Collection<T> allElementsOf(Collection<T>... collections) {
        List<T> mergedCollection = new ArrayList<>();

        stream(collections).forEach(mergedCollection::addAll);

        return mergedCollection;
    }

    @Test
    public void shouldValidateRamlForApiConsole() {
        final List<String> validationResults = RamlValidator.validateRamlForApiConsole(RAML_FOLDER_PATH, "api.raml", SCHEMA_EXTENSIONS);
        assertTrue(validationResults.isEmpty());
    }

}
