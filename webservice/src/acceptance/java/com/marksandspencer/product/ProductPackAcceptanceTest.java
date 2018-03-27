package com.marksandspencer.product;

import com.marksandspencer.product.configuration.UserConfig;
import com.marksandspencer.product.domain.ProductPackListing;
import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.factory.ProductPackFactory;
import com.marksandspencer.product.service.ProductPackService;
import com.netflix.hystrix.Hystrix;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.apache.http.HttpStatus;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = {"security.basic.enabled = false"})
@ActiveProfiles("test")
public class ProductPackAcceptanceTest {


    @LocalServerPort
    private int port;

    private String baseUrl = "http://localhost:";

    private String productServiceUri = "/api/products/v1/";

    @MockBean(name = "productPackService")
    private ProductPackService mockService;

    private final String productId = "1234";

    private final String getProductPackPath = "packs/listing/id/";

    private final PageImpl<ProductPackListing> defaultProductPackList = ProductPackFactory.getProductPackList();

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    private static final String CONTRACT_RAML_PATH = "contract/raml";

    private static final String CONTRACT_RAML_RESPONSES_PATH = CONTRACT_RAML_PATH + "/responses";

    private static final String CONTRACT_RAML_RESPONSES_GET_PRODUCTS_LISTING_PAGED_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "/get-products-pack-listings-paging-200.schema.json";


    @Autowired
    private UserConfig userConfig;

    /**
     * Pre-test method to prepare the database for the tests.
     */
    @Before
    public void setup() {
        final UserConfig.User user = userConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());
    }

    @AfterClass
    public static void tearDownAfterClass() {
        Hystrix.reset();
    }

    @Test
    public void shouldGetProductPackById(){

        final String path = baseUrl + port + productServiceUri + getProductPackPath + productId;

        when(mockService.getProductPackByProductId(any(Pageable.class), eq(productId))).thenReturn(defaultProductPackList);

        given().config(relaxedValidationConfig).contentType(ContentType.JSON)
                .get(path)
        .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_LISTING_PAGED_200_SCHEMA_JSON));

        verify(mockService, times(1)).getProductPackByProductId(any(Pageable.class), eq(productId));
    }

}
