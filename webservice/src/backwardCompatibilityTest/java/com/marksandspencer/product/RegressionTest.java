package com.marksandspencer.product;

import com.marksandspencer.product.configuration.ProductConfig;
import com.marksandspencer.product.configuration.UserConfig;
import com.marksandspencer.test.utils.backwardcompatibility.model.ResponseBodyDifference;
import com.marksandspencer.test.utils.backwardcompatibility.model.ResponseDifference;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.io.IOException;

import static com.marksandspencer.test.utils.backwardcompatibility.compare.ResponseDiffUtil.compareResponses;
import static com.marksandspencer.utils.string.StringUtil.isNullOrEmpty;
import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.springframework.util.CollectionUtils.isEmpty;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("backwardcompatibility")
@TestPropertySource(properties = "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration")
public class RegressionTest {

    private static final String GET_ALL_PRODUCTS_OPERATION="/api/products/v1/listing";

    private static final String GET_PRODUCT_BY_PRODUCTID_OPERATION="/api/products/v1/id/000000022126874029";

    private static final String GET_BILLOFMATERIAL_BY_PRODUCTID_OPERATION="/api/products/v1/bom/id/000000022126874029";

    private static final String GET_PRODUCTS_BY_BOMID_OPERATION="/api/products/v1/details/bom/000000000020001220";

    private static final String GET_PRODUCTS_BY_SEARCH_PRODUCTS_OPERATION="/api/products/v1/search";

    private static final String POST_GROUPING_BY_HIERARCHY_OPERATION="/api/products/v1/grouping/items?grouping=colourCode";

    private static final String BODY_POST_HIERARCHYLEVEL8VALUE_JSON="{\"hierarchyLevel8\": [\"G8-T3312B\"]},\"searchAttribute\": \"\",\"searchValues\": [\"\"]}";

    private static final String POST_LISTING_BY_HIERARCHY_OPERATION="/api/products/v1/listing/items";

    private static final String BODY_POST_STROKENUMBER_JSON="{\"strokeNumber\": [\"7369Y\"]}";

    private static final String POST_GROUPING_OPERATION="/api/products/v1/grouping/strokes?grouping=strokeNumber";

    private static final String POST_LISTING_BY_STROKE_NUMBER_OPERATION="/api/products/v1/listing/strokes";

    private static final String GET_PRODUCT_BY_BARCODE_AND_STATUS_OPERATION="/api/products/v1/details?barcode=01129229";

    private static final String BODY_POST_PRODUCTID_JSON="{\"productId\": [\"000000022126874029\"],\"searchAttribute\":\"\",\"searchValues\": [\"\"]}";

    private static final String POST_BY_PRODUCT_IDS_OPERATION="/api/products/v1/ids";

    private static final String POST_PRODUCT_BY_HIERARCHYLEVEL_OPERATION="/api/products/v1/details/hierarchyLevel8Values";

    private static final String BODY_POST_BARCODE_JSON="{\"barcodes\": [\"01129229\"],\"searchAttribute\": \"string\",\"searchValues\": [\"string\"]}";

    private static final String POST_PRODUCTS_BY_BARCODE_OPERATION="/api/products/v1/details/barcodes";

    private static final String GET_PRODUCT_BY_PRODUCTID_SUPPLYCHAIN_OPERATION="/api/products/v1/context/supplychain/id/000000000060165244";

    private static final String BODY_POST_SUPPLYCHAIN_PRODUCTID_JSON="{\"productId\": [\"000000000060165244\"],\"searchAttribute\": \"string\",\"searchValues\": [\"string\"]}";

    private static final String POST_PRODUCT_BY_PRODUCTID_SUPPLYCHAIN_OPERATION="/api/products/v1/context/supplychain/ids";

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    @Autowired
    private ProductConfig productConfig;

    @Autowired
    private UserConfig userConfig;

    @Value("${primary.endpoint}")
    private String primaryHost;

    @LocalServerPort
    private int port;

    private String path;

