package com.marksandspencer.product.controller;

import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.service.impl.ProductServiceImpl;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.http.MediaType;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static io.restassured.module.mockmvc.matcher.RestAssuredMockMvcMatchers.matchesXsdInClasspath;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class ProductControllerTest {

	private static final String PRODUCT_PATH = "/api/products/v1/";

	private final String articleNo = "1234";

	private final String descriptionRegex = "ous";

	private final String codeRegex = "234";

	@Test
	public void shouldGetProductListingForJson() {
		final ProductServiceImpl productService = mock(ProductServiceImpl.class);
		when(productService.getProductsListings()).thenReturn(ProductFactory.getProductList());

		given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(new ProductController(productService))
				.when().get(PRODUCT_PATH + "listing").then().statusCode(200).assertThat().body(matchesJsonSchemaInClasspath("contract/raml/get-products-schema.json"));
	}

	@Test
	public void shouldGetProductListingForXml() {
		final ProductServiceImpl productService = mock(ProductServiceImpl.class);
		when(productService.getProductsListings()).thenReturn(ProductFactory.getProductList());

		given().accept(MediaType.APPLICATION_XML_VALUE).standaloneSetup(new ProductController(productService))
                .when().get(PRODUCT_PATH + "listing").then().statusCode(200).assertThat().body(matchesXsdInClasspath("contract/raml/get-products-schema.xsd"));
	}

	@Test
	public void shouldGetProductByNameForJson() {
		final ProductServiceImpl productService = mock(ProductServiceImpl.class);
		when(productService.getProductByArticleNo(articleNo)).thenReturn(ProductFactory.getProduct());

		given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(new ProductController(productService))
                .when().get(PRODUCT_PATH + articleNo).then().statusCode(200).assertThat()
                .body(matchesJsonSchemaInClasspath("contract/raml/get-products-productId.schema.json"));
	}

	@Test
	public void shouldFindProductByDescriptionAndCodeRegexForJson() {
		final ProductServiceImpl productService = mock(ProductServiceImpl.class);
		when(productService.searchProducts(descriptionRegex, codeRegex)).thenReturn(ProductFactory.getProductList());

		given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(new ProductController(productService))
				.when().get(PRODUCT_PATH + "search?productDescription=" + descriptionRegex + "&productCode=" + codeRegex).then().statusCode(200).assertThat()
				.body(matchesJsonSchemaInClasspath("contract/raml/get-products-schema.json"));
		verify(productService, times(1)).searchProducts(descriptionRegex, codeRegex);
	}

	@Test
	public void shouldFindProductByDescriptionAndCodeRegexForXml() {
		final ProductServiceImpl productService = mock(ProductServiceImpl.class);
		when(productService.searchProducts(descriptionRegex, codeRegex)).thenReturn(ProductFactory.getProductList());

		given().accept(MediaType.APPLICATION_XML_VALUE).standaloneSetup(new ProductController(productService))
				.when().get(PRODUCT_PATH + "search?productDescription=" + descriptionRegex + "&productCode=" + codeRegex).then().statusCode(200).assertThat()
				.body(matchesXsdInClasspath("contract/raml/get-products-schema.xsd"));
		verify(productService, times(1)).searchProducts(descriptionRegex, codeRegex);
	}


	@Test
	public void shouldGetProductByNameForXml() {
		final ProductServiceImpl productService = mock(ProductServiceImpl.class);
		when(productService.getProductByArticleNo(articleNo)).thenReturn(ProductFactory.getProduct());

		given().accept(MediaType.APPLICATION_XML_VALUE).standaloneSetup(new ProductController(productService))
                .when().get(PRODUCT_PATH + articleNo).then().statusCode(200).assertThat()
                .body(matchesXsdInClasspath("contract/raml/get-products-productId.schema.xsd"));
	}

	@Ignore
	@Test
	public void shouldGetProductArticleNo() {
		final ProductServiceImpl productService = mock(ProductServiceImpl.class);
		when(productService.getArticleNoByUoM("123", "05")).thenReturn("product-no-123");

        given().accept(MediaType.APPLICATION_XML_VALUE).standaloneSetup(new ProductController(productService))
                .when().get(PRODUCT_PATH + "details").then().statusCode(200).assertThat().body(matchesXsdInClasspath("contract/raml/get-products-schema.xsd"));

	}
}
