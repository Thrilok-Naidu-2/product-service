package com.marksandspencer.product;

import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.repository.ProductRepository;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.apache.http.HttpStatus.SC_OK;
import static org.apache.http.HttpStatus.SC_UNSUPPORTED_MEDIA_TYPE;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;
import static org.springframework.data.mongodb.core.query.Update.update;

/**
 * These tests are to check the whole pipeline, from populating the database to what the API returns.
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = {"security.basic.enabled = false"})
@ActiveProfiles("integrationtest")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class DownstreamIntegrationTest {

    private static final String V1 = "v1/";

    private static final String PRODUCT_PATH = "id/";

    private static final String DETAILS_PATH = "details/";

    private static final String IDS_PATH = "ids/";

    private static final String  HIERARCHY_LEVEL8_VALUES_PATH = DETAILS_PATH + "hierarchyLevel8Values/";

    private static final String BARCODES_PATH = DETAILS_PATH + "barcodes/";

    private static final String LISTING_PATH = "listing/";

    private static final String GROUPING_PATH = "grouping/";

    private static final String GROUPING_HIERARCHY_LEVEL_8_PATH = GROUPING_PATH + "items/";

    private static final String LISTING_HIERARCHY_LEVEL_8_PATH = LISTING_PATH + "items/";

    private static final String LISTING_STROKE_NUMBER_PATH = LISTING_PATH + "strokes/";

    private static final String BOM_ID = "000000000020001245";

    private static final String PRODUCT_ID = "1234";

    private static final String PRODUCT_ID_REGEX = "^1234$";

    private static final String PARAMETER_PAGE_NO = "page";

    private static final String PARAMETER_PAGE_SIZE = "size";

    private static final String PARAMETER_ID = "productId";

    private static final String PARAMETER_STROKE = "stroke";

    private static final String PARAMETER_REPLENISHMENT_METHOD = "replenishmentMethod";

    private static final String REPLENISHMENT_METHOD = "mainchain";

    private static final String PARAMETER_COLOUR_CODE = "colourCode";

    private static final String PARAMETER_GROUPING = "grouping";

    private static final String ATTRIBUTE_PARENT_PRODUCT_ID = "parentProductId";

    private static final String ATTRIBUTE_COLOUR_CODE = "colourCode";

    private static final String CONTRACT_RAML_RESPONSES_PATH = "contract/raml/responses/";

    private static final String CONTRACT_RAML_RESPONSES_GET_PRODUCTS_LISTINGS_PAGED_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "get-products-listings-paging-200.schema.json";

    private static final String CONTRACT_RAML_RESPONSES_GET_PRODUCTS_LISTINGS_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "get-products-listings-200.schema.json";

    private static final String CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "get-products-200.schema.json";

    private static final String CONTRACT_RAML_RESPONSES_POST_ITEM_IDS_GROUPED_PRODUCTS_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "group-200.schema.json";

    private static final String STROKE = "100";

    private static final String MATCHER_COUNT_PRODUCTS_FROM_LIST_JSON = "products.size()";

    private static final String MATCHER_COUNT_PRODUCT_LISTINGS_FROM_PAGED_LIST_JSON = "products.listing.content.size()";

    private static final String MATCHER_COUNT_GROUPS_JSON = ".size()";

    private static final String XML_HEADER = "<?xml version=\"1.0\" encoding=\"UTF-8\" ?>\n";

    private static final String POST_HIERARCHY_LEVEL_8_VALUES_JSON = "{\"hierarchyLevel8\": [\"G10-1000T\", \"G8-T1606\", \"G8-T0762\"]}";

    private static final String POST_HIERARCHY_LEVEL_8_VALUES_XML = XML_HEADER
            + "<products>"
            + "<hierarchyLevel8>G10-1000T</hierarchyLevel8>"
            + "<hierarchyLevel8>G8-T1606</hierarchyLevel8>"
            + "<hierarchyLevel8>G8-T0762</hierarchyLevel8>"
            + "</products>";

    private static final String POST_STROKE_NUMBERS_JSON = "{\"strokeNumber\": [\"" + STROKE + "\"]}";

    private static final String POST_STROKE_NUMBERS_XML = XML_HEADER
            + "<products>"
            + "<strokeNumber>" + STROKE + "</strokeNumber>"
            + "</products>";

    private static final String COLOUR_CODE = "Y0";

    private static final String PRODUCT_ID_PATH = "products[0].productId";

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @LocalServerPort
    private int port;

    private String path;

    private int initialData;

    private List<Product> newlyCreatedProducts;

    private final Product testData = buildTestService();

    private Product buildTestService() {
        return ProductFactory.getProduct();
    }

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    /**
     * Pre-test method to prepare the database for the tests.
     */
    @BeforeEach
    public void setup() {
        path = "http://localhost:" + port + "/api/products/";
        newlyCreatedProducts = new ArrayList<>();

        initialData = (int) productRepository.count();
        productRepository.save(testData);
        newlyCreatedProducts.add(testData);
        mongoTemplate.updateMulti(query(where("_id").is("1234")), update("outletProduct", "N"), Product.class);
    }

    @AfterEach
    public void tearDown() {
        if (newlyCreatedProducts != null && newlyCreatedProducts.size() > 0) {
            productRepository.deleteAll(newlyCreatedProducts);
        }
    }


    @Test
    public void getsProducts() {
        given()
                .config(relaxedValidationConfig)
        .when()
                .get(path + V1 + "listing")
        .then()
                .statusCode(200)
                .body("products.listing.totalElements", equalTo(initialData + newlyCreatedProducts.size()));
    }

    @Test
    public void getsProductByName() {
        given()
                .config(relaxedValidationConfig)
        .when()
                .get(path + V1 + PRODUCT_PATH + testData.getProductId())
        .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("contract/raml/responses/get-product-200.schema.json"));
    }

    @Test
    public void getsProductsByProductIds() {
        given()
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .body(getInputAsProductId())
        .when()
                .post(path + V1 + IDS_PATH)
        .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON))
                .body(MATCHER_COUNT_PRODUCTS_FROM_LIST_JSON, equalTo(1))
                .body(PRODUCT_ID_PATH, equalTo(PRODUCT_ID));
    }

    @Test
    public void getsProductsByBomId() {
        given()
                .config(relaxedValidationConfig)
                .when()
                .get(path + V1 + DETAILS_PATH + "bom/" + BOM_ID)
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_LISTINGS_PAGED_200_SCHEMA_JSON))
                .body(MATCHER_COUNT_PRODUCTS_FROM_LIST_JSON, greaterThan(0));
    }

    @Test
    public void shouldGetProductsByPostHierarchyLevel8ValuesForJson() {
        given()
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .body(POST_HIERARCHY_LEVEL_8_VALUES_JSON)
        .when()
                .post(path + V1 + LISTING_HIERARCHY_LEVEL_8_PATH)
        .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_LISTINGS_PAGED_200_SCHEMA_JSON))
                .body(MATCHER_COUNT_PRODUCT_LISTINGS_FROM_PAGED_LIST_JSON, equalTo(1));
    }

    @Test
    public void shouldGetUnsupportedMediaTypeByPostHierarchyLevel8ValuesForXml() {
        given()
                .config(relaxedValidationConfig)
                .contentType(ContentType.XML)
                .body(POST_HIERARCHY_LEVEL_8_VALUES_XML)
        .when()
                .post(path + V1 + LISTING_HIERARCHY_LEVEL_8_PATH)
        .then()
                .statusCode(SC_UNSUPPORTED_MEDIA_TYPE);

    }

    @Test
    public void shouldGetProductsByPostHierarchyLevel8ValuesWithStrokeForJson() {
        given()
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .queryParam(PARAMETER_STROKE, STROKE)
                .body(POST_HIERARCHY_LEVEL_8_VALUES_JSON)
        .when()
                .post(path + V1 + LISTING_HIERARCHY_LEVEL_8_PATH)
        .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_LISTINGS_PAGED_200_SCHEMA_JSON))
                .body(MATCHER_COUNT_PRODUCT_LISTINGS_FROM_PAGED_LIST_JSON, equalTo(1));
    }

    @Test
    public void shouldGetProductsByPostHierarchyLevel8ValuesWithStrokeAndReplenishmentMethodForJson() {
        given()
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .queryParam(PARAMETER_STROKE, STROKE)
                .queryParam(PARAMETER_REPLENISHMENT_METHOD, REPLENISHMENT_METHOD)
                .body(POST_HIERARCHY_LEVEL_8_VALUES_JSON)
        .when()
                .post(path + V1 + LISTING_HIERARCHY_LEVEL_8_PATH)
        .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_LISTINGS_PAGED_200_SCHEMA_JSON))
                .body(MATCHER_COUNT_PRODUCT_LISTINGS_FROM_PAGED_LIST_JSON, equalTo(1));
    }

    @Test
    public void shouldGetUnsupportedMediaTypeByPostHierarchyLevel8ValuesWithStrokeForXml() {
        given()
                .config(relaxedValidationConfig)
                .contentType(ContentType.XML)
                .queryParam(PARAMETER_STROKE, STROKE)
                .body(POST_HIERARCHY_LEVEL_8_VALUES_XML)
        .when()
                .post(path + V1 + LISTING_HIERARCHY_LEVEL_8_PATH)
        .then()
                .statusCode(SC_UNSUPPORTED_MEDIA_TYPE);
    }

    @Test
    public void shouldGetUnsupportedMediaTypeByPostHierarchyLevel8ValuesWithStrokeAndReplenishmentMethodForXml() {
        given()
                .config(relaxedValidationConfig)
                .contentType(ContentType.XML)
                .queryParam(PARAMETER_STROKE, STROKE)
                .queryParam(PARAMETER_REPLENISHMENT_METHOD, REPLENISHMENT_METHOD)
                .body(POST_HIERARCHY_LEVEL_8_VALUES_XML)
        .when()
                .post(path + V1 + LISTING_HIERARCHY_LEVEL_8_PATH)
        .then()
                .statusCode(SC_UNSUPPORTED_MEDIA_TYPE);
    }

    @Test
    public void shouldGetProductsByPostStrokeNumberForJson() {
        given()
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .body(POST_STROKE_NUMBERS_JSON)
        .when()
                .post(path + V1 + LISTING_STROKE_NUMBER_PATH)
        .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_LISTINGS_PAGED_200_SCHEMA_JSON))
                .body(MATCHER_COUNT_PRODUCT_LISTINGS_FROM_PAGED_LIST_JSON, equalTo(1));
    }

    @Test
    public void shouldGetUnsupportedMediaTypeByPostStrokeNumberWithColourCodeForXml() {
        given()
                .config(relaxedValidationConfig)
                .contentType(ContentType.XML)
                .queryParam(PARAMETER_COLOUR_CODE, COLOUR_CODE)
                .body(POST_STROKE_NUMBERS_XML)
        .when()
                .post(path + V1 + LISTING_STROKE_NUMBER_PATH)
        .then()
                .statusCode(SC_UNSUPPORTED_MEDIA_TYPE);
    }

    @Test
    public void shouldGetProductsByPostStrokeNumberWithColourCodeAndReplenishmentMethodForXml() {
        given()
                .config(relaxedValidationConfig)
                .contentType(ContentType.XML)
                .queryParam(PARAMETER_COLOUR_CODE, COLOUR_CODE)
                .queryParam(PARAMETER_REPLENISHMENT_METHOD, REPLENISHMENT_METHOD)
                .body(POST_STROKE_NUMBERS_XML)
        .when()
                .post(path + V1 + LISTING_STROKE_NUMBER_PATH)
        .then()
                .statusCode(SC_UNSUPPORTED_MEDIA_TYPE);
    }

    @Test
    public void shouldGetProductsByPostBarcodesForJson() {
        given()
                .config(relaxedValidationConfig).contentType(ContentType.JSON)
                .body(getInputAsBarcode())
                .queryParam(PARAMETER_STROKE, STROKE)
        .when()
                .post(path + V1 + BARCODES_PATH)
        .then()
                .statusCode(SC_OK)//.extract().response().prettyPeek();
                .assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON))
                .body(MATCHER_COUNT_PRODUCTS_FROM_LIST_JSON, equalTo(1));
    }

    @Test
    public void shouldGetUnsupportedMediaTypeProductsByPostBarcodesForXml() {
        given()
                .config(relaxedValidationConfig).accept(MediaType.APPLICATION_XML_VALUE).contentType(ContentType.XML)
                .body(XML_HEADER
                        + getInputAsXmlBarcode())
        .when()
                .post(path + V1 + BARCODES_PATH)
        .then()
                .statusCode(SC_UNSUPPORTED_MEDIA_TYPE);
    }

    @Test
    public void shouldGetProductsByPostBarcodesAndStrokeForJson() {
        given()
                .config(relaxedValidationConfig).contentType(ContentType.JSON)
                .body(getInputAsBarcode())
                .queryParam(PARAMETER_STROKE, STROKE)
        .when()
                .post(path + V1 + BARCODES_PATH)
        .then()
                .statusCode(SC_OK);
    }

    @Test
    public void shouldGetUnsupportedMediaTypeByPostBarcodesAndStrokeForXml() {
        given()
                .config(relaxedValidationConfig).accept(MediaType.APPLICATION_XML_VALUE).contentType(ContentType.XML)
                .body(XML_HEADER
                        + getInputAsXmlBarcode())
                .queryParam(PARAMETER_STROKE, STROKE)
        .when()
                .post(path + V1 + BARCODES_PATH)
        .then()
                .statusCode(SC_UNSUPPORTED_MEDIA_TYPE);
    }

    @Test
    public void shouldGetProductsByPostBarcodesAndStrokeAndReplenishmentMethodForJson() {
        given()
                .config(relaxedValidationConfig).contentType(ContentType.JSON)
                .body(getInputAsBarcode())
                .queryParam(PARAMETER_STROKE, STROKE)
                .queryParam(PARAMETER_REPLENISHMENT_METHOD, REPLENISHMENT_METHOD)
        .when()
                .post(path + V1 + BARCODES_PATH)
        .then()
                .statusCode(SC_OK)//.extract().response().prettyPeek();
                .assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON))
                .body(MATCHER_COUNT_PRODUCTS_FROM_LIST_JSON, equalTo(1));
    }

    @Test
    public void shouldGetUnsupportedMediaTypeByPostBarcodesAndStrokeAndReplenishmentMethodForXml() {
        given()
                .config(relaxedValidationConfig).accept(MediaType.APPLICATION_XML_VALUE).contentType(ContentType.XML)
                .body(XML_HEADER
                        + getInputAsXmlBarcode())
                .queryParam(PARAMETER_STROKE, STROKE)
                .queryParam(PARAMETER_REPLENISHMENT_METHOD, REPLENISHMENT_METHOD)
        .when()
                .post(path + V1 + BARCODES_PATH)
        .then()
                .statusCode(SC_UNSUPPORTED_MEDIA_TYPE);
    }

    @Test
    public void shouldGetProductsByPostBarcodesAndColourCodeForJson() {
        given()
                .config(relaxedValidationConfig).contentType(ContentType.JSON)
                .body(getInputAsBarcode())
                .queryParam(PARAMETER_COLOUR_CODE, COLOUR_CODE)
        .when()
                .post(path + V1 + BARCODES_PATH)
        .then()
                .statusCode(SC_OK)//.extract().response().prettyPeek();
                .assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON))
                .body(MATCHER_COUNT_PRODUCTS_FROM_LIST_JSON, equalTo(1));
    }

    @Test
    public void shouldGetUnsupportedMediaTypeByPostBarcodesAndColourCodeForXml() {
        given()
                .config(relaxedValidationConfig).accept(MediaType.APPLICATION_XML_VALUE).contentType(ContentType.XML)
                .body(XML_HEADER
                        + getInputAsXmlBarcode())
                .queryParam(PARAMETER_COLOUR_CODE, COLOUR_CODE)
        .when()
                .post(path + V1 + BARCODES_PATH)
        .then()
                .statusCode(SC_UNSUPPORTED_MEDIA_TYPE);
    }

    @Test
    public void shouldGetProductsByPostBarcodesAndStrokeAndColourCodeForJson() {
        given()
                .config(relaxedValidationConfig).contentType(ContentType.JSON)
                .body(getInputAsBarcode())
                .queryParam(PARAMETER_STROKE, STROKE)
                .queryParam(PARAMETER_COLOUR_CODE, COLOUR_CODE)
        .when()
                .post(path + V1 + BARCODES_PATH)
        .then()
                .statusCode(SC_OK)//.extract().response().prettyPeek();
                .assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON))
                .body(MATCHER_COUNT_PRODUCTS_FROM_LIST_JSON, equalTo(1));
    }

    @Test
    public void shouldGetUnsupportedMediaTypeByPostBarcodesAndStrokeAndColourCodeForXml() {
        given()
                .config(relaxedValidationConfig).accept(MediaType.APPLICATION_XML_VALUE).contentType(ContentType.XML)
                .body(XML_HEADER
                        + getInputAsXmlBarcode())
                .queryParam(PARAMETER_STROKE, STROKE)
                .queryParam(PARAMETER_COLOUR_CODE, COLOUR_CODE)
        .when()
                .post(path + V1 + BARCODES_PATH)
        .then()
                .statusCode(SC_UNSUPPORTED_MEDIA_TYPE);
    }

    @Test
    public void shouldGetProductsByPostBarcodesAndStrokeAndColourCodeAndReplenishmentMethodForJson() {
        given()
                .config(relaxedValidationConfig).contentType(ContentType.JSON)
                .body(getInputAsBarcode())
                .queryParam(PARAMETER_STROKE, STROKE)
                .queryParam(PARAMETER_COLOUR_CODE, COLOUR_CODE)
                .queryParam(PARAMETER_REPLENISHMENT_METHOD, REPLENISHMENT_METHOD)
        .when()
                .post(path + V1 + BARCODES_PATH)
        .then()
                .statusCode(SC_OK)//.extract().response().prettyPeek();
                .assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON))
                .body(MATCHER_COUNT_PRODUCTS_FROM_LIST_JSON, equalTo(1));
    }

    @Test
    public void shouldGetUnsupportedMediaTypeByPostBarcodesAndStrokeAndColourCodeAndReplenishmentMethodForXml() {
        given()
                .config(relaxedValidationConfig).accept(MediaType.APPLICATION_XML_VALUE).contentType(ContentType.XML)
                .body(XML_HEADER
                        + getInputAsXmlBarcode())
                .queryParam(PARAMETER_STROKE, STROKE)
                .queryParam(PARAMETER_COLOUR_CODE, COLOUR_CODE)
                .queryParam(PARAMETER_REPLENISHMENT_METHOD, REPLENISHMENT_METHOD)
        .when()
                .post(path + V1 + BARCODES_PATH)
        .then()
                .statusCode(SC_UNSUPPORTED_MEDIA_TYPE);
    }


    @Test
    public void shouldGetProductsByPostHierarchyLevel8ValuesWithStrokeForJsonItem() {
        given()
                .config(relaxedValidationConfig).accept(MediaType.APPLICATION_JSON_VALUE).contentType(ContentType.JSON)
                .body(POST_HIERARCHY_LEVEL_8_VALUES_JSON)
                .queryParam(PARAMETER_STROKE, STROKE)
                .when()
                .post(path + V1 + HIERARCHY_LEVEL8_VALUES_PATH)
                .then()
                .statusCode(SC_OK)
                .assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_LISTINGS_200_SCHEMA_JSON))
                .body(MATCHER_COUNT_PRODUCTS_FROM_LIST_JSON, equalTo(1));
    }

    @Test
    public void shouldGetProductsByPostHierarchyLevel8ValuesWithStrokeAndReplenishmentMethodForJsonItem() {
        given()
                .config(relaxedValidationConfig).accept(MediaType.APPLICATION_JSON_VALUE).contentType(ContentType.JSON)
                .body(POST_HIERARCHY_LEVEL_8_VALUES_JSON)
                .queryParam(PARAMETER_STROKE, STROKE)
                .queryParam(PARAMETER_REPLENISHMENT_METHOD, REPLENISHMENT_METHOD)
                .when()
                .post(path + V1 + HIERARCHY_LEVEL8_VALUES_PATH)
                .then()
                .statusCode(SC_OK)
                .assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_LISTINGS_200_SCHEMA_JSON))
                .body(MATCHER_COUNT_PRODUCTS_FROM_LIST_JSON, equalTo(1));
    }

    @Test
    public void getsProductsByPostProductIdsAndStrokeAndColourCodeForJson() {
        given()
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .body(getInputAsProductId())
                .queryParam(PARAMETER_STROKE, "100")
                .queryParam(PARAMETER_COLOUR_CODE, COLOUR_CODE)
        .when()
                .post(path + V1 + IDS_PATH)
        .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON))
                .body(MATCHER_COUNT_PRODUCTS_FROM_LIST_JSON, equalTo(1))
                .body(PRODUCT_ID_PATH, equalTo(PRODUCT_ID));
    }

    @Test
    public void shouldGetProductsByPostHierarchyLevel8ValuesXmlWithStrokeAndReplenishmentMethodForJsonItem() {
        given()
                .config(relaxedValidationConfig).accept(MediaType.APPLICATION_JSON_VALUE).contentType(ContentType.XML)
                .body(POST_HIERARCHY_LEVEL_8_VALUES_XML)
                .queryParam(PARAMETER_STROKE, STROKE)
                .queryParam(PARAMETER_REPLENISHMENT_METHOD, REPLENISHMENT_METHOD)
                .when()
                .post(path + V1 + HIERARCHY_LEVEL8_VALUES_PATH)
                .then()
                .statusCode(SC_UNSUPPORTED_MEDIA_TYPE);
    }

    @Test
    public void getsProductsByPostProductIdsAndStrokeAndColourCodeAndReplenishmentMethodForJson() {
        given()
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .body(getInputAsProductId())
                .queryParam(PARAMETER_STROKE, "100")
                .queryParam(PARAMETER_COLOUR_CODE, COLOUR_CODE)
                .queryParam(PARAMETER_REPLENISHMENT_METHOD, REPLENISHMENT_METHOD)
        .when()
                .post(path + V1 + IDS_PATH)
        .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON))
                .body(MATCHER_COUNT_PRODUCTS_FROM_LIST_JSON, equalTo(1))
                .body(PRODUCT_ID_PATH, equalTo(PRODUCT_ID));
    }

    @Test
    public void getsProductsByPostProductIdsAndStrokeForJson() {
        given()
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .body(getInputAsProductId())
                .queryParam(PARAMETER_STROKE, "100")
        .when()
                .post(path + V1 + IDS_PATH)
        .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON))
                .body(MATCHER_COUNT_PRODUCTS_FROM_LIST_JSON, equalTo(1))
                .body(PRODUCT_ID_PATH, equalTo(PRODUCT_ID));
    }

    @Test
    public void getsProductsByPostProductIdsAndColourCodeForJson() {
        given()
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .body(getInputAsProductId())
                .queryParam(PARAMETER_COLOUR_CODE, COLOUR_CODE)
        .when()
                .post(path + V1 + IDS_PATH)
        .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON))
                .body(MATCHER_COUNT_PRODUCTS_FROM_LIST_JSON, equalTo(1))
                .body(PRODUCT_ID_PATH, equalTo(PRODUCT_ID));
    }

    @Test
    public void searchProducts() {
        final int pageNo = 0;
        final int pageSize = 2;

        given()
                .config(relaxedValidationConfig)
                .queryParam(PARAMETER_ID, PRODUCT_ID_REGEX)
                .queryParam(PARAMETER_PAGE_NO, pageNo)
                .queryParam(PARAMETER_PAGE_SIZE, pageSize)
        .when()
                .get(path + V1 + "search")
        .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("contract/raml/responses/get-products-listings-paging-200.schema.json"))
                .rootPath("products.listing")
                .body("content.size()", equalTo(1))
                .body("content[0].productId", is(PRODUCT_ID))
                .body("totalElements", is(1))
                .body("number", is(pageNo))
                .body("size", is(pageSize))
                .body("totalPages", is(1))
                .body("numberOfElements", is(1))
                .body("first", is(true))
                .body("last", is(true));
    }

    @Test
    public void getProductGroups() {
        final String groupCountMatcher = getGroupCountMatcher(ATTRIBUTE_PARENT_PRODUCT_ID);

        given()
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .queryParam(PARAMETER_GROUPING, ATTRIBUTE_PARENT_PRODUCT_ID)
                .queryParam(PARAMETER_STROKE, STROKE)
                .body(POST_HIERARCHY_LEVEL_8_VALUES_JSON)
        .when()
                .post(path + V1 + GROUPING_HIERARCHY_LEVEL_8_PATH)
        .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_POST_ITEM_IDS_GROUPED_PRODUCTS_SCHEMA_JSON))
                .body(groupCountMatcher, equalTo(1));
    }

    @Test
    public void getNestedProductGroups() {
        final String groupCountMatcher = getGroupCountMatcher(ATTRIBUTE_COLOUR_CODE);
        final String nestedGroupCountMatcher = getNestedGroupCountMatcher();

        given()
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .queryParam(PARAMETER_GROUPING, ATTRIBUTE_COLOUR_CODE)
                .queryParam(PARAMETER_STROKE, STROKE)
                .body(POST_HIERARCHY_LEVEL_8_VALUES_JSON)
        .when()
                .post(path + V1 + GROUPING_HIERARCHY_LEVEL_8_PATH)
        .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_POST_ITEM_IDS_GROUPED_PRODUCTS_SCHEMA_JSON))
                .body(groupCountMatcher, equalTo(1))
                .body(nestedGroupCountMatcher, equalTo(1));
    }

    @Test
    public void searchProductsBasedOnAssortmentListType() {
        final int pageNo = 0;
        final int pageSize = 2;

        given()
                .config(relaxedValidationConfig)
                .queryParam(PARAMETER_ID, PRODUCT_ID_REGEX)
                .queryParam(PARAMETER_PAGE_NO, pageNo)
                .queryParam(PARAMETER_PAGE_SIZE, pageSize)
                .queryParam("assortmentListType", "OUTLET")
                .when()
                .get(path + V1 + "search")
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("contract/raml/responses/get-products-listings-paging-200.schema.json"))
                .rootPath("products.listing")
                .body("content.size()", equalTo(1))
                .body("content[0].productId", is(PRODUCT_ID))
                .body("totalElements", is(1))
                .body("number", is(pageNo))
                .body("size", is(pageSize))
                .body("totalPages", is(1))
                .body("numberOfElements", is(1))
                .body("first", is(true))
                .body("last", is(true));
    }

    @Test
    public void getsProductsFilteredByAssortmentListType() {
        given()
                .config(relaxedValidationConfig)
                .queryParam("assortmentListType", "OUTLET")
                .when()
                .get(path + V1 + "listing")
                .then()
                .statusCode(200)
                .body("products.listing.totalElements", equalTo(initialData + newlyCreatedProducts.size()));
    }


    private String getGroupCountMatcher(final String grouping) {
        return grouping + MATCHER_COUNT_GROUPS_JSON;
    }

    private String getNestedGroupCountMatcher() {
        return ATTRIBUTE_COLOUR_CODE + "[0]." + ATTRIBUTE_COLOUR_CODE + MATCHER_COUNT_GROUPS_JSON;
    }

    private String getInputAsProductId() {
        return "{\"productId\":[" + PRODUCT_ID + ",\"23213809bbbbdsdiadyh98hdahd\"]" + "\n}";
    }

    private String getInputAsBarcode() {
        return "{ \"barcodes\": [\"06478638\"]}";
    }

    private String getInputAsXmlBarcode() {
        return "<barcodes>\n"
                + "    <barcode>06478638</barcode>\n"
                + "</barcodes>";
    }

}
