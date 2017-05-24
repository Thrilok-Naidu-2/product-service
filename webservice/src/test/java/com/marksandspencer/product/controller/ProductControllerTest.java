package com.marksandspencer.product.controller;


import com.marksandspencer.product.exception.NoProductFoundException;
import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.service.impl.ProductServiceImpl;
import io.restassured.http.ContentType;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.apache.http.HttpStatus;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.picocontainer.annotations.Inject;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static io.restassured.module.mockmvc.matcher.RestAssuredMockMvcMatchers.matchesXsdInClasspath;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


public class ProductControllerTest {

	private static final String PRODUCT_PATH = "/api/products/v1/";

	private static final String getProductPath = "id/";

	private final String productId = "1234";

    private static final String active = "Active";

    private static final String barcode = "999999";

	private final String descriptionRegex = "ous";

	private final String codeRegex = "234";

	private RestAssuredMockMvc mockMvc;

	@InjectMocks
	private ProductController productController;

	@Inject
	private PageableHandlerMethodArgumentResolver pageableArgumentResolver;

	@Test
	public void shouldGetProductListingForJson() throws Exception {
		final ProductServiceImpl productService = mock(ProductServiceImpl.class);
		when(productService.getProductsListings(any())).thenReturn(ProductFactory.getProductList());
		given().accept(MediaType.APPLICATION_JSON_VALUE)
				.standaloneSetup(MockMvcBuilders.standaloneSetup(new ProductController(productService)).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()))
				.when().get(PRODUCT_PATH + "listing" + "?page=0&size=2")
				.then().statusCode(HttpStatus.SC_OK)
				.assertThat().body(matchesJsonSchemaInClasspath("contract/raml/responses/get-products-listings-paging-200.schema.json"));
		verify(productService, times(1)).getProductsListings(any());
	}

	@Test
	public void shouldGetProductByProductIdForJson() {
		final ProductServiceImpl productService = mock(ProductServiceImpl.class);
		when(productService.getProductByProductId(productId)).thenReturn(ProductFactory.getProduct());

		given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(new ProductController(productService))
                .when().get(PRODUCT_PATH + getProductPath + productId).then().statusCode(HttpStatus.SC_OK).assertThat()
                .body(matchesJsonSchemaInClasspath("contract/raml/responses/get-product-200.schema.json"));
	}

    @Test
    public void shouldGetProductByProductIdForXml() {
        final ProductServiceImpl productService = mock(ProductServiceImpl.class);
        when(productService.getProductByProductId(productId)).thenReturn(ProductFactory.getProduct());

        given().accept(MediaType.APPLICATION_XML_VALUE).standaloneSetup(new ProductController(productService))
                .when().get(PRODUCT_PATH + getProductPath + productId).then().statusCode(HttpStatus.SC_OK).assertThat()
                .body(matchesXsdInClasspath("contract/raml/responses/get-product-200.schema.xsd"));
    }

    @Test
	public void shouldGet404ForUnavailableProductByProductId() {
		final ProductServiceImpl productService = mock(ProductServiceImpl.class);
		when(productService.getProductByProductId(productId)).thenThrow(new NoProductFoundException("No product with product ID " + productId + " found."));

		given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(new ProductController(productService))
				.when().get(PRODUCT_PATH + getProductPath + productId).then().statusCode(HttpStatus.SC_NOT_FOUND).assertThat()
				.body(matchesJsonSchemaInClasspath("contract/raml/common/common-error-response.schema.json"));
	}

	@Test
	public void shouldFindProductByDescriptionAndCodeRegexForJson() {
		final ProductServiceImpl productService = mock(ProductServiceImpl.class);
		final PageRequest pageRequest = new PageRequest(0, 2);
		when(productService.searchProducts(any(), any(), any())).thenReturn(ProductFactory.getProductList());

		given().accept(MediaType.APPLICATION_JSON_VALUE)
				.standaloneSetup(MockMvcBuilders.standaloneSetup(new ProductController(productService)).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()))
				.when().get(PRODUCT_PATH + "search?productDescription=" + descriptionRegex + "&productId=" + codeRegex + "&page=0&size=2")
				.then().statusCode(HttpStatus.SC_OK)
				.assertThat().body(matchesJsonSchemaInClasspath("contract/raml/responses/get-products-listings-paging-200.schema.json"));
		verify(productService, times(1)).searchProducts(descriptionRegex, codeRegex, pageRequest);
	}


	@Test
	public void shouldGetProductByBarcodeAndStatusForJson() {
		final ProductServiceImpl productService = mock(ProductServiceImpl.class);
		when(productService.getProductByBarcodeAndStatus(barcode, active)).thenReturn(ProductFactory.getProduct());

        given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(new ProductController(productService))
                .when().get(PRODUCT_PATH + "details?barcode=999999&status=Active").then().statusCode(HttpStatus.SC_OK)
                .assertThat().body(matchesJsonSchemaInClasspath("contract/raml/responses/get-product-200.schema.json"));
	}


    @Test
    public void shouldGetProductByBarcodeAndStatusForXml() {
        final ProductServiceImpl productService = mock(ProductServiceImpl.class);
        when(productService.getProductByBarcodeAndStatus(barcode, active)).thenReturn(ProductFactory.getProduct());

        given().accept(MediaType.APPLICATION_XML_VALUE).standaloneSetup(new ProductController(productService))
                .when().get(PRODUCT_PATH + "details?barcode=999999&status=Active").then().statusCode(HttpStatus.SC_OK)
                .assertThat().body(matchesXsdInClasspath("contract/raml/responses/get-product-200.schema.xsd"));
    }

	@Test
	public void shouldGetProductsByPostProductIdsForJson() {
		final ProductServiceImpl productService = mock(ProductServiceImpl.class);
		when(productService.getProductByProductId(Arrays.asList(new String[] {"1234", "5678"}))).thenReturn(ProductFactory.getProductsList());

		given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(new ProductController(productService))
				.contentType(ContentType.JSON).body("{ \"productId\": [\"1234\", \"5678\"]}")
				.when().post(PRODUCT_PATH + "details").then().statusCode(HttpStatus.SC_OK)
				.assertThat().body(matchesJsonSchemaInClasspath("contract/raml/responses/get-products-200.schema.json"));
	}

	@Test
	public void shouldGetProductsByPostProductIdsForXml() {
		final ProductServiceImpl productService = mock(ProductServiceImpl.class);
		when(productService.getProductByProductId(Arrays.asList(new String[] {"1234", "5678"}))).thenReturn(ProductFactory.getProductsList());

		given().accept(MediaType.APPLICATION_XML_VALUE).standaloneSetup(new ProductController(productService))
				.contentType(ContentType.XML).body("<?xml version=\"1.0\" encoding=\"UTF-8\" ?>\n"
				+ "<products>\n"
				+ "    <productId>1234</productId>\n"
				+ "    <productId>5678</productId>\n"
				+ "</products>")
				.when().post(PRODUCT_PATH + "details").then().statusCode(HttpStatus.SC_OK)
				.assertThat().body(matchesXsdInClasspath("contract/raml/responses/get-products-200.schema.xsd"));
	}

}
