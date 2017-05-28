package com.marksandspencer.product.controller;


import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductListing;
import com.marksandspencer.product.exception.NoProductFoundException;
import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.service.ProductService;
import com.marksandspencer.product.service.impl.ProductServiceImpl;
import io.restassured.http.ContentType;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.Before;
import org.junit.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;
import java.util.Collections;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static io.restassured.module.mockmvc.matcher.RestAssuredMockMvcMatchers.matchesXsdInClasspath;
import static org.apache.http.HttpStatus.SC_NOT_FOUND;
import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.Matchers.equalTo;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyList;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Matchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;


public class ProductControllerTest {

	private static final String BARCODE_1 = "1234";

	private static final String PRODUCT_ID = BARCODE_1;

	private static final String PRODUCT_SERVICE_PATH = "/api/products/v1/";

	private static final String LISTING_PATH = PRODUCT_SERVICE_PATH + "listing";

	private static final String SINGLE_RESOURCE_PATH = PRODUCT_SERVICE_PATH + "id/" + PRODUCT_ID;

	private static final String SEARCH_PATH = PRODUCT_SERVICE_PATH + "search";

	private static final String DETAILS_PATH = PRODUCT_SERVICE_PATH + "details";

	private static final String DETAILS_ITEMID_PATH = DETAILS_PATH + "/item";

	private static final String BARCODES_PATH = DETAILS_PATH + "/barcodes";

	private static final String PARAMETER_PAGE_NO = "page";

	private static final String PARAMETER_PAGE_SIZE = "size";

	private static final String PARAMETER_PRODUCT_DESCRIPTION = "productDescription";

	private static final String PARAMETER_PRODUCT_ID = "productId";

	private static final String PARAMETER_BARCODE = "barcode";

	private static final String PARAMETER_STROKE = "stroke";

	private static final String PARAMETER_STROKENUMBER = "strokeNumber";

	private static final String PARAMETER_COLOUR_CODE = "colourCode";

	private static final String PARAMETER_STATUS = "status";

	private static final String BARCODE = "999999";

	private static final String STATUS = "Active";

	private static final String STROKE = "1145";

	private static final String COLOUR_CODE = "Y0";

	private static final String PRODUCT_ID_REGEX = "dummyRegex1";

	private static final String DESCRIPTION_REGEX = "dummyRegex2";

	private static final String BARCODE_REGEX = "dummyRegex3";

	private static final String STROKE_REGEX = "dummyRegex4";

	private static final String COLOUR_CODE_REGEX = "dummyRegex5";

	private static final String CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON = "contract/raml/responses/get-products-200.schema.json";

	private static final String CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_XSD = "contract/raml/responses/get-products-200.schema.xsd";

	private static final String BARCODE_2 = "5678";

	private final Product defaultProduct = ProductFactory.getProduct();

	private final PageImpl<ProductListing> defaultProductList = ProductFactory.getProductList();

	private final ProductService productService = mock(ProductServiceImpl.class);