    @BeforeEach
    public void doFirst() {
        final UserConfig.User user = userConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());
        path = productConfig.getEndpoint() + ":" + port;
    }
    @Test
    void shouldGetAllProductsBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).get(path + GET_ALL_PRODUCTS_OPERATION);
        Response primaryResponse = given().config(relaxedValidationConfig).get(primaryHost + GET_ALL_PRODUCTS_OPERATION);

        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }
    @Test
    void shouldGetProductByProductIdBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).get(path + GET_PRODUCT_BY_PRODUCTID_OPERATION);
        Response primaryResponse = given().config(relaxedValidationConfig).get(primaryHost + GET_PRODUCT_BY_PRODUCTID_OPERATION);

        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }
    @Test
    void shouldGetBillOfMaterialByProductIdBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).get(path + GET_BILLOFMATERIAL_BY_PRODUCTID_OPERATION);
        Response primaryResponse = given().config(relaxedValidationConfig).get(primaryHost + GET_BILLOFMATERIAL_BY_PRODUCTID_OPERATION);

        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }
    @Test
    void shouldGetProductsByBomIdBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).get(path + GET_PRODUCTS_BY_BOMID_OPERATION);
        Response primaryResponse = given().config(relaxedValidationConfig).get(primaryHost + GET_PRODUCTS_BY_BOMID_OPERATION);

        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }
    @Test
    void shouldGetProductsBySearchProductsBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).get(path + GET_PRODUCTS_BY_SEARCH_PRODUCTS_OPERATION);
        Response primaryResponse = given().config(relaxedValidationConfig).get(primaryHost + GET_PRODUCTS_BY_SEARCH_PRODUCTS_OPERATION);

        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }
    @Test
    void shouldPostGroupingByHierarchyBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(BODY_POST_HIERARCHYLEVEL8VALUE_JSON).post(path + POST_GROUPING_BY_HIERARCHY_OPERATION);
        Response primaryResponse = given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(BODY_POST_HIERARCHYLEVEL8VALUE_JSON).post(primaryHost + POST_GROUPING_BY_HIERARCHY_OPERATION);

        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }
    @Test
    void shouldPostListingByHierarchyBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(BODY_POST_HIERARCHYLEVEL8VALUE_JSON).post(path + POST_LISTING_BY_HIERARCHY_OPERATION);
        Response primaryResponse = given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(BODY_POST_HIERARCHYLEVEL8VALUE_JSON).post(primaryHost + POST_LISTING_BY_HIERARCHY_OPERATION);



        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }
    @Test
    void shouldPostGroupingBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(BODY_POST_STROKENUMBER_JSON).post(path + POST_GROUPING_OPERATION);
        Response primaryResponse = given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(BODY_POST_STROKENUMBER_JSON).post(primaryHost + POST_GROUPING_OPERATION);

        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }
    @Test
    void shouldPostListingByStrokeNumberBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(BODY_POST_STROKENUMBER_JSON).post(path + POST_LISTING_BY_STROKE_NUMBER_OPERATION);
        Response primaryResponse = given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(BODY_POST_STROKENUMBER_JSON).post(primaryHost + POST_LISTING_BY_STROKE_NUMBER_OPERATION);

        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }
    @Test
    void shouldGetProductByBarcodeAndStatusBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).get(path + GET_PRODUCT_BY_BARCODE_AND_STATUS_OPERATION);
        Response primaryResponse = given().config(relaxedValidationConfig).get(primaryHost + GET_PRODUCT_BY_BARCODE_AND_STATUS_OPERATION);

        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }
    @Test
    void shouldPostByProductIdsBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(BODY_POST_PRODUCTID_JSON).post(path + POST_BY_PRODUCT_IDS_OPERATION);
        Response primaryResponse = given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(BODY_POST_PRODUCTID_JSON).post(primaryHost + POST_BY_PRODUCT_IDS_OPERATION);

        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }
    @Test
    void shouldPostProductByHierarchyLevelBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(BODY_POST_HIERARCHYLEVEL8VALUE_JSON).post(path + POST_PRODUCT_BY_HIERARCHYLEVEL_OPERATION);
        Response primaryResponse = given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(BODY_POST_HIERARCHYLEVEL8VALUE_JSON).post(primaryHost + POST_PRODUCT_BY_HIERARCHYLEVEL_OPERATION);
        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }
    @Test
    void shouldPostProductsByBarcodeBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(BODY_POST_BARCODE_JSON).post(path + POST_PRODUCTS_BY_BARCODE_OPERATION);
        Response primaryResponse = given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(BODY_POST_BARCODE_JSON).post(primaryHost + POST_PRODUCTS_BY_BARCODE_OPERATION);

        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }
    @Test
    void shouldGetProductByProductIdSupplychainBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).get(path + GET_PRODUCT_BY_PRODUCTID_SUPPLYCHAIN_OPERATION);
        Response primaryResponse = given().config(relaxedValidationConfig).get(primaryHost + GET_PRODUCT_BY_PRODUCTID_SUPPLYCHAIN_OPERATION);

        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }
    @Test
    void shouldPostProductByProductIdSupplyChainBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(BODY_POST_SUPPLYCHAIN_PRODUCTID_JSON).post(path + POST_PRODUCT_BY_PRODUCTID_SUPPLYCHAIN_OPERATION);
        Response primaryResponse = given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(BODY_POST_SUPPLYCHAIN_PRODUCTID_JSON).post(primaryHost + POST_PRODUCT_BY_PRODUCTID_SUPPLYCHAIN_OPERATION);

        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }
    private void assertBackwardsCompatibility(final ResponseDifference responseDifference) {
        ResponseBodyDifference responseBodyDifference = responseDifference.getResponseBodyDiff();
        if (!isEmpty(responseBodyDifference.getEntriesOnlyOnCandidate())) {
            System.out.println("Warning, Entries Only On Candidate: " + responseBodyDifference.getEntriesOnlyOnCandidate());
        }
        assertAll(
                () -> assertThat("HTTP status:" + responseDifference.getStatusDiff(), isNullOrEmpty(responseDifference.getStatusDiff())),
                () -> assertThat("Entries only on primary:" + responseBodyDifference.getEntriesOnlyOnPrimary(), isEmpty(responseBodyDifference.getEntriesOnlyOnPrimary())),
                () -> assertThat("Entries differing:" + responseBodyDifference.getEntriesDiffering(), isEmpty(responseBodyDifference.getEntriesDiffering()))
        );
    }
}


