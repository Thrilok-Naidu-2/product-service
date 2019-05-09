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
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.apache.http.HttpStatus.SC_INTERNAL_SERVER_ERROR;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * These tests are to check the whole pipeline, from populating the database to what the API returns.
 */
@ExtendWith(SpringExtension.class)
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

	private Product testProducts = buildTestProducts();

	private Product buildTestProducts() {
		return ProductFactory.getProduct();
	}

	private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());


	private static final String CONTRACT_RAML_RESPONSES_PATH = "contract/raml/responses/";
	
	private static final String CONTRACT_RAML_RESPONSES_GET_PRODUCT_INTEGRITY_DATA_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "get-product-integrity-data-200.schema.json";

	public static final String QUERY_PARAM_FROMDATE = "fromDate";

	public static final String QUERY_PARAM_TODATE = "toDate";

	/**
	 * Pre-test method to prepare the database for the tests.
	 */
	@BeforeEach
	public void setup() {
		path = productConfig.getEndpoint() + ":" + port + "/api/meta/v1";
		final UserConfig.User user = userConfig.getUser();
		RestAssured.authentication = basic(user.getName(), user.getPassword());
		newlyCreatedProducts = new ArrayList<>();

		initialData = (int) productRepository.count();
		productRepository.save(testProducts);
		newlyCreatedProducts.add(testProducts);

		productIntegrityDatas = new ArrayList<>();
		productIntegrityDatas.add(testIntegrityDataService);
		productIntegrityDataRepository.saveAll(productIntegrityDatas);
	}

	@AfterEach
	public void tearDown() {
		if (newlyCreatedProducts != null && newlyCreatedProducts.size() > 0) {
			productRepository.deleteAll();
			productIntegrityDataRepository.deleteAll();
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
				.queryParam(QUERY_PARAM_FROMDATE, fromDateStr)
				.queryParam(QUERY_PARAM_TODATE, toDateStr)
				.when()
				.get(path + DATA_INTEGRITY_PATH)
				.then().statusCode(HttpStatus.SC_OK)
				.body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCT_INTEGRITY_DATA_200_SCHEMA_JSON));
	}

	@Test
	public void shouldGetInternalServerErrorByProductIntegrityDataListForMissingQueryParam() {
		given()
				.config(relaxedValidationConfig)
				.queryParam(QUERY_PARAM_FROMDATE, fromDateStr)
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
				.queryParam(QUERY_PARAM_FROMDATE, fromDateStr)
				.queryParam(QUERY_PARAM_TODATE, toDateStr)
				.when()
				.post(path + DATA_INTEGRITY_PATH)
				.then().statusCode(HttpStatus.SC_OK)
				.body("status", equalTo("Completed"));
	}

	@Test
	public void shouldThrowErrorIfFileIsMissingPostProductIntegrityDataListForDateRange() {
		given()
				.config(relaxedValidationConfig)
				.queryParam(QUERY_PARAM_FROMDATE, fromDateStr)
				.queryParam(QUERY_PARAM_TODATE, toDateStr)
				.when()
				.post(path + DATA_INTEGRITY_PATH)
				.then().statusCode(HttpStatus.SC_INTERNAL_SERVER_ERROR);
	}

}