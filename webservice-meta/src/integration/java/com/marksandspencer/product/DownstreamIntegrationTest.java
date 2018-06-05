package com.marksandspencer.product;

import com.marksandspencer.product.configuration.ProductConfig;
import com.marksandspencer.product.configuration.UserConfig;
import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductIntegrityData;
import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.repository.ProductIntegrityDataRepository;
import com.marksandspencer.product.repository.ProductRepository;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import org.apache.http.HttpStatus;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.apache.http.HttpStatus.SC_INTERNAL_SERVER_ERROR;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;
import static org.springframework.data.mongodb.core.query.Update.update;

/**
 * These tests are to check the whole pipeline, from populating the database to what the API returns.
 */
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("test")
public class DownstreamIntegrationTest {

	private static final String V1 = "v1/";

	private static final String PRODUCT_PATH = "id/";

	private static final String COUNT_PATH = "/count/";

	private static final String DATA_INTEGRITY_PATH = "/data/integrity/";

	private final String fromDateStr = "28-05-2018";

	private final String toDateStr = "29-05-2018";


	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private ProductIntegrityDataRepository productIntegrityDataRepository;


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

	private List<Product> newlyCreatedProducts;

	private List<ProductIntegrityData> productIntegrityDatas;

	private ProductIntegrityData testIntegrityDataService = buildTestIntegrityDataService();

	private ProductIntegrityData buildTestIntegrityDataService() {
		return ProductFactory.getProductIntegrityData();
	}

	private Product testService = buildTestService();

	private Product buildTestService() {
		return ProductFactory.getProduct();
	}

	private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());


	private static final String CONTRACT_RAML_RESPONSES_PATH = "contract/raml/responses/";
	
	private static final String CONTRACT_RAML_RESPONSES_GET_PRODUCT_INTEGRITY_DATA_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "get-product-integrity-data-200.example.json";


	/**
	 * Pre-test method to prepare the database for the tests.
	 */
	@Before
	public void setup() {
		path = productConfig.getEndpoint() + ":" + port + "/api/meta";
		final UserConfig.User user = userConfig.getUser();
		RestAssured.authentication = basic(user.getName(), user.getPassword());
		newlyCreatedProducts = new ArrayList<>();

		initialData = (int) productRepository.count();
		productRepository.save(testService);
		newlyCreatedProducts.add(testService);
		mongoTemplate.updateMulti(query(where("_id").is("1234")), update("outletProduct", "N"), Product.class);

		productIntegrityDatas = new ArrayList<>();
		productIntegrityDatas.add(testIntegrityDataService);
		productIntegrityDataRepository.save(productIntegrityDatas);
	}

	@After
	public void tearDown() {
		if (newlyCreatedProducts != null && newlyCreatedProducts.size() > 0) {
			productRepository.delete(newlyCreatedProducts);
		}
	}

	@Test
	public void getProductsCount() {
		given()
				.config(relaxedValidationConfig)
				.when()
				.get(path + COUNT_PATH)
				.then()
				.statusCode(200)
				.body("count", equalTo(initialData + newlyCreatedProducts.size()));
	}


	@Test
	public void shouldGetProductIntegrityDataListForDateRange() {
		given()
				.config(relaxedValidationConfig)
				.queryParam("fromdate", fromDateStr)
				.queryParam("todate", toDateStr)
				.when()
				.get(path + DATA_INTEGRITY_PATH)
				.then().statusCode(HttpStatus.SC_OK)
				.body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCT_INTEGRITY_DATA_200_SCHEMA_JSON));
	}

	@Test
	public void shouldGetInternalServerErrorByProductIntegrityDataListForDateRangeForXml() {
		given()
				.config(relaxedValidationConfig)
				.queryParam("fromdate", fromDateStr)
				.when()
				.post(path + DATA_INTEGRITY_PATH)
				.then()
				.statusCode(SC_INTERNAL_SERVER_ERROR);

	}

	@Test
	public void shouldPostProductIntegrityDataListForDateRange() {
		File file = new File(Thread.currentThread().getContextClassLoader().getResource("test-data.csv").getFile());
		given()
				.config(relaxedValidationConfig)
				.multiPart(file)
				.queryParam("fromdate", fromDateStr)
				.queryParam("todate", toDateStr)
				.when()
				.post(path + DATA_INTEGRITY_PATH)
				.then().statusCode(HttpStatus.SC_OK)
				.body("status", equalTo("Additional IDocs Present in CSV"));
	}

	@Test
	public void shouldThrowErrorIfFileIsMissingPostProductIntegrityDataListForDateRange() {
		given()
				.config(relaxedValidationConfig)
				.queryParam("fromdate", fromDateStr)
				.queryParam("todate", toDateStr)
				.when()
				.post(path + DATA_INTEGRITY_PATH)
				.then().statusCode(HttpStatus.SC_INTERNAL_SERVER_ERROR);
	}

}