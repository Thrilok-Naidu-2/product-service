package com.marksandspencer.product;

import com.marksandspencer.product.domain.ProductStatusEvent;
import com.marksandspencer.product.factory.ProductStatusEventFactory;
import com.marksandspencer.product.repository.ProductStatusEventRepository;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import org.apache.http.HttpStatus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * These tests are to check the whole pipeline, from populating the database to what the API returns.
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("integrationtest")
public class DownstreamIntegrationTest {

    private static final String V1 = "v1/";

    private static final String PRODUCT_FIRSTLIVE_PATH = "firstlive/";

    private static final String GET_PRODUCT_ID_PATH = "id/";

    private static final String POST_PRODUCT_IDS_PATH = "ids/";

    private static final String CONTRACT_RAML_RESPONSES_PATH = "contract/raml/responses/";

    private static final String CONTRACT_RAML_RESPONSES_GET_PRODUCT_STATUS_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "get-product-status-200.schema.json";

    private static final String CONTRACT_RAML_RESPONSES_GET_PRODUCTS_STATUS_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "get-products-status-200.schema.json";

    private static final String MATCHER_COUNT_PRODUCTS_FROM_LIST_JSON = "products.size()";

    private static final String PRODUCT_ID_PATH = "products[0].productId";

    private static final String CONTRACT_RAML_RESPONSES_GET_PRODUCTS_LISTING_PAGED_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "/get-products-firstlive-listings-paging-200.example.json";


    @Autowired
    private ProductStatusEventRepository productStatusEventRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @LocalServerPort
    private int port;

    private String path;

    private List<ProductStatusEvent> newlyCreatedProducts;

    private final ProductStatusEvent testData = buildTestService();

    private ProductStatusEvent buildTestService() {
        return ProductStatusEventFactory.getProductStatusEvent();
    }

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    /**
     * Pre-test method to prepare the database for the tests.
     */
    @BeforeEach
    public void setup() {
        path = "http://localhost:" + port + "/api/products/";
        newlyCreatedProducts = new ArrayList<>();

        productStatusEventRepository.save(testData);
        newlyCreatedProducts.add(testData);

    }

    @AfterEach
    public void tearDown() {
        if (newlyCreatedProducts != null && newlyCreatedProducts.size() > 0) {
            productStatusEventRepository.deleteAll(newlyCreatedProducts);
        }
    }

    @Test
    public void getFirstLiveProducts() {
        given()
                .config(relaxedValidationConfig)
                .when()
                .get(path + V1 + PRODUCT_FIRSTLIVE_PATH + "listing")
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_LISTING_PAGED_200_SCHEMA_JSON));
    }

    @Test
    public void getsProductStatusByProductId() {
        given()
                .config(relaxedValidationConfig)
        .when()
                .get(path + V1 + PRODUCT_FIRSTLIVE_PATH + GET_PRODUCT_ID_PATH + testData.getProductId())
        .then()
                .statusCode(HttpStatus.SC_OK)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCT_STATUS_200_SCHEMA_JSON));
    }

    @Test
    public void getsProductStatusesByProductIds() {
        given()
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .body(getInputAsProductId(testData.getProductId()))
        .when()
                .post(path + V1 + PRODUCT_FIRSTLIVE_PATH + POST_PRODUCT_IDS_PATH)
        .then()
                .statusCode(HttpStatus.SC_OK)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_STATUS_200_SCHEMA_JSON))
                .body(MATCHER_COUNT_PRODUCTS_FROM_LIST_JSON, equalTo(1))
                .body(PRODUCT_ID_PATH, equalTo(testData.getProductId()));
    }

    private String getInputAsProductId(final String id) {
        return "{\"productId\":[" + id + ",\"23213809bbbbdsdiadyh98hdahd\"]" + "\n}";
    }

}
