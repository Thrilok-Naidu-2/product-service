package com.marksandspencer.product.controller;

import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.service.impl.ProductServiceImpl;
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

	private final String productId = "1234";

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
                .assertThat().body(matchesJsonSchemaInClasspath("contract/raml/get-products-200.schema.json"));
	}

	@Test
	public void shouldGetProductListingForXml() {
		final ProductServiceImpl productService = mock(ProductServiceImpl.class);
		when(productService.getProductsListings()).thenReturn(ProductFactory.getProductList());

		given().accept(MediaType.APPLICATION_XML_VALUE).standaloneSetup(new ProductController(productService))
                .when().get(PRODUCT_PATH + "listing").then().statusCode(200)
                .assertThat().body(matchesXsdInClasspath("contract/raml/get-products-200.schema.xsd"));
	}

	@Test
	public void shouldGetProductByProductIdForJson() {
		final ProductServiceImpl productService = mock(ProductServiceImpl.class);
		when(productService.getProductByProductId(productId)).thenReturn(ProductFactory.getProduct());

		given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(new ProductController(productService))
                .when().get(PRODUCT_PATH + productId).then().statusCode(200).assertThat()
                .body(matchesJsonSchemaInClasspath("contract/raml/get-products-productId-200.schema.json"));
	}

    @Test
    public void shouldGetProductByProductIdForXml() {
        final ProductServiceImpl productService = mock(ProductServiceImpl.class);
        when(productService.getProductByProductId(productId)).thenReturn(ProductFactory.getProduct());

        given().accept(MediaType.APPLICATION_XML_VALUE).standaloneSetup(new ProductController(productService))
                .when().get(PRODUCT_PATH + productId).then().statusCode(200).assertThat()
                .body(matchesXsdInClasspath("contract/raml/get-products-productId-200.schema.xsd"));
    }

	@Test
	public void shouldFindProductByDescriptionAndCodeRegexForJson() {
		final ProductServiceImpl productService = mock(ProductServiceImpl.class);
		when(productService.searchProducts(descriptionRegex, codeRegex)).thenReturn(ProductFactory.getProductList());

		given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(new ProductController(productService))
				.when().get(PRODUCT_PATH + "search?productDescription=" + descriptionRegex + "&productId=" + codeRegex).then().statusCode(200).assertThat()
				.body(matchesJsonSchemaInClasspath("contract/raml/get-products-200.schema.json"));
		verify(productService, times(1)).searchProducts(descriptionRegex, codeRegex);
	}

	@Test
	public void shouldFindProductByDescriptionAndCodeRegexForXml() {
		final ProductServiceImpl productService = mock(ProductServiceImpl.class);
		when(productService.searchProducts(descriptionRegex, codeRegex)).thenReturn(ProductFactory.getProductList());

		given().accept(MediaType.APPLICATION_XML_VALUE).standaloneSetup(new ProductController(productService))
				.when().get(PRODUCT_PATH + "search?productDescription=" + descriptionRegex + "&productId=" + codeRegex).then().statusCode(200).assertThat()
				.body(matchesXsdInClasspath("contract/raml/get-products-200.schema.xsd"));
		verify(productService, times(1)).searchProducts(descriptionRegex, codeRegex);
	}

	@Test
	public void shouldGetProductByBarcodeAndStatusForJson() {
		final ProductServiceImpl productService = mock(ProductServiceImpl.class);
		when(productService.getProductByBarcodeAndStatus(barcode, active)).thenReturn(ProductFactory.getProduct());

        given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(new ProductController(productService))
                .when().get(PRODUCT_PATH + "details?barcode=999999&status=Active").then().statusCode(200)
                .assertThat().body(matchesJsonSchemaInClasspath("contract/raml/get-products-productId-200.schema.json"));
	}

    @Test
    public void shouldGetProductByBarcodeAndStatusForXml() {
        final ProductServiceImpl productService = mock(ProductServiceImpl.class);
        when(productService.getProductByBarcodeAndStatus(barcode, active)).thenReturn(ProductFactory.getProduct());

        given().accept(MediaType.APPLICATION_XML_VALUE).standaloneSetup(new ProductController(productService))
                .when().get(PRODUCT_PATH + "details?barcode=999999&status=Active").then().statusCode(200)
                .assertThat().body(matchesXsdInClasspath("contract/raml/get-products-productId-200.schema.xsd"));
    }
}
