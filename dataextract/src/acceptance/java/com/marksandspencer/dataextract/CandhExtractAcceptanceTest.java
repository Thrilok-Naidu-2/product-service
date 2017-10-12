package com.marksandspencer.dataextract;

import com.marksandspencer.dataextract.configuration.CandhExtractConfig;
import com.marksandspencer.dataextract.configuration.CandhExtractProcessingConfig;
import com.marksandspencer.dataextract.configuration.DataExtractBlobContext;
import com.marksandspencer.dataextract.configuration.ProductConfig;
import com.marksandspencer.dataextract.domain.Product;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.domain.status.ExtractStatus;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.ProductRepository;
import com.marksandspencer.dataextract.testutils.ProductFactory;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.parsing.Parser;
import io.restassured.response.ValidatableResponse;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static com.marksandspencer.dataextract.domain.Product.AssortmentListType.C_AND_H;
import static com.marksandspencer.dataextract.domain.Product.AssortmentListType.FOODS;
import static com.marksandspencer.dataextract.domain.Product.AssortmentListType.OUTLET;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.FAILED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;
import static io.restassured.RestAssured.when;
import static java.time.temporal.ChronoUnit.HOURS;
import static java.util.Arrays.asList;
import static java.util.Arrays.stream;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = {"security.basic.enabled = false"})
@ActiveProfiles("acceptancetest")
public class CandhExtractAcceptanceTest {

    public static final String USAGE_MESSAGE = "The current test is designed to be run against an empty collection. Use in memory mongo OR a dedicated db instance with empty collection OR refactor the test.";

    private static final String EXTRACT_NAME = CandhExtractConfig.EXTRACT_STATUS_RECORD_NAME;

    private static final int HTTP_CODE_OK = 200;

    private static final int HTTP_CODE_CREATED = 201;

    private static final int HTTP_CODE_ACCEPTED = 202;

    private static final String DATA_EXTRACT_PATH = "/api/products/v1/dataextract/candh";

    private static final String RESOURCE_URL_HEAD = "https://devdataextractblob.blob.core.windows.net";

    private static final String STATUS_FIELD = "status";

    private static final String RESOURCE_URL_FIELD = "resourceUrl";

    private static final String STARTED_TIME_FIELD = "started";

    private static final String EXPECTED_TIME_FIELD = "expected";

    private static final String CREATED_TIME_FIELD = "created";

    private static final String EXPIRY_TIME_FIELD = "expires";

    private static final String EXTRACT_CONTENT_SCHEMA_JSON = "contract/blob/products-extract.schema.json";

    private static final String IN_PROGRESS_RESPONSE_SCHEMA_JSON = "contract/raml/responses/get-dataextract-inprogress-response.schema.json";

    private static final String COMPLETED_RESPONSE_SCHEMA_JSON = "contract/raml/responses/get-dataextract-completed-response.schema.json";

    private static final int NUM_OF_FOOD_PRODUCTS = 3;

    private static final int NUM_OF_CANDH_PRODUCTS = 7;

    private static final int NUM_OF_OUTLET_PRODUCTS = 9;

    private static final String TEST_ID_BASE = "0000";

    private static final String FOOD_ID_BASE = TEST_ID_BASE + "1";

    private static final String CANDH_ID_BASE = TEST_ID_BASE + "2";

    private static final String OUTLET_ID_BASE = TEST_ID_BASE + "3";

    @LocalServerPort
    private int port;

    @Autowired
    private ProductConfig productConfig;

    @Autowired
    @Qualifier("candhExtractBlobContext")
    private DataExtractBlobContext blobContext;

    @Autowired
    private CandhExtractProcessingConfig processingConfig;

    @Autowired
    private DataExtractStatusRepository dataExtractStatusRepository;

    @Autowired
    private ProductRepository productRepository;

    private List<Product> foodProducts = new ArrayList<>(NUM_OF_FOOD_PRODUCTS);

    private List<Product> candhProducts = new ArrayList<>(NUM_OF_CANDH_PRODUCTS);

    private List<Product> outletProducts = new ArrayList<>(NUM_OF_OUTLET_PRODUCTS);

    @Before
    public void setup() {
        assertEmptyCollection();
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

        //Not to effect the subsequent tests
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
                        .body(STATUS_FIELD, is(STARTED.name()))
                        .body(RESOURCE_URL_FIELD, startsWith(getResourceUrlHead()));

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
                        .statusCode(HTTP_CODE_ACCEPTED)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(IN_PROGRESS_RESPONSE_SCHEMA_JSON))
                        .body(STATUS_FIELD, is(ExtractStatus.IN_PROGRESS.name()))
                        .body(RESOURCE_URL_FIELD, startsWith(getResourceUrlHead()));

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

        ValidatableResponse completedMessage = sendExtractRequestAndAssertCompletedResponse();

        String sasUri = getSasUri(completedMessage);

