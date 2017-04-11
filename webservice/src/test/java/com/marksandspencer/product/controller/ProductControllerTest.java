package com.marksandspencer.product.controller;

import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.exception.ProductAlreadyExistsException;
import com.marksandspencer.product.exception.NoProductFoundException;
import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.service.impl.ProductServiceImpl;
import io.restassured.http.ContentType;
import org.apache.http.HttpStatus;
import org.junit.Test;
import org.springframework.http.MediaType;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static io.restassured.module.mockmvc.matcher.RestAssuredMockMvcMatchers.matchesXsdInClasspath;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class ProductControllerTest {

	private static final String PRODUCT_PATH = "/api/products/v1/";

	private final String mockedProductId = "1234";

	@Test
	public void shouldGetRegistryListingForJson() {
		final ProductServiceImpl productService = mock(ProductServiceImpl.class);
		when(productService.getProductsListings()).thenReturn(ProductFactory.getProductList());

		given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(new ProductController(productService))
				.when().get(PRODUCT_PATH + "listing").then().statusCode(200).assertThat().body(matchesJsonSchemaInClasspath("contract/raml/get-products-schema.json"));
	}

	@Test
	public void shouldGetRegistryListingForXml() {
		final ProductServiceImpl productService = mock(ProductServiceImpl.class);
		when(productService.getProductsListings()).thenReturn(ProductFactory.getProductList());

		given().accept(MediaType.APPLICATION_XML_VALUE).standaloneSetup(new ProductController(productService))
                .when().get(PRODUCT_PATH + "listing").then().statusCode(200).assertThat().body(matchesXsdInClasspath("contract/raml/get-products-schema.xsd"));
	}

	@Test
	public void shouldGetServiceByNameForJson() {
		final ProductServiceImpl productService = mock(ProductServiceImpl.class);
		when(productService.getProductById(mockedProductId)).thenReturn(ProductFactory.getProduct());

		given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(new ProductController(productService))
                .when().get(PRODUCT_PATH + mockedProductId).then().statusCode(200).assertThat()
                .body(matchesJsonSchemaInClasspath("contract/raml/get-products-productId.schema.json"));
	}

	@Test
	public void shouldGetServiceByNameForXml() {
		final ProductServiceImpl productService = mock(ProductServiceImpl.class);
		when(productService.getProductById(mockedProductId)).thenReturn(ProductFactory.getProduct());

		given().accept(MediaType.APPLICATION_XML_VALUE).standaloneSetup(new ProductController(productService))
                .when().get(PRODUCT_PATH + mockedProductId).then().statusCode(200).assertThat()
                .body(matchesXsdInClasspath("contract/raml/get-products-productId.schema.xsd"));
	}

	@Test
	public void shouldPutService() {
		final ProductServiceImpl productService = mock(ProductServiceImpl.class);
		final Product product = ProductFactory.getProduct();
		product.setProductId(mockedProductId);
		when(productService.existsByProductId(any())).thenReturn(false);

		given().standaloneSetup(new ProductController(productService)).contentType(ContentType.JSON)
                .body(product)
				.when().put(PRODUCT_PATH + mockedProductId)
				.then().statusCode(201);
				//.assertThat().message?
		verify(productService, times(1)).addProduct(any());
	}

	@Test
	public void putServiceForExistingResourceShouldFail() {
		final ProductServiceImpl productService = mock(ProductServiceImpl.class);
		final Product product = ProductFactory.getProduct();
		product.setProductId(mockedProductId);
		doThrow(new ProductAlreadyExistsException("test message")).when(productService).addProduct(any());

		given().standaloneSetup(new ProductController(productService)).contentType(ContentType.JSON)
                .body(product)
				.when().put(PRODUCT_PATH + mockedProductId)
				.then().statusCode(HttpStatus.SC_BAD_REQUEST);
		verify(productService, times(1)).addProduct(any());
	}

	@Test
	public void putServiceForRequestWithNullIdShouldFail() {
		final ProductServiceImpl productService = mock(ProductServiceImpl.class);
		final Product product = ProductFactory.getProduct();
		product.setProductId(null);
		//when(productService.existsByProductId(any())).thenReturn(false);

		given().standaloneSetup(new ProductController(productService)).contentType(ContentType.JSON)
                .body(product)
				.when().put(PRODUCT_PATH + mockedProductId)
				.then().statusCode(HttpStatus.SC_BAD_REQUEST);

		//verify(productService, never()).addProduct(any());
	}

	@Test
	public void shouldPostService() {
		final ProductServiceImpl mockProductService = mock(ProductServiceImpl.class);
		final Product product = ProductFactory.getProduct();
		product.setProductId(mockedProductId);
		when(mockProductService.existsByProductId(mockedProductId)).thenReturn(true);
		when(mockProductService.getProductById(mockedProductId)).thenReturn(product);

		given().standaloneSetup(new ProductController(mockProductService)).contentType(ContentType.JSON)
                .body(product)
				.when().post(PRODUCT_PATH + mockedProductId)
				.then().statusCode(HttpStatus.SC_OK);
		verify(mockProductService, times(1)).updateProduct(any());
	}

	@Test
	public void postServiceShouldFail() {
		final ProductServiceImpl mockProductService = mock(ProductServiceImpl.class);
		final Product product = ProductFactory.getProduct();
		product.setProductId(mockedProductId);
		doThrow(new NoProductFoundException("test message")).when(mockProductService).updateProduct(any());

		given().standaloneSetup(new ProductController(mockProductService)).contentType(ContentType.JSON)
                .body(product)
				.when().post(PRODUCT_PATH + mockedProductId)
				.then().statusCode(HttpStatus.SC_BAD_REQUEST);
		verify(mockProductService, times(1)).updateProduct(any());
	}

	@Test
	public void shouldDeleteService() {
		final ProductServiceImpl mockProductService = mock(ProductServiceImpl.class);
		final Product product = ProductFactory.getProduct();
		product.setProductId(mockedProductId);
		when(mockProductService.existsByProductId(mockedProductId)).thenReturn(true);
		doNothing().when(mockProductService).deleteByProductId(any());

		given().standaloneSetup(new ProductController(mockProductService)).contentType(ContentType.JSON)
                .body(product)
				.when().delete(PRODUCT_PATH + mockedProductId)
				.then().statusCode(HttpStatus.SC_OK);
		verify(mockProductService, times(1)).deleteByProductId(any());
	}

	@Test
	public void deleteServiceForNonExistingResourceShouldFail() {
		final ProductServiceImpl mockProductService = mock(ProductServiceImpl.class);
		final Product product = ProductFactory.getProduct();
		product.setProductId(mockedProductId);
		when(mockProductService.existsByProductId(mockedProductId)).thenReturn(false);
		doNothing().when(mockProductService).deleteByProductId(any());

		given().standaloneSetup(new ProductController(mockProductService)).contentType(ContentType.JSON)
                .body(product)
				.when().delete(PRODUCT_PATH + mockedProductId)
				.then().statusCode(HttpStatus.SC_BAD_REQUEST);
		verify(mockProductService, never()).deleteByProductId(any());
	}

}
