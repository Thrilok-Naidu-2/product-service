package com.marksandspencer.product;

import com.marksandspencer.product.configuration.ProductConfig;
import com.marksandspencer.product.configuration.UserConfig;
import com.marksandspencer.product.domain.ProductPack;
import com.marksandspencer.product.factory.ProductPackFactory;
import com.marksandspencer.product.repository.ProductPackRepository;
import com.netflix.hystrix.Hystrix;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;
import static org.springframework.data.mongodb.core.query.Update.update;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("test")
public class ProductPackIntegrationTest {

    private static final String V1 = "v1/";

    private static final String PRODUCT_PACK_PATH = "packs/listing/id/";

    private static final String PRODUCT_ID = "1234";

    private static final String PARAMETER_PAGE_NO = "page";

    private static final String PARAMETER_PAGE_SIZE = "size";

    private static final String CONTRACT_RAML_RESPONSES_PATH = "contract/raml/responses/";

    private static final String CONTRACT_RAML_RESPONSES_GET_PRODUCTS_PACK_LISTINGS_PAGED_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "get-products-pack-listings-paging-200.schema.json";

    @Autowired
    ProductPackRepository productPackRepository;

    @Autowired
    private ProductConfig productConfig;

    @Autowired
    private UserConfig userConfig;

    @Autowired
    private MongoTemplate mongoTemplate;

    @LocalServerPort
    private int port;

    private String path;

    private int initialData;

    private List<ProductPack> newlyCreatedProductPacks;

    private ProductPack testService = buildTestService();

    private ProductPack buildTestService() {
        return ProductPackFactory.getProductPack();
    }
    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    @AfterClass
    public static void tearDownAfterClass() {
        Hystrix.reset();
    }

    @Before
    public void setUp(){

        path = productConfig.getEndpoint() + ":" + port + "/api/products/";
        final UserConfig.User user = userConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());
        newlyCreatedProductPacks = new ArrayList<>();

        initialData = (int) productPackRepository.count();
        productPackRepository.save(testService);
        newlyCreatedProductPacks.add(testService);
        mongoTemplate.updateMulti(query(where("_id").is("1234")), update("productPack", "N"), ProductPack.class);
    }

    @After
    public void tearDown() {
        if (newlyCreatedProductPacks != null && newlyCreatedProductPacks.size() > 0) {
            productPackRepository.delete(newlyCreatedProductPacks);
        }
    }

    @Test
    public void getProductPackById(){

        System.out.println("newlyCreatedProductPacks.size() "+ newlyCreatedProductPacks.size());
        System.out.println("initialData "+initialData);
        given()
                .config(relaxedValidationConfig)
        .when()
                .get(path + V1 + PRODUCT_PACK_PATH + testService.getProductId())
        .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("contract/raml/responses/get-products-pack-listings-paging-200.schema.json"))
                .body("productPacks.listing.totalElements", equalTo(initialData + newlyCreatedProductPacks.size()));



    }

}
