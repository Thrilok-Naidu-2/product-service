package com.marksandspencer.product;

import com.marksandspencer.product.configuration.ProductConfig;
import com.marksandspencer.product.configuration.UserConfig;
import com.marksandspencer.product.domain.ProductPack;
import com.marksandspencer.product.domain.ProductPackListing;
import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.factory.ProductPackFactory;
import com.marksandspencer.product.repository.ProductPackRepository;
import com.marksandspencer.product.service.ProductPackService;
import com.netflix.hystrix.Hystrix;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.apache.http.HttpStatus;
import org.junit.After;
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

import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.junit.Assert.assertThat;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;
import static org.springframework.data.mongodb.core.query.Update.update;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = {"security.basic.enabled = false"})
@ActiveProfiles("test")
public class ProductPackAcceptanceTest {

    private final String PRODUCT_ID = "1234";

    private final String PATH = "/api/products/v1/packs";

    private final String PRODUCT_PACK_PATH = "listing/id/";

    private static final String PRODUCT_PACKS_PATH = "details/productId/";

    private final PageImpl<ProductPackListing> DEFAULT_PRODUCT_PACK_LISTING = ProductPackFactory.getProductPackList();

    private final List<ProductPack> DEFAULT_PRODUCT_PACK = ProductPackFactory.getProductPacksList();

    private static final String CONTRACT_RAML_PATH = "contract/raml";

    private static final String CONTRACT_RAML_RESPONSES_PATH = CONTRACT_RAML_PATH + "/responses";

    private static final String PRODUCTS_LISTING_PAGED_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "/get-products-pack-listings-paging-200.schema.json";

    private static final String PRODUCT_PACKS_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "/get-product-packs-200.schema.json";

    private final RestAssuredConfig VALIDATION_CONFIG = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    private List<ProductPack> newlyCreatedProductPacks;

    @Autowired
    private ProductPackRepository productPackRepository;

    @Autowired
    private ProductConfig productConfig;

    @Autowired
    private UserConfig userConfig;

    @LocalServerPort
    private int port;

    /**
     * Pre-test method to prepare the database for the tests.
     */
    @Before
    public void setup() {
        final UserConfig.User user = userConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());

        buildTestSetUp();
    }

    @After
    public void tearDown(){
        if (newlyCreatedProductPacks != null && newlyCreatedProductPacks.size() > 0) {
            productPackRepository.delete(newlyCreatedProductPacks);
        }
    }

    @AfterClass
    public static void tearDownAfterClass() {
        Hystrix.reset();
    }

    /*@Test
    public void shouldGetProductPackById(){

        final String path = baseUrl + port + productServiceUri + PRODUCT_PACK_PATH + PRODUCT_ID;

        when(mockService.getProductPackByProductId(any(Pageable.class), eq(PRODUCT_ID))).thenReturn(DEFAULT_PRODUCT_PACK_LISTING);

        given().config(VALIDATION_CONFIG).contentType(ContentType.JSON)
                .get(path)
        .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(PRODUCTS_LISTING_PAGED_200_SCHEMA_JSON));

        verify(mockService, times(1)).getProductPackByProductId(any(Pageable.class), eq(PRODUCT_ID));
    } */

   /* @Test
    public void shouldGetProductPacksByProductId(){

        final String path = baseUrl + port + productServiceUri + PRODUCT_PACKS_PATH + PRODUCT_ID;

        when(mockService.getProductPacksByProductId(eq(PRODUCT_ID))).thenReturn(DEFAULT_PRODUCT_PACK);

        given()
                .config(VALIDATION_CONFIG)
                .contentType(ContentType.JSON)
                .get(path)
        .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(PRODUCT_PACKS_200_SCHEMA_JSON));

        verify(mockService, times(1)).getProductPacksByProductId(eq(PRODUCT_ID));
    }*/

    private void buildTestSetUp() {

        final int initialData = (int) productPackRepository.count();
        assertThat(initialData, is(0));

        createAndAddProductPack();

        final int newCount = (int) productPackRepository.count();
        assertThat(newCount, is(initialData + 1));
    }

    private void createAndAddProductPack(){

        final ProductPack productPack = createProductPack();
        newlyCreatedProductPacks = new ArrayList<>();
        newlyCreatedProductPacks.add(productPack);
        productPackRepository.save(productPack);

    }
    private ProductPack createProductPack() {
        return ProductPackFactory.getProductPack();
    }

    private String getDetailsPath() {
        return productConfig.getEndpoint() + ":" + port + PATH + PRODUCT_PACKS_PATH;
    }

}
