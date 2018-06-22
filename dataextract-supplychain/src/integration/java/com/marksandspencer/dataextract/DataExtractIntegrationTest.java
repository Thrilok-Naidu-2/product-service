package com.marksandspencer.dataextract;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.blob.model.BlobContext;
import com.marksandspencer.dataextract.configuration.ProductBlobStorageConfig;
import com.marksandspencer.dataextract.configuration.ProductConfig;
import com.marksandspencer.dataextract.configuration.UserConfig;
import com.marksandspencer.dataextract.domain.DataExtractStatus;
import com.marksandspencer.dataextract.domain.ExtractStatus;
import com.marksandspencer.dataextract.domain.Product;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.ProductRepository;
import com.marksandspencer.dataextract.testutils.ProductFactory;
import io.restassured.RestAssured;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.parsing.Parser;
import io.restassured.response.Response;
import io.restassured.response.ValidatableResponse;
import org.junit.After;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.zip.GZIPInputStream;

import static com.marksandspencer.dataextract.configuration.Constant.EXTRACT_NAME;
import static com.marksandspencer.dataextract.domain.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.ExtractStatus.FAILED;
import static com.marksandspencer.dataextract.domain.ExtractStatus.STARTED;
import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.when;
import static java.time.temporal.ChronoUnit.HOURS;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = {"security.basic.enabled = false"})
@ActiveProfiles("test")
public class DataExtractIntegrationTest {

    private static final int HTTP_CODE_OK = 200;

    private static final int HTTP_CODE_CREATED = 201;

    private static final int HTTP_CODE_ACCEPTED = 202;

    private static final String DATA_EXTRACT_PATH = "/api/products/v1/context/dataextract/supplyChainMethod";

    private static final String RESOURCE_URL_HEAD = "https://devdataextractblob.blob.core.windows.net";

    private static final String STATUS_FIELD = "status";

    private static final String MESSAGE_FIELD = "message";

    private static final String RESOURCE_URL_FIELD = "resourceUrl";

    private static final String RESOURCE_URL_ZIPPED_FIELD = "zippedResourceUrl";

    private static final String STARTED_TIME_FIELD = "started";

    private static final String EXPECTED_TIME_FIELD = "expected";

    private static final String CREATED_TIME_FIELD = "created";

    private static final String EXPIRY_TIME_FIELD = "expires";

    private static final String EXTRACT_CONTENT_SCHEMA_JSON = "contract/raml/responses/products-extract-supplychain.schema.json";

    private static final String IN_PROGRESS_RESPONSE_SCHEMA_JSON = "contract/raml/responses/get-dataextract-inprogress-response.schema.json";

    private static final String COMPLETED_RESPONSE_SCHEMA_JSON = "contract/raml/responses/get-dataextract-completed-response.schema.json";

    @LocalServerPort
    private int port;

    @Autowired
    private ProductBlobStorageConfig blobStorageConfig;

    @Autowired
    private ProductConfig productConfig;

    @Autowired
    private BlobContext productBlobContextJson;

    @Autowired
    private BlobContext productBlobContextZipped;

    @Autowired
    private DataExtractStatusRepository dataExtractStatusRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    protected UserConfig userConfig;

    private Product testProduct;

    @Before
    public void setup() {
        setAuthentication();
        buildTestFixture();
    }

    @After
    public void teardown() {
        clearUpTestFixure();
    }

    @Test
    public void shouldStartExtractionWhenFristExtract() {
        givenFirstExtract();

        sendExtractRequestAndAssertStartedResponse();

        //To avoid effecting the following tests
        waitForCompletion();
    }

    @Test
    public void shouldStartExtractionWhenExtractExpired() {
        givenExtractExpired();

        sendExtractRequestAndAssertStartedResponse();

        //To avoid effecting the following tests
        waitForCompletion();
    }

    private void sendExtractRequestAndAssertStartedResponse() {
        final ValidatableResponse body =
                when()
                        .get(getPath())
                .then()
                        .statusCode(HTTP_CODE_ACCEPTED)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(IN_PROGRESS_RESPONSE_SCHEMA_JSON))
                        .body(STATUS_FIELD, is(STARTED.name()))
                        .body(RESOURCE_URL_FIELD, startsWith(getResourceUrlHead()))
                        .body(RESOURCE_URL_ZIPPED_FIELD, startsWith(getZippedResourceUrlHead()));

