package com.marksandspencer.pack;

import com.marksandspencer.pack.configuration.ProductConfig;
import com.marksandspencer.pack.configuration.UserConfig;
import com.marksandspencer.pack.domain.ProductPack;
import com.marksandspencer.pack.factory.ProductPackFactory;
import com.marksandspencer.pack.repository.ProductPackRepository;
import com.netflix.hystrix.Hystrix;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.basic;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertThat;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = {"security.basic.enabled = false"})
@ActiveProfiles("acceptanceTest")
public class ProductPackAcceptanceTest {

    private final String PRODUCT_ID = "1234";

    private final String PATH = "/api/packs/";

    private static final String PRODUCT_PACKS_PATH = "v1/productId/";

    private final List<ProductPack> DEFAULT_PRODUCT_PACK = ProductPackFactory.getProductPacksList();

    private static final String CONTRACT_RAML_PATH = "contract/raml";

    private static final String CONTRACT_RAML_RESPONSES_PATH = CONTRACT_RAML_PATH + "/responses";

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
