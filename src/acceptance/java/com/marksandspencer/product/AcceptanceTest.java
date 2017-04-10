package com.marksandspencer.product;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TextNode;
import com.github.fge.jackson.JsonLoader;
import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.exception.ProductAlreadyExistsException;
import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.service.ProductService;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import org.apache.http.HttpStatus;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.IOException;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * Acceptance test spins up an application server, with mocked out downstream calls, and tests via
 * REST calls. This wil be for checking the data itself is as expected.
 */
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = {"security.basic.enabled = false"})
public class AcceptanceTest {

	private static final String PUT_PRODUCTS_PRODUCTID_200_EXAMPLE_JSON = "put-products-productId-200.example.json";

	private static final String POST_PRODUCTS_PRODUCTID_200_EXAMPLE_JSON = "post-products-productId-200.example.json";

	@LocalServerPort
	private int port;

	private String baseUrl = "http://localhost:";

	private String productServiceUri = "/api/products/v1/";

	@MockBean(name = "productService")
	private ProductService mockProductService;

	private final String mockProductId = "1234";

	private final String mockedProductIdForPut = "11111";

	private final String mockedProductIdForPost = "222222";

	private final String mockedProductIdForDelete = "333333";

	private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());


	@Test
	public void shouldGetProduct() {
		final String path = baseUrl + port + productServiceUri + mockProductId;
		when(mockProductService.getProductById(mockProductId)).thenReturn(ProductFactory.getProduct());

		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
				.get(path).then().statusCode(HttpStatus.SC_OK).body("productId", equalTo(mockProductId));
		verify(mockProductService, times(1)).getProductById(any());
	}

	@Test
	public void putNewProductSuccess() {
		final String path = baseUrl + port + productServiceUri + mockedProductIdForPut;
		final ObjectNode objectNode = (ObjectNode) getJsonObjectFromFile(PUT_PRODUCTS_PRODUCTID_200_EXAMPLE_JSON);
		objectNode.set("productId", new TextNode(mockedProductIdForPut));
		when(mockProductService.existsByProductId(any())).thenReturn(false);

		given().config(relaxedValidationConfig)
				.body(objectNode).contentType(ContentType.JSON).when().put(path)
				.then().statusCode(HttpStatus.SC_CREATED).body("message", containsString("Success"));
	}

	@Test
	public void putNewProductWithNullProductId() {
		final String path = baseUrl + port + productServiceUri + mockedProductIdForPut;
		final ObjectNode objectNode = (ObjectNode) getJsonObjectFromFile(PUT_PRODUCTS_PRODUCTID_200_EXAMPLE_JSON);
		objectNode.putNull("productId");

		given().config(relaxedValidationConfig).body(objectNode).contentType(ContentType.JSON).when().put(path)
				.then().statusCode(HttpStatus.SC_BAD_REQUEST);
	}

	@Test
	public void putNewProductDuplicateResource() {
		final String path = baseUrl + port + productServiceUri + mockedProductIdForPut;
		final ObjectNode objectNode = (ObjectNode) getJsonObjectFromFile(PUT_PRODUCTS_PRODUCTID_200_EXAMPLE_JSON);
		doThrow(new ProductAlreadyExistsException("test message")).when(mockProductService).addProduct(any());

		given().config(relaxedValidationConfig).body(objectNode).contentType(ContentType.JSON).when().put(path)
				.then().statusCode(HttpStatus.SC_BAD_REQUEST);
	}

	@Test
	public void postProductSuccess() {
		final String path =  baseUrl + port + productServiceUri + mockedProductIdForPost;
		final Product mockedProduct = ProductFactory.getProduct();
		mockedProduct.setProductId(mockedProductIdForPost);
		final ObjectNode objectNode = (ObjectNode) getJsonObjectFromFile(POST_PRODUCTS_PRODUCTID_200_EXAMPLE_JSON);
		objectNode.set("productId", new TextNode(mockedProductIdForPost));
		when(mockProductService.existsByProductId(any())).thenReturn(true);
		when(mockProductService.getProductById(mockedProductIdForPost)).thenReturn(mockedProduct);

		given().config(relaxedValidationConfig).body(objectNode).contentType(ContentType.JSON)
				.when().post(path)
				.then().statusCode(HttpStatus.SC_OK).body("message", containsString("Success"));
	}

	@Test
	public void postProductWhenResourceDoesNotExist() {
		final String path =  baseUrl + port + productServiceUri + mockedProductIdForPost;
		final ObjectNode objectNode = (ObjectNode) getJsonObjectFromFile(POST_PRODUCTS_PRODUCTID_200_EXAMPLE_JSON);
		when(mockProductService.existsByProductId(any())).thenReturn(false);
		doThrow(new ProductAlreadyExistsException("test message")).when(mockProductService).updateProduct(any());

		given().config(relaxedValidationConfig).body(objectNode).contentType(ContentType.JSON).when()
				.post(path)
				.then().statusCode(HttpStatus.SC_BAD_REQUEST);
	}

	@Test
	public void deleteProductSuccess() {
		final String path =  baseUrl + port + productServiceUri + mockedProductIdForDelete;
		when(mockProductService.existsByProductId(mockedProductIdForDelete)).thenReturn(true);
		doNothing().when(mockProductService).deleteByProductId(mockedProductIdForDelete);

		given().config(relaxedValidationConfig).contentType(ContentType.JSON).when().delete(path)
				.then().statusCode(HttpStatus.SC_OK).body("message", containsString("success"));
		verify(mockProductService, times(1)).deleteByProductId(mockedProductIdForDelete);
	}

	@Test
	public void deleteProductWhenResourceDoesNotExist() {
		final String path =  baseUrl + port + productServiceUri + mockedProductIdForDelete;

		when(mockProductService.existsByProductId(mockedProductIdForDelete)).thenReturn(false);

		given().config(relaxedValidationConfig).contentType(ContentType.JSON).when().delete(path)
				.then().statusCode(HttpStatus.SC_BAD_REQUEST);
		verify(mockProductService, never()).deleteByProductId(mockedProductIdForDelete);
		verify(mockProductService, times(1)).existsByProductId(any());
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