        assertStartAndExpectedTime(body);
    }

    @Test
    public void shouldNotifyAboutOngoingExtractionWhenExtractStarted() {
        givenExtractStarted();

        sendExtractRequestAndAssertInProgressResponse();
    }

    private void sendExtractRequestAndAssertInProgressResponse() {
        final ValidatableResponse body =
                when()
                        .get(getPath())
                .then()
                        .statusCode(HTTP_CODE_ACCEPTED)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(IN_PROGRESS_RESPONSE_SCHEMA_JSON))
                        .body(STATUS_FIELD, is(ExtractStatus.IN_PROGRESS.name()))
                        .body(RESOURCE_URL_FIELD, startsWith(getResourceUrlHead()))
                        .body(RESOURCE_URL_ZIPPED_FIELD, startsWith(getZippedResourceUrlHead()));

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
    public void shouldProvideValidBlobUrlInCompletedMessage() throws UnsupportedEncodingException {
        givenFirstExtract();

        startExtraction();

        waitForCompletion();

        final ValidatableResponse completedMessage = sendExtractRequestAndAssertCompletedResponse();

        final String sasUri = getSasUri(completedMessage);

        final ValidatableResponse blobContent =
                when()
                        .get(sasUri)
                .then()
                        .statusCode(HTTP_CODE_OK)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(EXTRACT_CONTENT_SCHEMA_JSON));

        final Product[] products =
                blobContent
                        .defaultParser(Parser.JSON) //need to specify the JSON parser explicitly because the response comes back as application/octet-stream
                        .extract().as(Product[].class);

        assertThat(products.length, greaterThanOrEqualTo(1));
        assertTrue(Arrays.stream(products).allMatch(product -> product.getSupplyChainmethod().equals("Y")));
    }

    @Ignore
    @Test
    public void shouldProvideValidZippedBlobUrlInCompletedMessage() throws IOException {
        givenFirstExtract();

        startExtraction();

        waitForCompletion();

        final ValidatableResponse completedMessage = sendExtractRequestAndAssertCompletedResponse();

        final String sasZipUri = getZippedSasUri(completedMessage);

        final Response blobContent =
                when()
                        .get(sasZipUri)
                .then()
                        .statusCode(HTTP_CODE_OK)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(EXTRACT_CONTENT_SCHEMA_JSON))
                .extract().response();

        final String content = extractUnZipValidateAndReturnContent(blobContent);

        final ObjectMapper mapper = new ObjectMapper();

        final Product[] products = mapper.readValue(content, Product[].class);

        assertThat(products.length, greaterThanOrEqualTo(1));
        assertTrue(Arrays.stream(products).allMatch(product -> product.getSupplyChainmethod().equals("Y")));
    }

    private ValidatableResponse sendExtractRequestAndAssertCompletedResponse() {
        final ValidatableResponse completedMessage =
                when()
                        .get(getPath())
                .then()
                        .statusCode(HTTP_CODE_CREATED)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(COMPLETED_RESPONSE_SCHEMA_JSON))
                        .body(STATUS_FIELD, is(COMPLETED.name()))
                        .body(RESOURCE_URL_FIELD, startsWith(getResourceUrlHead()))
                        .body(RESOURCE_URL_ZIPPED_FIELD, startsWith(getZippedResourceUrlHead()));

        assertCreatedAndExpiryTime(completedMessage);

        return completedMessage;
    }

    private String extractUnZipValidateAndReturnContent(final Response response) throws IOException {
        final byte[] contentAsByte = response.asByteArray();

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

        final JsonSchemaValidator jsonSchemaValidator = JsonSchemaValidator.matchesJsonSchemaInClasspath(EXTRACT_CONTENT_SCHEMA_JSON);

        assertTrue("Expected schema to validate json", jsonSchemaValidator.matches(content));

        return content;
    }

    private void buildTestFixture() {
        createTestProduct();
        ensureStatusEmpty();
    }

    protected void setAuthentication() {
        final UserConfig.User user = userConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());
    }

    private void createTestProduct() {
        testProduct = ProductFactory.getDefaultProduct();
        productRepository.save(testProduct);
    }

    private void clearUpTestFixure() {
        deleteTestProduct();
        ensureStatusEmpty();
    }

    private void deleteTestProduct() {
        productRepository.delete(testProduct.getProductId());
    }


    private String getPath() {
        return productConfig.getEndpoint() + ":" + port + DATA_EXTRACT_PATH;
    }

    private String getSasUri(final ValidatableResponse body) throws UnsupportedEncodingException {
        final String sasUri = body.extract().path(RESOURCE_URL_FIELD);

        final String decodedSasUri = URLDecoder.decode(sasUri, "UTF-8");

        return decodedSasUri;
    }

    private String getZippedSasUri(final ValidatableResponse body) throws UnsupportedEncodingException {
        final String sasUri = body.extract().path(RESOURCE_URL_ZIPPED_FIELD);

        return URLDecoder.decode(sasUri, "UTF-8");
    }

    private void givenFirstExtract() {
        ensureStatusEmpty();
    }

    private void givenExtractExpired() {
        ensureStatusEmpty();

        final DataExtractStatus dataExtractStatus  = new DataExtractStatus(EXTRACT_NAME, getTimeOutsideInterval(), COMPLETED);
        dataExtractStatusRepository.save(dataExtractStatus);
    }

    private void givenExtractStarted() {
        ensureStatusEmpty();

        final DataExtractStatus dataExtractStatus  = new DataExtractStatus(EXTRACT_NAME, getCurrentTime(), STARTED);
        dataExtractStatusRepository.save(dataExtractStatus);
    }

    private void ensureStatusEmpty() {
        final DataExtractStatus dataExtractStatus  = dataExtractStatusRepository.findByExtractName(EXTRACT_NAME);
        if (dataExtractStatus != null) {
            dataExtractStatusRepository.delete(dataExtractStatus.getId());
        }
    }

    private Instant getTimeOutsideInterval() {
        return Instant.now().minus(productBlobContextJson.getAccessExpiryInHours(), HOURS);
    }

    private Instant getCurrentTime() {
        return Instant.now();
    }

    private void startExtraction() {
        sendExtractRequestAndAssertStartedResponse();
    }

    private void waitForCompletion() {
        //TODO: timing is set to an experimental value, would be good to improve it as part tof MFS-437

        final int estimatedTimeToCreateInSec = productConfig.getEstimatedTimeToCreateInSec();
        final Instant start = getCurrentTime();
        final int waitingTimeInsSec =  estimatedTimeToCreateInSec * 3;
        final Instant expired = start.plus(waitingTimeInsSec, ChronoUnit.SECONDS);

        while (expired.isAfter(getCurrentTime())) {
            //Note: currently with Azure mongo we need to wait with getting the status until the dataextract query has been finished
            //otherwise we get cursor error. See MFS-437. The current value should be relative safe on the current dev env, but this
            //is not a robust solution and need to be refactored. (May be to use in-memory mongo.)
            try {
                Thread.sleep(estimatedTimeToCreateInSec * 1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
                fail("Waiting for extraction completion has been interrupted unexpectedly.");
            }

            final DataExtractStatus dataExtractStatus  = dataExtractStatusRepository.findByExtractName(EXTRACT_NAME);
            if (dataExtractStatus.getExtractStatus().equals(COMPLETED)) {
                return;
            } else if (dataExtractStatus.getExtractStatus().equals(FAILED)) {
                fail("Extract failed");
            }
        }

        fail("Extraction has not completed within the expected time frame.");
    }

    private void assertStartAndExpectedTime(final ValidatableResponse body) {
        final String started = body.extract().path(STARTED_TIME_FIELD);
        final String expected = body.extract().path(EXPECTED_TIME_FIELD);

        final Instant startedAt = Instant.parse(started);
        final Instant expectedAt = Instant.parse(expected);

        assertEquals(productConfig.getEstimatedTimeToCreateInSec(), ChronoUnit.SECONDS.between(startedAt, expectedAt));
    }

    private void assertCreatedAndExpiryTime(final ValidatableResponse body) {
        final String created = body.extract().path(CREATED_TIME_FIELD);
        final String expires = body.extract().path(EXPIRY_TIME_FIELD);

        final Instant createdAt = Instant.parse(created);
        final Instant expiresAt = Instant.parse(expires);

        assertEquals(productBlobContextJson.getAccessExpiryInHours() - 1, ChronoUnit.HOURS.between(createdAt, expiresAt));
    }

    private String getResourceUrlHead() {
        return RESOURCE_URL_HEAD + "/" + productBlobContextJson.getContainerName() + "/" + productBlobContextJson.getBlobName();
    }

    private String getZippedResourceUrlHead() {
        return RESOURCE_URL_HEAD + "/" + productBlobContextZipped.getContainerName() + "/" + productBlobContextZipped.getBlobName();
    }

}
