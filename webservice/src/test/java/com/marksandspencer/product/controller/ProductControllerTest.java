package com.marksandspencer.product.controller;


import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.service.impl.ProductServiceImpl;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import io.restassured.module.mockmvc.config.RestAssuredMockMvcConfig;
import io.restassured.module.mockmvc.specification.MockMvcRequestSpecification;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.picocontainer.annotations.Inject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.data.web.config.HateoasAwareSpringDataWebConfiguration;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.standaloneSetup;
import static io.restassured.module.mockmvc.matcher.RestAssuredMockMvcMatchers.matchesXsdInClasspath;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;


//@Import(HateoasAwareSpringDataWebConfiguration.class)

public class ProductControllerTest {

	private static final String PRODUCT_PATH = "/api/products/v1/";

	private final String articleNo = "1234";

    private static final String active = "Active";

    private static final String barcode = "999999";

	private final String descriptionRegex = "ous";

	private final String codeRegex = "234";

	@Autowired
	protected PageableHandlerMethodArgumentResolver phmr;


	private RestAssuredMockMvc mockMvc;

	@InjectMocks
	private ProductController productController;

	@Inject
	private PageableHandlerMethodArgumentResolver pageableArgumentResolver;


	@Autowired
	private WebApplicationContext context;

	private MockMvcRequestSpecification given;

	/*@Before
	public void setUp() {
		this.given = given().mockMvc(
				MockMvcBuilders.standaloneSetup(productController).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
				.build());
	}*/

	@Test
	public void shouldGetProductListingForJson() throws Exception{
		final ProductServiceImpl productService = mock(ProductServiceImpl.class);
		when(productService.getProductsListings(any())).thenReturn(ProductFactory.getProductList());
		given().accept(MediaType.APPLICATION_JSON_VALUE)
				.standaloneSetup(MockMvcBuilders.standaloneSetup(new ProductController(productService)).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()))
				.when().get(PRODUCT_PATH + "listing" + "?page=0&size=2")
				.then().statusCode(200)
				.assertThat().body(matchesJsonSchemaInClasspath("contract/raml/get-products-schema.json"));
		verify(productService, times(1)).getProductsListings(any());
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
		PageRequest pr = new PageRequest(0,2);
		when(productService.searchProducts(any(), any(), any())).thenReturn(ProductFactory.getProductList());

		given().accept(MediaType.APPLICATION_JSON_VALUE)
				.standaloneSetup(MockMvcBuilders.standaloneSetup(new ProductController(productService)).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()))
				.when().get(PRODUCT_PATH + "search?productDescription=" + descriptionRegex + "&productCode=" + codeRegex + "&page=0&size=2")
				.then().statusCode(200)
				.assertThat().body(matchesJsonSchemaInClasspath("contract/raml/get-products-200.example.json"));
		verify(productService, times(1)).searchProducts(descriptionRegex, codeRegex, pr);
	}

	/*@Test
	public void shouldFindProductByDescriptionAndCodeRegexForJson() {
		final PageRequest pReq = new PageRequest(0, 7);


		final ProductServiceImpl productService = mock(ProductServiceImpl.class);


		when(productService.searchProducts(descriptionRegex, codeRegex, pReq)).thenReturn(ProductFactory.getProductList());

		given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(mockMvc)
				.when().get(PRODUCT_PATH + "search?productDescription=" + descriptionRegex + "&productCode=" + codeRegex + "&page=0&size=7").then().statusCode(200).assertThat()
				.body(matchesJsonSchemaInClasspath("contract/raml/get-products-schema.json"));
		verify(productService, times(1)).searchProducts(descriptionRegex, codeRegex, pReq);
	}*/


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


}
