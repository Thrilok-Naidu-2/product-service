package com.marksandspencer.dataextract;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.dataextract.configuration.BlobAccountConfig;
import com.marksandspencer.dataextract.configuration.CommonProcessingConfig;
import com.marksandspencer.dataextract.configuration.ProductConfig;
import com.marksandspencer.dataextract.configuration.UserConfig;
import com.marksandspencer.dataextract.domain.Product;
import com.marksandspencer.dataextract.domain.ProductEnums;
import com.marksandspencer.dataextract.domain.Version;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.domain.status.ExtractStatus;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.ProductRepository;
import com.marksandspencer.dataextract.testutils.ProductFactory;
import com.marksandspencer.test.utils.raml.RamlValidator;
import io.restassured.RestAssured;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.parsing.Parser;
import io.restassured.response.Response;
import io.restassured.response.ValidatableResponse;
import org.json.JSONException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.springframework.beans.factory.annotation.Autowired;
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
import java.time.LocalDate;
import java.time.Month;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.SimpleTimeZone;
import java.util.TimeZone;
import java.util.zip.GZIPInputStream;

import static com.marksandspencer.dataextract.domain.ProductEnums.AssortmentListType.C_AND_H;
import static com.marksandspencer.dataextract.domain.ProductEnums.AssortmentListType.FOODS;
import static com.marksandspencer.dataextract.domain.ProductEnums.AssortmentListType.OUTLET;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.FAILED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;
import static com.marksandspencer.utils.json.util.JsonUtil.getJsonNodeFromString;
import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.when;
import static java.time.temporal.ChronoUnit.HOURS;
import static java.util.Arrays.asList;
import static java.util.Arrays.stream;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.springframework.test.util.AssertionErrors.assertTrue;
import static org.springframework.test.util.AssertionErrors.fail;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = {"security.basic.enabled = false"})
@ActiveProfiles("integrationtest")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class AbstractProductExtractIntegrationTest {

    public static final String USAGE_MESSAGE = "The current test is designed to be run against an empty collection. Use in memory mongo OR a dedicated db instance with empty collection OR refactor the test.";

    private static final int HTTP_CODE_OK = 200;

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

    protected static final String EXTRACT_CONTENT_SCHEMA_JSON = "contract/raml/responses/products-extract.schema.json";

    protected static final String IN_PROGRESS_RESPONSE_SCHEMA_JSON = "contract/raml/responses/get-dataextract-inprogress-response.schema.json";

    protected static final String COMPLETED_RESPONSE_SCHEMA_JSON = "contract/raml/responses/get-dataextract-completed-response.schema.json";

    protected static final int NUM_OF_FOOD_PRODUCTS = 3;

    protected static final int NUM_OF_CANDH_PRODUCTS = 7;

    protected static final int NUM_OF_OUTLET_PRODUCTS = 9;

    protected static final String TEST_ID_BASE = "0000";

    protected static final String FOOD_ID_BASE = TEST_ID_BASE + "1";

    protected static final String CANDH_ID_BASE = TEST_ID_BASE + "2";

    protected static final String OUTLET_ID_BASE = TEST_ID_BASE + "3";

    private static final String RAML_FOLDER_PATH = "contract/raml-deref/";

    private static final String[] SCHEMA_EXTENSIONS = {"schema.json"};

    private static final String blobName = "product.json";

    private static final String zippedBlobName = "product.json.gz";

    private static final LocalDate REPSTART_DATE = LocalDate.of(2014, Month.SEPTEMBER, 27);

    private static final LocalDate REPSTART_DATE1 = LocalDate.of(2013, Month.SEPTEMBER, 27);


    private static final LocalDate REPEND_DATE = LocalDate.of(9999, Month.DECEMBER, 31);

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
    private BlobAccountConfig blobAccountConfig;

    protected List<Product> foodProducts;

    protected List<Product> candhProducts;

    protected List<Product> outletProducts;

    protected abstract String getExtractName();

    protected abstract String getRequestPath();

    protected abstract JsonNode getExpectedExtractContent();

    @Autowired
    protected  CommonProcessingConfig processingConfig;

    protected abstract Collection<Product> getExpectedProducts();

    @BeforeAll
    public void testSetup() {
        TimeZone.setDefault(SimpleTimeZone.getTimeZone("UTC"));
    }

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
                given().urlEncodingEnabled(false).when()
                        .get(getPath())
                .then()
                        .statusCode(HTTP_CODE_ACCEPTED)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(IN_PROGRESS_RESPONSE_SCHEMA_JSON))
                        .body(STATUS_FIELD, is(STARTED.name()));


        assertStartAndExpectedTime(body);
    }

    @Test
    public void shouldNotifyAboutOngoingExtractionWhenExtractStarted() {
        givenExtractStarted();

        sendExtractRequestAndAssertInProgressResponse();
    }

    private void sendExtractRequestAndAssertInProgressResponse() {
        ValidatableResponse body =
                given().urlEncodingEnabled(false).when()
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

        startExtraction();

        waitForCompletion();

        sendExtractRequestAndAssertCompletedResponse();
    }

    //This test requires the system time to be in UTC timezone
    @Test
    public void shouldProvideValidBlobUrlInCompletedMessage() throws IOException, JSONException {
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

        Collection<Product> expectedProducts = getExpectedProducts();
        assertThat(products.length, is(expectedProducts.size()));
        assertTrue("Expected products missing from results", asList(products).containsAll(expectedProducts));

        assertResponseFileIsAsExpected((Response) blobContent.extract());
    }

    //This test requires the system time to be in UTC timezone
    @Test
    public void shouldProvideValidZippedBlobUrlInCompletedMessage() throws IOException, JSONException {
        givenFirstExtract();

        startExtraction();

        waitForCompletion();

        ValidatableResponse completedMessage = sendExtractRequestAndAssertCompletedResponse();

        String sasZippedUri = getSasZippedUri(completedMessage);

        Response response =
                when()
                        .get(sasZippedUri)
                        .then()
                        .statusCode(HTTP_CODE_OK)
                        .extract()
                        .response();

        String content = extractUnZipValidateAndReturnContent(response);

        ObjectMapper mapper = new ObjectMapper();

        Product[] products = mapper.readValue(content, Product[].class);

        Collection<Product> expectedProducts = getExpectedProducts();

        assertThat(products.length, is(expectedProducts.size()));
        assertTrue("Expected products missing from results", asList(products).containsAll(expectedProducts));
    }

    public String getBaseUrl() {
        return productConfig.getEndpoint() + ":" + port ;
    }

    private void assertResponseFileIsAsExpected(Response response) throws JSONException {
        final JsonNode json = getJsonNodeFromString(response.body().prettyPrint());
        final JsonNode expectedJson = getExpectedExtractContent();

        //  No extra attributes, and non-strict array ordering
        JSONAssert.assertEquals(expectedJson.toString(), json.toString(), JSONCompareMode.NON_EXTENSIBLE);
    }

    private String extractUnZipValidateAndReturnContent(Response response) throws IOException, JSONException {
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

        assertTrue("Expected schema to validate json", jsonSchemaValidator.matches(content));

        final JsonNode expectedJson = getExpectedExtractContent();

        JSONAssert.assertEquals(expectedJson.toString(), content, JSONCompareMode.NON_EXTENSIBLE);

        return content;
    }

    private ValidatableResponse sendExtractRequestAndAssertCompletedResponse() {
        ValidatableResponse completedMessage =
                given().urlEncodingEnabled(false).when()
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
        createTestProducts();
        ensureStatusEmpty();
    }

    private void createTestProducts() {
        foodProducts = new ArrayList<>(NUM_OF_FOOD_PRODUCTS);
        candhProducts = new ArrayList<>(NUM_OF_CANDH_PRODUCTS);
        outletProducts = new ArrayList<>(NUM_OF_OUTLET_PRODUCTS);

        createTestProducts(FOODS, NUM_OF_FOOD_PRODUCTS, FOOD_ID_BASE, foodProducts);
        createTestProducts(C_AND_H, NUM_OF_CANDH_PRODUCTS, CANDH_ID_BASE, candhProducts);
        createTestProducts(OUTLET, NUM_OF_OUTLET_PRODUCTS, OUTLET_ID_BASE, outletProducts);

        setConsumerInformationNumberOfServing(foodProducts.get(0));
        setConsumerInformationNumberOfServing(candhProducts.get(0));
        setConsumerInformationNumberOfServing(outletProducts.get(0));
        setVersion(foodProducts.get(0));
    }

    private void createTestProducts(ProductEnums.AssortmentListType type, int number, String idBase, Collection<Product> testProducts) {
        for (int index = 0; index < number; index++) {
            Product testProduct = createTestProduct(idBase + (index + 1), type);
            testProducts.add(testProduct);
        }
    }

    private Product createTestProduct(String id, ProductEnums.AssortmentListType type) {
        Product testProduct = ProductFactory.getDefaultProduct();
        testProduct.setProductId(id);
        testProduct.setAssortmentListType(type);
        testProduct.setLastUpdated(Instant.now());
        productRepository.save(testProduct);
        return testProduct;
    }

    private void clearUpTestFixure() {
        deleteTestProducts();
        ensureStatusEmpty();
    }

    private void setConsumerInformationNumberOfServing(Product testProduct) {
        if ( testProduct.getConsumerInformation() != null ) {
            testProduct.getConsumerInformation().setNumberOfServings(0.25);
            productRepository.save(testProduct);
        }
    }

    private void setVersion(Product testProduct) {
        if ( testProduct.getVersion() != null ) {

            List<Version> versions = new ArrayList<>();

            Version version1 = new Version();
            version1.setVersion(0);
            version1.setDepth("Depth");
            version1.setHeight("Height");
            version1.setUnitsOfDimension("cm");
            version1.setVolume("Volume");
            version1.setUnitsOfVolume("ml");
            version1.setGrossWeight("GrossWeight");
            version1.setWidth("125.000");
            version1.setUnitsOfWeight("GRM");
            Version.ComparativePricing comparativePricing1 = new Version.ComparativePricing();
            comparativePricing1.setUnitsOfComparison("MMQ");
            comparativePricing1.setValue(Double.valueOf(33));
            version1.setComparativePricing(comparativePricing1);

            List<String> shortCodes1 = asList("12345", "67890");
            List<String> ean81 = asList("12345678");
            List<String> ean131 = asList("0123456701234");
            List<String> upc1 = asList("01234567");
            List<String> upcA1 = asList("182289010021");


            Version.Barcodes barcode1 = new Version.Barcodes();
            barcode1.setEan8(ean81);
            barcode1.setUpc(upc1);
            barcode1.setEan13(ean131);
            barcode1.setShortCode(shortCodes1);
            barcode1.setUpcA(upcA1);

            version1.setBarcodes(barcode1);
            version1.setDrainedWeight(33);
            version1.setUnitNetWeight(55);

            Version version2 = new Version();
            version2.setVersion(0);
            version2.setDepth("Depth");
            version2.setHeight("Height");
            version2.setUnitsOfDimension("cm");
            version2.setVolume("Volume");
            version2.setUnitsOfVolume("ml");
            version2.setGrossWeight("GrossWeight");
            version2.setWidth("125.000");
            version2.setUnitsOfWeight("GRM");
            Version.ComparativePricing comparativePricing2 = new Version.ComparativePricing();
            comparativePricing2.setUnitsOfComparison("MMQ");
            comparativePricing2.setValue(Double.valueOf(33));
            version2.setComparativePricing(comparativePricing2);

            List<String> shortCodes2 = asList("12345", "67890");
            List<String> ean82 = asList("12345678");
            List<String> ean132 = asList("0123456701234");
            List<String> upc2 = asList("01234567");
            List<String> upcA2 = asList("182289010021");


            Version.Barcodes barcode2 = new Version.Barcodes();
            barcode2.setEan8(ean82);
            barcode2.setUpc(upc2);
            barcode2.setEan13(ean132);
            barcode2.setShortCode(shortCodes2);
            barcode2.setUpcA(upcA2);

            version2.setBarcodes(barcode2);
            version2.setDrainedWeight(33);
            version2.setUnitNetWeight(55);

            Version version3 = new Version();
            version3.setVersion(0);
            version3.setDepth("Depth");
            version3.setHeight("Height");
            version3.setUnitsOfDimension("cm");
            version3.setVolume("Volume");
            version3.setUnitsOfVolume("ml");
            version3.setGrossWeight("GrossWeight");
            version3.setWidth("125.000");
            version3.setUnitsOfWeight("GRM");
            Version.ComparativePricing comparativePricing3 = new Version.ComparativePricing();
            comparativePricing3.setUnitsOfComparison("MMQ");
            comparativePricing3.setValue(Double.valueOf(33));
            version3.setComparativePricing(comparativePricing2);

            List<String> shortCodes3 = asList("12345", "67890");
            List<String> ean823 = asList("12345678");
            List<String> ean133 = asList("0123456701234");
            List<String> upc3 = asList("01234567");
            List<String> upcA3 = asList("182289010021");


            Version.Barcodes barcode3 = new Version.Barcodes();
            barcode3.setEan8(ean823);
            barcode3.setUpc(upc3);
            barcode3.setEan13(ean133);
            barcode3.setShortCode(shortCodes3);
            barcode3.setUpcA(upcA3);

            version3.setBarcodes(barcode3);
            version3.setDrainedWeight(33);
            version3.setUnitNetWeight(55);

            versions.add(version1);
            versions.add(version2);
            versions.add(version3);
            testProduct.setVersion(versions);
            testProduct.getVersion().get(0).setVersion(0);
            testProduct.getVersion().get(0).setRepEndDate(REPEND_DATE);
            testProduct.getVersion().get(0).setRepStartDate(REPSTART_DATE);
            testProduct.getVersion().get(1).setVersion(20140927);
            testProduct.getVersion().get(1).setRepEndDate(REPEND_DATE);
            testProduct.getVersion().get(1).setRepStartDate(REPSTART_DATE);
            testProduct.getVersion().get(2).setVersion(20130927);
            testProduct.getVersion().get(2).setRepEndDate(REPEND_DATE);
            testProduct.getVersion().get(2).setRepStartDate(REPSTART_DATE1);

            productRepository.save(testProduct);
        }
    }


    private void deleteTestProducts() {
        productRepository.deleteAll(foodProducts);
        productRepository.deleteAll(candhProducts);
        productRepository.deleteAll(outletProducts);
    }

    private String getPath() {
        return getBaseUrl() + getRequestPath();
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

        DataExtractStatus dataExtractStatus  = new DataExtractStatus(getExtractName(), getTimeOutsideInterval(), COMPLETED, getRequestPath(), null, null);
        dataExtractStatusRepository.save(dataExtractStatus);
    }

    private void givenExtractStarted() {
        ensureStatusEmpty();

        DataExtractStatus dataExtractStatus  = new DataExtractStatus(getExtractName(), getCurrentTime(), STARTED, getRequestPath(), null, null);
        dataExtractStatus.setBlobName(blobName);
        dataExtractStatus.setZippedBlobName(zippedBlobName);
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

    private void startExtraction() {
        sendExtractRequestAndAssertStartedResponse();
    }

    private void waitForCompletion() {
        Instant start = getCurrentTime();
        int waitingTimeInsSec =  Integer.parseInt(processingConfig.getEstimatedTimeToCreateInSec(getExtractName())) * 1;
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

        assertEquals(Long.parseLong(processingConfig.getEstimatedTimeToCreateInSec(getExtractName())), ChronoUnit.SECONDS.between(startedAt, expectedAt));
    }

    private void assertCreatedAndExpiryTime(ValidatableResponse body) {
        String created = body.extract().path(CREATED_TIME_FIELD);
        String expires = body.extract().path(EXPIRY_TIME_FIELD);

        Instant createdAt = Instant.parse(created);
        Instant expiresAt = Instant.parse(expires);

        assertEquals(blobAccountConfig.getBlobAccountConfigMap().get(getExtractName()).getExtractInterval(), ChronoUnit.HOURS.between(createdAt, expiresAt));
    }


    protected <T> Collection<T> allElementsOf(Collection<T>... collections) {
        List<T> mergedCollection = new ArrayList<>();

        stream(collections).forEach(mergedCollection::addAll);

        return mergedCollection;
    }

    @Test
    public void shouldValidateRamlForApiConsole() {
        final List<String> validationResults = RamlValidator.validateRamlForApiConsole(RAML_FOLDER_PATH, "api.raml", SCHEMA_EXTENSIONS);
        Assertions.assertTrue(validationResults.isEmpty());
    }

}
