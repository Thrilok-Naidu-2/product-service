package com.marksandspencer.product;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TextNode;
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
import org.apache.http.HttpStatus;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.junit.Assert.assertEquals;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * These tests are to check the whole pipeline, from populating the database to what the API returns.
 */
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
public class DownstreamIntegrationTest {

	public static final String V1 = "v1/";

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private ProductConfig productConfig;

	@Autowired
	private SecurityConfig securityConfig;

	@LocalServerPort
	private int port;

	private String path;

	private List<Product> initialData;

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
		newlyCreatedProducts = new ArrayList<Product>();

		initialData = productRepository.findAll();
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
		given().config(relaxedValidationConfig).get(path + V1 + "listing")
				.then()
				.statusCode(200)
				.body("products.listing.size()", equalTo(initialData.size() + 1));
	}

	@Test
	public void getsProductByName() {
		given().config(relaxedValidationConfig).get(path + V1 + testService.getProductId())
				.then()
				.statusCode(200)
				.body(matchesJsonSchemaInClasspath("contract/raml/get-products-productId.schema.json"));
	}

	@Test
	public void putProductSuccess() {
		final ObjectNode objectNode = (ObjectNode) getJsonObjectFromFile("put-products-productId-200.example.json");
		final String mockedProductId = "1546234";
		objectNode.set("productId", new TextNode(mockedProductId));

		given().config(relaxedValidationConfig).body(objectNode).contentType(ContentType.JSON)
				.when().put(path + V1 + mockedProductId)
				.then().assertThat().statusCode(HttpStatus.SC_CREATED);

		final Product createdProduct = productRepository.findByProductId(mockedProductId);
		if (createdProduct != null) {
			newlyCreatedProducts.add(createdProduct);
		}

		given().config(relaxedValidationConfig).get(path  + V1 + mockedProductId)
				.then().statusCode(200).body(matchesJsonSchemaInClasspath("contract/raml/get-products-productId.schema.json"));
	}

	@Test
	public void putProductForExistingResourceReturningError() {
		given().config(relaxedValidationConfig).body(testService).contentType(ContentType.JSON)
				.when().put(path + V1 + testService.getProductId())
				.then().assertThat().statusCode(HttpStatus.SC_BAD_REQUEST);
	}

	@Test
	public void postProductSuccess() {
		final String mockedPostcode = "MOCKED";
		testService.setDepartment("MOCKED");
		given().config(relaxedValidationConfig).body(testService).contentType(ContentType.JSON)
				.when().post(path + V1 + testService.getProductId())
				.then().assertThat().statusCode(HttpStatus.SC_OK);

		final String postcodeFromDb = productRepository.findByProductId(testService.getProductId()).getDepartment();
		assertEquals("The new value given in the post body is not updated in the database", mockedPostcode, postcodeFromDb);
	}

	@Test
	public void deleteProductSuccess() {
		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
				.when().delete(path + V1 + testService.getProductId())
				.then().assertThat().statusCode(HttpStatus.SC_OK);

		newlyCreatedProducts.remove(testService);
	}

	@Test
	public void deleteProductResourceDoesNotExists() {
		final String nonExistingResourceId = "9966775533";
		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
				.when().delete(path + V1 + nonExistingResourceId)
				.then().assertThat().statusCode(HttpStatus.SC_BAD_REQUEST);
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