	@Before
	public void setup() {
		final MockMvcBuilder mocMvcBuilder = MockMvcBuilders.standaloneSetup(new ProductController(productService)).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver());
		RestAssuredMockMvc.standaloneSetup(mocMvcBuilder);
	}

	@Test
	public void shouldGetProductListingForJson() throws Exception {
		final int pageNo = 0;
		final int pageSize = 2;

		when(productService.getProductsListings(any(Pageable.class))).thenReturn(defaultProductList);

		given()
				.accept(APPLICATION_JSON_VALUE)
				.queryParam(PARAMETER_PAGE_NO, pageNo)
				.queryParam(PARAMETER_PAGE_SIZE, pageSize)
		.when()
				.get(LISTING_PATH)
		.then()
				.statusCode(SC_OK)
				.body(matchesJsonSchemaInClasspath("contract/raml/responses/get-products-listings-paging-200.schema.json"));

		verify(productService, times(1)).getProductsListings(any(Pageable.class));
	}

	@Test
	public void shouldGetProductByProductIdForJson() {
		when(productService.getProductByProductId(PRODUCT_ID)).thenReturn(defaultProduct);

		given()
				.accept(APPLICATION_JSON_VALUE)
		.when()
				.get(SINGLE_RESOURCE_PATH)
		.then()
				.statusCode(SC_OK)
				.body(matchesJsonSchemaInClasspath("contract/raml/responses/get-product-200.schema.json"));
	}

    @Test
    public void shouldGetProductByProductIdForXml() {
        when(productService.getProductByProductId(PRODUCT_ID)).thenReturn(defaultProduct);

        given()
				.accept(MediaType.APPLICATION_XML_VALUE)
		.when()
				.get(SINGLE_RESOURCE_PATH)
		.then()
				.statusCode(SC_OK)
				.body(matchesXsdInClasspath("contract/raml/responses/get-product-200.schema.xsd"));
    }

    @Test
	public void shouldGet404ForUnavailableProductByProductId() {
		when(productService.getProductByProductId(PRODUCT_ID)).thenThrow(new NoProductFoundException("No product with product ID " + PRODUCT_ID + " found."));

		given()
				.accept(MediaType.APPLICATION_JSON_VALUE)
		.when()
				.get(SINGLE_RESOURCE_PATH)
		.then()
				.statusCode(SC_NOT_FOUND)
				.body(matchesJsonSchemaInClasspath("contract/raml/common/common-error-response.schema.json"));
	}

	@Test
	public void shouldGetPaginatedProductListWhenSearchByParamValueRegex() {
		final int pageNo = 0;
		final int pageSize = 2;
		final int totalElements = 10;
		final PageRequest pageRequest = new PageRequest(pageNo, pageSize);
		final PageImpl<ProductListing> productList = new PageImpl<>(defaultProductList.getContent(), pageRequest, totalElements);

		when(productService.searchProductsByParamValueRegex(eq(PRODUCT_ID_REGEX), eq(DESCRIPTION_REGEX), eq(BARCODE_REGEX), eq(STROKE_REGEX), eq(COLOUR_CODE_REGEX), eq(pageRequest))).thenReturn(productList);

		given()
				.accept(APPLICATION_JSON_VALUE)
				.queryParam(PARAMETER_PRODUCT_ID, PRODUCT_ID_REGEX)
				.queryParam(PARAMETER_PRODUCT_DESCRIPTION, DESCRIPTION_REGEX)
				.queryParam(PARAMETER_BARCODE, BARCODE_REGEX)
				.queryParam(PARAMETER_STROKENUMBER, STROKE_REGEX)
				.queryParam(PARAMETER_COLOUR_CODE, COLOUR_CODE_REGEX)
				.queryParam(PARAMETER_PAGE_NO, pageNo)
				.queryParam(PARAMETER_PAGE_SIZE, pageSize)
		.when()
				.get(SEARCH_PATH)
		.then()
				.statusCode(SC_OK)
				.body(matchesJsonSchemaInClasspath("contract/raml/responses/get-products-listings-paging-200.schema.json"))
				.body("products.listing.content.size()", equalTo(productList.getContent().size()))
				.body("products.listing.size",  equalTo(pageSize))
				.body("products.listing.number",  equalTo(pageNo))
				.body("products.listing.totalElements",  equalTo(totalElements));
	}

	@Test
	public void shouldGetEmptyProductListWhenSearchFoundNoProduct() {
		final Page<ProductListing> noProductResult = new PageImpl<>(Collections.emptyList());
		when(productService.searchProductsByParamValueRegex(eq(PRODUCT_ID_REGEX), eq(DESCRIPTION_REGEX), eq(BARCODE_REGEX), eq(STROKE_REGEX), eq(COLOUR_CODE_REGEX), any(Pageable.class))).thenReturn(noProductResult);

		given()
				.accept(APPLICATION_JSON_VALUE)
				.queryParam(PARAMETER_PRODUCT_ID, PRODUCT_ID_REGEX)
				.queryParam(PARAMETER_PRODUCT_DESCRIPTION, DESCRIPTION_REGEX)
				.queryParam(PARAMETER_BARCODE, BARCODE_REGEX)
				.queryParam(PARAMETER_STROKENUMBER, STROKE_REGEX)
				.queryParam(PARAMETER_COLOUR_CODE, COLOUR_CODE_REGEX)
		.when()
				.get(SEARCH_PATH)
		.then()
				.statusCode(SC_OK)
				.body(matchesJsonSchemaInClasspath("contract/raml/responses/get-products-listings-paging-200.schema.json"))
				.body("products.listing.content.size()", equalTo(0));
	}

	@Test
	public void searchShouldHandleOptionalParamRegex() {
		when(productService.searchProductsByParamValueRegex(isNull(String.class), isNull(String.class), isNull(String.class), isNull(String.class), isNull(String.class), any(Pageable.class))).thenReturn(defaultProductList);

		given()
				.accept(APPLICATION_JSON_VALUE)
		.when()
				.get(SEARCH_PATH)
		.then()
				.statusCode(SC_OK)
				.body(matchesJsonSchemaInClasspath("contract/raml/responses/get-products-listings-paging-200.schema.json"))
				.body("products.listing.content.size()", equalTo(defaultProductList.getContent().size()));
	}

	@Test
	public void shouldGetProductByBarcodeAndStatusForJson() {
		when(productService.getProductByBarcodeAndStatus(BARCODE, STATUS)).thenReturn(defaultProduct);

		given()
				.accept(MediaType.APPLICATION_JSON_VALUE)
				.queryParam(PARAMETER_BARCODE, BARCODE)
				.queryParam(PARAMETER_STATUS, STATUS)
		.when()
				.get(DETAILS_PATH)
		.then()
				.statusCode(SC_OK)
				.body(matchesJsonSchemaInClasspath("contract/raml/responses/get-product-200.schema.json"));
	}

    @Test
    public void shouldGetProductByBarcodeAndStatusForXml() {
	    when(productService.getProductByBarcodeAndStatus(BARCODE, STATUS)).thenReturn(defaultProduct);

	    given()
			    .accept(MediaType.APPLICATION_XML_VALUE)
			    .queryParam(PARAMETER_BARCODE, BARCODE)
			    .queryParam(PARAMETER_STATUS, STATUS)
			    .when()
			    .get(DETAILS_PATH)
			    .then()
			    .statusCode(SC_OK)
			    .body(matchesXsdInClasspath("contract/raml/responses/get-product-200.schema.xsd"));
    }

	@Test
	public void shouldGet404ForUnavailableProductByBarcodeAndStatus() {
		when(productService.getProductByBarcodeAndStatus(BARCODE, STATUS)).thenThrow(new NoProductFoundException("No product with barcode " + BARCODE + " and " + STATUS + " found."));

		given()
				.accept(MediaType.APPLICATION_JSON_VALUE)
				.queryParam(PARAMETER_BARCODE, BARCODE)
				.queryParam(PARAMETER_STATUS, STATUS)
		.when()
				.get(DETAILS_PATH)
		.then()
				.statusCode(SC_NOT_FOUND)
				.body(matchesJsonSchemaInClasspath("contract/raml/common/common-error-response.schema.json"));
	}

	public void shouldGetProductsByPostProductIdsForJson() {
		when(productService.getProductByAttribute("productId", Arrays.asList(new String[] {BARCODE_1, BARCODE_2}))).thenReturn(ProductFactory.getProductsList());

		given().accept(MediaType.APPLICATION_JSON_VALUE)
				.contentType(ContentType.JSON).body("{ \"productId\": [\"1234\", \"5678\"]}")
				.when().post(DETAILS_PATH).then().statusCode(SC_OK)
				.assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON));
	}

	@Test
	public void shouldGetProductsByPostProductIdsForXml() {
		when(productService.getProductByAttribute("productId", Arrays.asList(new String[] {BARCODE_1, BARCODE_2}))).thenReturn(ProductFactory.getProductsList());

		given().accept(MediaType.APPLICATION_XML_VALUE)
				.contentType(ContentType.XML).body("<products>\n"
				+ "    <productId>1234</productId>\n"
				+ "    <productId>5678</productId>\n"
				+ "</products>")
				.when().post(DETAILS_PATH).then().statusCode(SC_OK)
				.assertThat().body(matchesXsdInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_XSD));
	}

	@Test
	public void shouldGetProductsByPostBarcodesForJson() {
		when(productService.getProductsByBarcodesFilterStrokeColourCode(Arrays.asList(BARCODE_1, BARCODE_2), "", "")).thenReturn(ProductFactory.getProductsList());

		given().accept(MediaType.APPLICATION_JSON_VALUE)
				.contentType(ContentType.JSON).body("{ \"barcodes\": [\"1234\", \"5678\"]}")
				.when().post(BARCODES_PATH).then().statusCode(SC_OK)
				.assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON));
	}

	@Test
	public void shouldGetProductsByPostBarcodesForXml() {
		when(productService.getProductsByBarcodesFilterStrokeColourCode(Arrays.asList(BARCODE_1, BARCODE_2), "", "")).thenReturn(ProductFactory.getProductsList());

		given().accept(MediaType.APPLICATION_XML_VALUE)
				.contentType(ContentType.XML).body("<barcodes>\n"
				+ "    <barcode>1234</barcode>\n"
				+ "    <barcode>5678</barcode>\n"
				+ "</barcodes>")
				.when().post(BARCODES_PATH).then().statusCode(SC_OK)
				.assertThat().body(matchesXsdInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_XSD));
	}

	@Test
	public void shouldGetProductsByPostItemIdsForJson() {
		when(productService.getProductListingByAttribute(any(Pageable.class), anyString(), anyList())).thenReturn(defaultProductList);

		given()
				.accept(MediaType.APPLICATION_JSON_VALUE)
				.contentType(ContentType.JSON)
				.body("{ \"itemId\": [\"G8-T0441V\", \"G8-T1440V\"]}")
		.when()
				.post(DETAILS_ITEMID_PATH)
		.then()
				.statusCode(SC_OK)
				.body(matchesJsonSchemaInClasspath("contract/raml/responses/get-products-listings-paging-200.schema.json"));
	}

	@Test
	public void shouldGetProductsByPostItemIdsForXml() {
		when(productService.getProductListingByAttribute(any(Pageable.class), anyString(), anyList())).thenReturn(defaultProductList);

		given()
				.accept(MediaType.APPLICATION_JSON_VALUE)
				.contentType(ContentType.XML)
				.body("<?xml version=\"1.0\" encoding=\"UTF-8\" ?>\n"
						+ "<products>\n"
						+ "    <itemId>1234</itemId>\n"
						+ "    <itemId>5678</itemId>\n"
						+ "</products>")
		.when()
				.post(DETAILS_ITEMID_PATH)
		.then()
				.statusCode(SC_OK)
				.body(matchesJsonSchemaInClasspath("contract/raml/responses/get-products-listings-paging-200.schema.json"));
	}

	@Test
	public void shouldGetProductsByPostItemIdsAndStrokeForJson() {
		when(productService.getProductListingByAttributeWithOptionalFilter(any(Pageable.class), anyString(), anyList(), anyString(), anyString())).thenReturn(defaultProductList);

		given()
				.accept(MediaType.APPLICATION_JSON_VALUE)
				.contentType(ContentType.JSON)
				.queryParam(PARAMETER_STROKE, STROKE)
				.body("{ \"itemId\": [\"G8-T0441V\", \"G8-T1440V\"]}")
		.when()
				.post(DETAILS_ITEMID_PATH)
		.then()
				.statusCode(SC_OK)
				.body(matchesJsonSchemaInClasspath("contract/raml/responses/get-products-listings-paging-200.schema.json"));
	}

	@Test
	public void shouldGetProductsByPostItemIdsAndStrokeForXml() {
		when(productService.getProductListingByAttributeWithOptionalFilter(any(Pageable.class), anyString(), anyList(), anyString(), anyString())).thenReturn(defaultProductList);

		given()
				.accept(MediaType.APPLICATION_JSON_VALUE)
				.contentType(ContentType.XML)
				.queryParam(PARAMETER_STROKE, STROKE)
				.body("<?xml version=\"1.0\" encoding=\"UTF-8\" ?>\n"
						+ "<products>\n"
						+ "    <itemId>1234</itemId>\n"
						+ "    <itemId>5678</itemId>\n"
						+ "</products>")
		.when()
				.post(DETAILS_ITEMID_PATH)
		.then()
				.statusCode(SC_OK)
				.body(matchesJsonSchemaInClasspath("contract/raml/responses/get-products-listings-paging-200.schema.json"));
	}

	@Test
	public void shouldGetProductsByPostBarcodesAndStrokeForJson() {
		when(productService.getProductsByBarcodesFilterStrokeColourCode(Arrays.asList(BARCODE_1, BARCODE_2), STROKE, "")).thenReturn(ProductFactory.getProductsList());

		given().accept(MediaType.APPLICATION_JSON_VALUE)
				.contentType(ContentType.JSON).body("{ \"barcodes\": [\"1234\", \"5678\"]}")
				.queryParam(PARAMETER_STROKE, STROKE)
				.when().post(BARCODES_PATH)
				.then().statusCode(SC_OK)
				.assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON));
	}

	@Test
	public void shouldGetProductsByPostBarcodesAndStrokeForXml() {
		when(productService.getProductsByBarcodesFilterStrokeColourCode(Arrays.asList(BARCODE_1, BARCODE_2), STROKE, "")).thenReturn(ProductFactory.getProductsList());

		given().accept(MediaType.APPLICATION_XML_VALUE)
				.contentType(ContentType.XML).body("<barcodes>\n"
						+ "    <barcode>1234</barcode>\n"
						+ "    <barcode>5678</barcode>\n"
						+ "</barcodes>")
				.queryParam(PARAMETER_STROKE, STROKE)
				.when().post(BARCODES_PATH).then().statusCode(SC_OK)
				.assertThat().body(matchesXsdInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_XSD));
	}

	@Test
	public void shouldGetProductsByPostBarcodesAndColourCodeForJson() {
		when(productService.getProductsByBarcodesFilterStrokeColourCode(Arrays.asList(BARCODE_1, BARCODE_2), "", COLOUR_CODE)).thenReturn(ProductFactory.getProductsList());

		given().accept(MediaType.APPLICATION_JSON_VALUE)
				.contentType(ContentType.JSON).body("{ \"barcodes\": [\"1234\", \"5678\"]}")
				.queryParam(PARAMETER_COLOUR_CODE, COLOUR_CODE)
				.when().post(BARCODES_PATH).then().statusCode(SC_OK)
				.assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON));
	}

	@Test
	public void shouldGetProductsByPostBarcodesAndColourCodeForXml() {
		when(productService.getProductsByBarcodesFilterStrokeColourCode(Arrays.asList(BARCODE_1, BARCODE_2), "", COLOUR_CODE)).thenReturn(ProductFactory.getProductsList());

		given().accept(MediaType.APPLICATION_XML_VALUE)
				.contentType(ContentType.XML).body("<barcodes>\n"
				+ "    <barcode>1234</barcode>\n"
				+ "    <barcode>5678</barcode>\n"
				+ "</barcodes>")
				.queryParam(PARAMETER_COLOUR_CODE, COLOUR_CODE)
				.when().post(BARCODES_PATH).then().statusCode(SC_OK)
				.assertThat().body(matchesXsdInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_XSD));
	}

	@Test
	public void shouldGetProductsByPostBarcodesAndStrokeAndColourCodeForJson() {
		when(productService.getProductsByBarcodesFilterStrokeColourCode(Arrays.asList(BARCODE_1, BARCODE_2), STROKE, COLOUR_CODE)).thenReturn(ProductFactory.getProductsList());

		given().accept(MediaType.APPLICATION_JSON_VALUE)
				.contentType(ContentType.JSON).body("{ \"barcodes\": [\"1234\", \"5678\"]}")
				.queryParam(PARAMETER_STROKE, STROKE)
				.queryParam(PARAMETER_COLOUR_CODE, COLOUR_CODE)
				.when().post(BARCODES_PATH).then().statusCode(SC_OK)
				.assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON));
	}

	@Test
	public void shouldGetProductsByPostBarcodesAndStrokeAndColourCodeForXml() {
		when(productService.getProductsByBarcodesFilterStrokeColourCode(Arrays.asList(BARCODE_1, BARCODE_2), STROKE, COLOUR_CODE)).thenReturn(ProductFactory.getProductsList());

		given().accept(MediaType.APPLICATION_XML_VALUE)
				.contentType(ContentType.XML).body("<barcodes>\n"
				+ "    <barcode>1234</barcode>\n"
				+ "    <barcode>5678</barcode>\n"
				+ "</barcodes>")
				.queryParam(PARAMETER_STROKE, STROKE)
				.queryParam(PARAMETER_COLOUR_CODE, COLOUR_CODE)
				.when().post(BARCODES_PATH).then().statusCode(SC_OK)
				.assertThat().body(matchesXsdInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_XSD));
	}

}
