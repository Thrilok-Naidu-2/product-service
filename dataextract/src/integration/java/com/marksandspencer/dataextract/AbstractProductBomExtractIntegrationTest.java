package com.marksandspencer.dataextract;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.Appender;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.dataextract.configuration.BlobAccountConfig;
import com.marksandspencer.dataextract.configuration.CommonProcessingConfig;
import com.marksandspencer.dataextract.configuration.ProductConfig;
import com.marksandspencer.dataextract.configuration.UserConfig;
import com.marksandspencer.dataextract.domain.Product;
import com.marksandspencer.dataextract.domain.projections.ProductWithBom;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.domain.status.ExtractStatus;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.ProductRepository;
import com.marksandspencer.dataextract.testutils.ProductFactory;
import com.marksandspencer.utils.files.FileUtils;
import com.marksandspencer.utils.raml.RamlValidator;
import io.restassured.RestAssured;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.parsing.Parser;
import io.restassured.response.Response;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;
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
import java.util.List;
import java.util.SimpleTimeZone;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;
import java.util.zip.GZIPInputStream;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.FAILED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;
import static com.marksandspencer.utils.json.util.JsonUtil.getJsonNodeFromString;
import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.when;
import static java.time.temporal.ChronoUnit.HOURS;
import static java.util.Arrays.asList;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.springframework.test.util.AssertionErrors.assertTrue;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = {"security.basic.enabled = false"})
@ActiveProfiles("integrationtest")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class AbstractProductBomExtractIntegrationTest {

    public static final String USAGE_MESSAGE = "The current test is designed to be run against an empty collection. Use in memory mongo OR a dedicated db instance with empty collection OR refactor the test.";

    @Value("${spring.profiles.active}")
    private String profile;

    private static final int HTTP_CODE_OK = 200;

    private static final String PRODUCT_ID = "1234";

    private static final int HTTP_CODE_CREATED = 201;

    protected static final int HTTP_CODE_ACCEPTED = 202;

    protected static final String RESOURCE_URL_HEAD = "https://devdataextractblob.blob.core.windows.net";

    protected static final String STATUS_FIELD = "status";

    protected static final String RESOURCE_URL_FIELD = "resourceUrl";

    protected static final String ZIPPED_RESOURCE_URL_FIELD = "zippedResourceUrl";

    protected static final String STARTED_TIME_FIELD = "started";

    protected static final String EXPECTED_TIME_FIELD = "expected";

    protected static final String CREATED_TIME_FIELD = "created";

    protected static final String EXPIRY_TIME_FIELD = "expires";

    private static final String blobName = "bomproduct.json";

    private static final String zippedBlobName = "bomproduct.json.gz";

    protected static final String EXTRACT_PRODUCT_BOM_CONTENT_SCHEMA_JSON = "contract/raml/responses/products-extract-boms.schema.json";

    protected static final String IN_PROGRESS_RESPONSE_SCHEMA_JSON = "contract/raml/responses/get-dataextract-inprogress-response.schema.json";

    protected static final String COMPLETED_RESPONSE_SCHEMA_JSON = "contract/raml/responses/get-dataextract-completed-response.schema.json";

    private static final String RAML_FOLDER_PATH = "contract/raml-deref/";

    private String baseUrl = "http://localhost:";

    private static final String[] SCHEMA_EXTENSIONS = {"schema.json"};

    protected abstract String getDataExtractPath();

    protected abstract String getExpectedJsonPath();

    @LocalServerPort
    protected int port;

    @Autowired
    protected ProductConfig productConfig;

    @Autowired
    protected DataExtractStatusRepository dataExtractStatusRepository;

    @Autowired
    protected ProductRepository productRepository;

    @Autowired
    protected UserConfig userConfig;

    @Autowired
    BlobAccountConfig blobAccountConfig;

    @Mock
    Appender<ILoggingEvent> appender;

    @Captor
    ArgumentCaptor<ILoggingEvent> captor;

    protected abstract String getExtractName();

    protected abstract String getRequestPath();

    @Autowired
    protected CommonProcessingConfig processingConfig;

    @BeforeAll
    public void testSetup() {
        TimeZone.setDefault(SimpleTimeZone.getTimeZone("UTC"));
    }

    @BeforeEach
    public void setup() {
        setAuthentication();
        assertEmptyCollection();
        buildTestFixture();
        ch.qos.logback.classic.Logger logger = (ch.qos.logback.classic.Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        logger.addAppender(appender);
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
                        .statusCode(HTTP_CODE_ACCEPTED)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(IN_PROGRESS_RESPONSE_SCHEMA_JSON))
                        .body(STATUS_FIELD, is(STARTED.name()));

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
                        .statusCode(HTTP_CODE_ACCEPTED)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(IN_PROGRESS_RESPONSE_SCHEMA_JSON))
                        .body(STATUS_FIELD, is(ExtractStatus.IN_PROGRESS.name()));

        assertStartAndExpectedTime(body);
    }

    @Test
    public void shouldProvideCompletedMessageWhenExtractionCompletedAndNotExpired() {
        givenFirstExtract();

        sendExtractRequestAndAssertStartedResponse();

        waitForCompletion();

        sendExtractRequestAndAssertCompletedResponse();
    }

    //This test requires the system time to be in UTC timezone
    @Test
    public void shouldProvideValidBlobUrlInCompletedMessage() throws IOException {
        givenFirstExtract();

        sendExtractRequestAndAssertStartedResponse();

        waitForCompletion();

        ValidatableResponse completedMessage = sendExtractRequestAndAssertCompletedResponse();

        String sasUri = getSasUri(completedMessage);

        ValidatableResponse blobContent =
                when()
                    .get(sasUri)
                .then()
                    .statusCode(HTTP_CODE_OK)
                    .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(EXTRACT_PRODUCT_BOM_CONTENT_SCHEMA_JSON));

        ProductWithBom [] productsWithBom =
                blobContent
                        .defaultParser(Parser.JSON) //need to specify the JSON parser explicitly because the response comes back as application/octet-stream
                        .extract().as(ProductWithBom [].class);

        assertThat(productsWithBom.length, is(expectedProductsBom().size()));
        assertTrue("Expected products missing from results", asList(productsWithBom).containsAll(expectedProductsBom()));

        Response response = when().get(sasUri).then().statusCode(HTTP_CODE_OK).extract().response();
        final JsonNode actualJson = getJsonNodeFromString(response.body().prettyPrint());
        String expectedJson = FileUtils.getJsonFromFile(getExpectedJsonPath()).toString();
        JSONAssert.assertEquals(expectedJson.toString(), actualJson.toString(), JSONCompareMode.NON_EXTENSIBLE);
        try {
            TimeUnit.SECONDS.sleep(200);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        verify(appender, atLeastOnce()).doAppend(captor.capture());
        final String expectedWarning = "DataExtract pods is Running";
        Assertions.assertTrue(
                captor.getAllValues().stream()
                        .filter(event -> Level.INFO.equals(event.getLevel()))
                        .map(ILoggingEvent::getFormattedMessage)
                        .anyMatch(expectedWarning::equals)
        );
    }

    //This test requires the system time to be in UTC timezone
    @Test
    public void shouldProvideValidZippedBlobUrlInCompletedMessage() throws IOException {

        givenFirstExtract();

        sendExtractRequestAndAssertStartedResponse();

        waitForCompletion();

        ValidatableResponse completedMessage = sendExtractRequestAndAssertCompletedResponse();

        String sasZippedUri = getSasZippedUri(completedMessage);

        Response response =
                when().get(sasZippedUri).then().statusCode(HTTP_CODE_OK).extract().response();

        String content = extractUnZipValidateAndReturnContent(response);

        ObjectMapper mapper = new ObjectMapper();

        ProductWithBom [] productWithBom = mapper.readValue(content, ProductWithBom [].class);

        assertThat(productWithBom.length, is(expectedProductsBom().size()));
        assertTrue("Expected products missing from results", asList(productWithBom).containsAll(expectedProductsBom()));

        String expected = FileUtils.getJsonFromFile(getExpectedJsonPath()).toString();
        JSONAssert.assertEquals(expected, content, JSONCompareMode.NON_EXTENSIBLE);

    }

    @Test
    public void shouldValidateRamlForApiConsole() {
        final List<String> validationResults = RamlValidator.validateRamlForApiConsole(RAML_FOLDER_PATH, "api.raml", SCHEMA_EXTENSIONS);
        Assertions.assertTrue(validationResults.isEmpty());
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

        JsonSchemaValidator jsonSchemaValidator = JsonSchemaValidator.matchesJsonSchemaInClasspath(EXTRACT_PRODUCT_BOM_CONTENT_SCHEMA_JSON);

        assertTrue("Expected schema to validate json", jsonSchemaValidator.matches(content));

        return content;
    }

    private ValidatableResponse sendExtractRequestAndAssertCompletedResponse() {
        ValidatableResponse completedMessage =
                when()
                        .get(getPath())
                .then()
                        .statusCode(HTTP_CODE_CREATED)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(COMPLETED_RESPONSE_SCHEMA_JSON))
                        .body(STATUS_FIELD, is(COMPLETED.name()));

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
        createTestProduct(PRODUCT_ID);
        ensureStatusEmpty();
    }



    private Product createTestProduct(String id) {
        Product testProduct = ProductFactory.getDefaultProduct();
        testProduct.setProductId(id);
        productRepository.save(testProduct);
        return testProduct;
    }

    private void clearUpTestFixure() {
        deleteTestProducts();
        ensureStatusEmpty();
    }


    private void deleteTestProducts() {
        productRepository.deleteAll();
    }

    private String getPath() {
        return baseUrl + port + getDataExtractPath();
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

        DataExtractStatus dataExtractStatus  = new DataExtractStatus(getExtractName(), getTimeOutsideInterval(), COMPLETED,  getRequestPath() , null, null);
        dataExtractStatusRepository.save(dataExtractStatus);
    }

    private void givenExtractStarted() {
        ensureStatusEmpty();

        DataExtractStatus dataExtractStatus  = new DataExtractStatus(getExtractName(), getCurrentTime(), STARTED, getRequestPath(), null, null);
        dataExtractStatus.setBlobName(blobName);
        dataExtractStatus.setZippedBlobName(zippedBlobName);
        dataExtractStatusRepository.save(dataExtractStatus);
        dataExtractStatusRepository.save(dataExtractStatus);
    }

    private void ensureStatusEmpty() {
        DataExtractStatus dataExtractStatus  = dataExtractStatusRepository.findByExtractName(getExtractName());
        if (dataExtractStatus != null) {
            dataExtractStatusRepository.deleteById(dataExtractStatus.getId());
        }
    }

    private Instant getTimeOutsideInterval() {
        return Instant.now().minus(blobAccountConfig.getAccessExpiryInHours(getExtractName()) + 3, HOURS);
    }

    private Instant getCurrentTime() {
        return Instant.now();
    }



    private void waitForCompletion() {
        Instant start = getCurrentTime();
        int waitingTimeInsSec = Integer.parseInt(processingConfig.getEstimatedTimeToCreateInSec(getExtractName())) * 1;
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

        assertEquals(Integer.parseInt(processingConfig.getEstimatedTimeToCreateInSec(getExtractName())), ChronoUnit.SECONDS.between(startedAt, expectedAt));
    }

    private void assertCreatedAndExpiryTime(ValidatableResponse body) {
        String created = body.extract().path(CREATED_TIME_FIELD);
        String expires = body.extract().path(EXPIRY_TIME_FIELD);

        Instant createdAt = Instant.parse(created);
        Instant expiresAt = Instant.parse(expires);

        assertEquals(blobAccountConfig.getAccessExpiryInHours(getExtractName()), ChronoUnit.HOURS.between(createdAt, expiresAt));
    }

    private List<ProductWithBom> expectedProductsBom() {
        List<ProductWithBom> productWithBomList = new ArrayList<>();
        Product testProduct = ProductFactory.getDefaultProduct();
        productWithBomList.add(new ProductWithBom(PRODUCT_ID, testProduct.getBoms()));
        return productWithBomList;
    }


}