        ValidatableResponse blobContent =
                when()
                        .get(sasUri)
                        .then()
                        .statusCode(HTTP_CODE_OK)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(EXTRACT_CONTENT_SCHEMA_JSON));

        Product[] products =
                blobContent
                        .defaultParser(Parser.JSON) //need to specify the JSON parser explicitly because the response comes back as application/octet-stream
                        .extract().as(Product[].class);

        Collection<Product> expectedProducts = allElementsOf(candhProducts, outletProducts);

        assertThat(products.length, is(expectedProducts.size()));
        assertTrue(asList(products).containsAll(expectedProducts));
    }

    private ValidatableResponse sendExtractRequestAndAssertCompletedResponse() {
        ValidatableResponse completedMessage =
                when()
                        .get(getPath())
                        .then()
                        .statusCode(HTTP_CODE_CREATED)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(COMPLETED_RESPONSE_SCHEMA_JSON))
                        .body(STATUS_FIELD, is(COMPLETED.name()))
                        .body(RESOURCE_URL_FIELD, startsWith(getResourceUrlHead()));

        assertCreatedAndExpiryTime(completedMessage);

        return completedMessage;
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
        createTestProducts(FOODS, NUM_OF_FOOD_PRODUCTS, FOOD_ID_BASE, foodProducts);
        createTestProducts(C_AND_H, NUM_OF_CANDH_PRODUCTS, CANDH_ID_BASE, candhProducts);
        createTestProducts(OUTLET, NUM_OF_OUTLET_PRODUCTS, OUTLET_ID_BASE, outletProducts);
    }

    private void createTestProducts(Product.AssortmentListType type, int number, String idBase, Collection<Product> testProducts) {
        for (int index = 0; index < number; index++) {
            Product testProduct = createTestProduct(idBase + (index + 1), type);
            testProducts.add(testProduct);
        }
    }

    private Product createTestProduct(String id, Product.AssortmentListType type) {
        Product testProduct = ProductFactory.getDefaultProduct();
        testProduct.setProductId(id);
        testProduct.setAssortmentListType(type);
        productRepository.save(testProduct);
        return testProduct;
    }

    private void clearUpTestFixure() {
        deleteTestProducts();
        ensureStatusEmpty();
    }

    private void deleteTestProducts() {
        productRepository.delete(foodProducts);
        productRepository.delete(candhProducts);
        productRepository.delete(outletProducts);
    }

    private String getPath() {
        return productConfig.getEndpoint() + ":" + port + DATA_EXTRACT_PATH;
    }

    private String getSasUri(ValidatableResponse body) throws UnsupportedEncodingException {
        String sasUri = body.extract().path(RESOURCE_URL_FIELD);

        return URLDecoder.decode(sasUri, "UTF-8");
    }

    private void givenFirstExtract() {
        ensureStatusEmpty();
    }

    private void givenExtractExpired() {
        ensureStatusEmpty();

        DataExtractStatus dataExtractStatus  = new DataExtractStatus(EXTRACT_NAME, getTimeOutsideInterval(), COMPLETED);
        dataExtractStatusRepository.save(dataExtractStatus);
    }

    private void givenExtractStarted() {
        ensureStatusEmpty();

        DataExtractStatus dataExtractStatus  = new DataExtractStatus(EXTRACT_NAME, getCurrentTime(), STARTED);
        dataExtractStatusRepository.save(dataExtractStatus);
    }

    private void ensureStatusEmpty() {
        DataExtractStatus dataExtractStatus  = dataExtractStatusRepository.findByExtractName(EXTRACT_NAME);
        if (dataExtractStatus != null) {
            dataExtractStatusRepository.delete(dataExtractStatus.getId());
        }
    }

    private Instant getTimeOutsideInterval() {
        return Instant.now().minus(processingConfig.getExtractInterval() + 3, HOURS);
    }

    private Instant getCurrentTime() {
        return Instant.now();
    }

    private void startExtraction() {
        sendExtractRequestAndAssertStartedResponse();
    }

    private void waitForCompletion() {
        Instant start = getCurrentTime();
        int waitingTimeInsSec =  processingConfig.getEstimatedTimeToCreateInSec() * 3;
        Instant expired = start.plus(waitingTimeInsSec, ChronoUnit.SECONDS);

        while (expired.isAfter(getCurrentTime())) {
            try {
                Thread.sleep( 1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
                fail("Waiting for extraction completion has been interrupted unexpectedly.");
            }

            DataExtractStatus dataExtractStatus  = dataExtractStatusRepository.findByExtractName(EXTRACT_NAME);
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

        assertEquals(processingConfig.getEstimatedTimeToCreateInSec(), ChronoUnit.SECONDS.between(startedAt, expectedAt));
    }

    private void assertCreatedAndExpiryTime(ValidatableResponse body) {
        String created = body.extract().path(CREATED_TIME_FIELD);
        String expires = body.extract().path(EXPIRY_TIME_FIELD);

        Instant createdAt = Instant.parse(created);
        Instant expiresAt = Instant.parse(expires);

        assertEquals(processingConfig.getExtractInterval(), ChronoUnit.HOURS.between(createdAt, expiresAt));
    }

    private String getResourceUrlHead() {
        return RESOURCE_URL_HEAD + "/" + blobContext.getContainerName() + "/" + blobContext.getBlobName();
    }

    private <T> Collection<T> allElementsOf(Collection<T>... collections) {
        List<T> mergedCollection = new ArrayList<>();

        stream(collections).forEach(mergedCollection::addAll);

        return mergedCollection;
    }

}
