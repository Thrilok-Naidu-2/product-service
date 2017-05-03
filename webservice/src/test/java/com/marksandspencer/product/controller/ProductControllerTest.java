package com.marksandspencer.product.controller;

import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.service.impl.ProductServiceImpl;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.Test;
import org.springframework.http.MediaType;

import java.sql.Array;
import java.util.Arrays;
import java.util.List;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static io.restassured.module.mockmvc.matcher.RestAssuredMockMvcMatchers.matchesXsdInClasspath;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class ProductControllerTest {

	private static final String PRODUCT_PATH = "/api/products/v1/";

	private final String articleNo = "1234";

    private static final String active = "Active";

    private static final String barcode = "999999";

	private final String descriptionRegex = "ous";

	private final String codeRegex = "234";

	@Test
	public void shouldGetProductListingForJson() {
		final ProductServiceImpl productService = mock(ProductServiceImpl.class);
		when(productService.getProductsListings()).thenReturn(ProductFactory.getProductList());

		given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(new ProductController(productService))
				.when().get(PRODUCT_PATH + "listing").then().statusCode(200)
                .assertThat().body(matchesJsonSchemaInClasspath("contract/raml/get-products-schema.json"));
	}

	@Test
	public void shouldGetProductListingForXml() {
		final ProductServiceImpl productService = mock(ProductServiceImpl.class);
		when(productService.getProductsListings()).thenReturn(ProductFactory.getProductList());

		given().accept(MediaType.APPLICATION_XML_VALUE).standaloneSetup(new ProductController(productService))
                .when().get(PRODUCT_PATH + "listing").then().statusCode(200)
                .assertThat().body(matchesXsdInClasspath("contract/raml/get-products-schema.xsd"));
	}

	@Test
	public void shouldGetProductByArticleNoForJson() {
		final ProductServiceImpl productService = mock(ProductServiceImpl.class);
		when(productService.getProductByArticleNo(articleNo)).thenReturn(ProductFactory.getProduct());

		given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(new ProductController(productService))
                .when().get(PRODUCT_PATH + articleNo).then().statusCode(200).assertThat()
                .body(matchesJsonSchemaInClasspath("contract/raml/get-products-productId.schema.json"));
	}

    @Test
    public void shouldGetProductByArticleNoForXml() {
        final ProductServiceImpl productService = mock(ProductServiceImpl.class);
        when(productService.getProductByArticleNo(articleNo)).thenReturn(ProductFactory.getProduct());

        given().accept(MediaType.APPLICATION_XML_VALUE).standaloneSetup(new ProductController(productService))
                .when().get(PRODUCT_PATH + articleNo).then().statusCode(200).assertThat()
                .body(matchesXsdInClasspath("contract/raml/get-products-productId.schema.xsd"));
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
	public void shouldGetProductByBarcodeAndStatusForJson() {
		final ProductServiceImpl productService = mock(ProductServiceImpl.class);
		when(productService.getProductByBarcodeAndStatus(barcode, active)).thenReturn(ProductFactory.getProduct());

        given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(new ProductController(productService))
                .when().get(PRODUCT_PATH + "details?barcode=999999&status=Active").then().statusCode(200)
                .assertThat().body(matchesJsonSchemaInClasspath("contract/raml/get-products-productId.schema.json"));
	}

    @Test
    public void shouldGetProductByBarcodeAndStatusForXml() {
        final ProductServiceImpl productService = mock(ProductServiceImpl.class);
        when(productService.getProductByBarcodeAndStatus(barcode, active)).thenReturn(ProductFactory.getProduct());

        given().accept(MediaType.APPLICATION_XML_VALUE).standaloneSetup(new ProductController(productService))
                .when().get(PRODUCT_PATH + "details?barcode=999999&status=Active").then().statusCode(200)
                .assertThat().body(matchesXsdInClasspath("contract/raml/get-products-productId.schema.xsd"));
    }

    @Test
	public void shouldGetProductByProductIds() {

		final ProductServiceImpl productService = mock(ProductServiceImpl.class);
		when(productService.getProductByArticleNo(Arrays.asList("1234","5678"))).thenReturn(ProductFactory.getProductsList());

		given().accept(MediaType.APPLICATION_XML_VALUE).standaloneSetup(new ProductController(productService)).contentType(ContentType.JSON).body("{\"productId\":[\"1234\",\"5678\"]" + "\n}")
				.when().post(PRODUCT_PATH + "details")
				.then()
				.statusCode(200)
				.assertThat().body(matchesXsdInClasspath("contract/raml/get-products-productIds.schema.xsd"));
	}
}
