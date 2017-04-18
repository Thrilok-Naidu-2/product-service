package com.marksandspencer.product.controller;

import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.service.impl.ProductServiceImpl;
import org.junit.Test;
import org.springframework.http.MediaType;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static io.restassured.module.mockmvc.matcher.RestAssuredMockMvcMatchers.matchesXsdInClasspath;
import static org.mockito.Mockito.mock;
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
}
