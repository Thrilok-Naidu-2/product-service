package com.marksandspencer.product;

import com.fasterxml.jackson.databind.JsonNode;
import com.github.fge.jackson.JsonLoader;
import com.marksandspencer.product.configuration.ProductConfig;
import com.marksandspencer.product.configuration.SecurityConfig;
import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.repository.ProductRepository;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.matcher.RestAssuredMockMvcMatchers.matchesXsdInClasspath;
import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * These tests are to check the whole pipeline, from populating the database to what the API returns.
 */
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
public class DownstreamIntegrationTest {

	private static final String V1 = "v1/";

	private static final String PRODUCT_PATH = "id/";

	private static final String PRODUCT_ID = "1234";

	private static final String PRODUCT_ID_REGEX = "^1234$";

	private static final String PARAMETER_PAGE_NO = "page";

	private static final String PARAMETER_PAGE_SIZE = "size";

	private static final String PARAMETER_ID = "productId";

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private ProductConfig productConfig;

	@Autowired
	private SecurityConfig securityConfig;

	@LocalServerPort
	private int port;

	private String path;

	private int initialData;

	private List<Product> newlyCreatedProducts;

	private Product testService = buildTestService();

	private Product buildTestService() {
		return ProductFactory.getProduct();
	}

	private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());


	/**
	 * Pre-test method to prepare the database for the tests.
	 */
	@Before
	public void setup() {
		path = productConfig.getEndpoint() + ":" + port + "/api/products/";
		final SecurityConfig.User user = securityConfig.getUser();
		RestAssured.authentication = basic(user.getName(), user.getPassword());
		newlyCreatedProducts = new ArrayList<>();

		initialData = (int) productRepository.count();
		productRepository.save(testService);
		newlyCreatedProducts.add(testService);
	}

	@After
	public void tearDown() {
		if (newlyCreatedProducts != null && newlyCreatedProducts.size() > 0) {
			productRepository.delete(newlyCreatedProducts);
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
				.body("products.listing.content.size()", equalTo(initialData + newlyCreatedProducts.size()));
	}

	@Test
	public void getsProductByName() {
		given()
				.config(relaxedValidationConfig)
		.when()
				.get(path + V1 + PRODUCT_PATH + testService.getProductId())
		.then()
				.statusCode(200)
				.body(matchesJsonSchemaInClasspath("contract/raml/responses/get-product-200.schema.json"));
	}

	@Test
	public void getsProductsByProductIds() {
		given()
				.config(relaxedValidationConfig)
				.contentType(ContentType.JSON)
				.body("{\"productId\":[" + PRODUCT_ID + ",\"23213809bbbbdsdiadyh98hdahd\"]" + "\n}")
		.when()
				.post(path + V1 + "details")
		.then()
				.statusCode(200)
				.body(matchesJsonSchemaInClasspath("contract/raml/responses/get-products-200.schema.json"))
				.body("products.size()", equalTo(1))
				.body("products[0].productId", equalTo(PRODUCT_ID));
	}

	@Test
	public void shouldGetProductsByPostBarcodesForJson() {
		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
				.body("{ \"barcodes\": [\"03771471\", \"03771662\", \"03435823\"]}")
				.queryParam("stroke", "")
				.when().post(path + V1 + "details/barcodes")
				.then().statusCode(SC_OK)//.extract().response().prettyPeek();
				.assertThat().body(matchesJsonSchemaInClasspath("contract/raml/responses/get-products-200.schema.json"))
				.body("products.size()", equalTo(3));
	}

	@Test
	public void shouldGetProductsByPostBarcodesAndStrokeForJson() {
		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
				.body("{ \"barcodes\": [\"03771471\", \"03771662\", \"03435823\"]}")
				.queryParam("stroke", "6078Q")
				.when().post(path + V1 + "details/barcodes")
				.then().statusCode(SC_OK)//.extract().response().prettyPeek();
				.assertThat().body(matchesJsonSchemaInClasspath("contract/raml/responses/get-products-200.schema.json"))
		.body("products.size()", equalTo(2));
	}

	@Test
	public void shouldGetProductsByPostBarcodesForXml() {
		given().config(relaxedValidationConfig).accept(MediaType.APPLICATION_XML_VALUE).contentType(ContentType.XML)
				.body("<?xml version=\"1.0\" encoding=\"UTF-8\" ?>\n"
						+ "<barcodes>\n"
						+ "    <barcode>03771471</barcode>\n"
						+ "    <barcode>03771662</barcode>\n"
						+ "    <barcode>03435823</barcode>\n"
						+ "</barcodes>")
				.when().post(path + V1 + "details/barcodes")
				.then().statusCode(SC_OK)//.extract().response().prettyPeek();
				.assertThat().body(matchesXsdInClasspath("contract/raml/responses/get-products-200.schema.xsd"))
				// for xml the size is counting the number of product objects inside products
				.body("products.product.size()", equalTo(3));
	}

	@Test
	public void shouldGetProductsByPostBarcodesAndStrokeForXml() {
		given().config(relaxedValidationConfig).accept(MediaType.APPLICATION_XML_VALUE).contentType(ContentType.XML)
				.body("<?xml version=\"1.0\" encoding=\"UTF-8\" ?>\n"
						+ "<barcodes>\n"
						+ "    <barcode>03771471</barcode>\n"
						+ "    <barcode>03771662</barcode>\n"
						+ "    <barcode>03435823</barcode>\n"
						+ "</barcodes>")
				.queryParam("stroke", "6078Q")
				.when().post(path + V1 + "details/barcodes")
				.then().statusCode(SC_OK)//.extract().response().prettyPeek();
				.assertThat().body(matchesXsdInClasspath("contract/raml/responses/get-products-200.schema.xsd"))
				.body("products.product.size()", equalTo(2));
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
				.root("products.listing")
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

	private JsonNode getJsonObjectFromFile(final String fileName) {
		final JsonNode jsonNode;
		try {
			jsonNode = JsonLoader.fromResource("/" + fileName);
			return jsonNode;
		} catch (IOException e) {
			e.printStackTrace();
		}

		return null;
	}

}