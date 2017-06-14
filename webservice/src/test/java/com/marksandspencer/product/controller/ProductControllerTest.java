package com.marksandspencer.product.controller;


import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductListing;
import com.marksandspencer.product.domain.wrappers.response.GroupList;
import com.marksandspencer.product.exception.NoProductFoundException;
import com.marksandspencer.product.exception.ValidationException;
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
import static org.apache.http.HttpStatus.SC_BAD_REQUEST;
import static org.apache.http.HttpStatus.SC_NOT_FOUND;
import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.Matchers.equalTo;
import static org.mockito.Matchers.any;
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

	private static final String DETAILS_HIERARCHY_LEVEL_8_PATH = DETAILS_PATH + "/item";

	private static final String BARCODES_PATH = DETAILS_PATH + "/barcodes";

	private static final String GROUPED_PRODUCT_IDS_PATH = LISTING_PATH + "/items";

	private static final String PARAMETER_PAGE_NO = "page";

	private static final String PARAMETER_PAGE_SIZE = "size";

	private static final String PARAMETER_PRODUCT_DESCRIPTION = "productDescription";

	private static final String PARAMETER_PRODUCT_ID = "productId";

	private static final String PARAMETER_BARCODE = "barcode";

	private static final String PARAMETER_STROKE = "stroke";

	private static final String PARAMETER_STROKENUMBER = "strokeNumber";

	private static final String PARAMETER_COLOUR_CODE = "colourCode";

	private static final String PARAMETER_STATUS = "status";

	private static final String PARAMETER_GROUPING = "grouping";

	private static final String ATTRIBUTE_HIERARCHY_LEVEL_8 = "hierarchyLevel8";

	private static final String ATTRIBUTE_STROKE_NUMBER = "strokeNumber";

	private static final String ATTRIBUTE_PARENT_PRODUCT_ID = "parentProductId";

	private static final String ATTRIBUTE_COLOUR_CODE = "colourCode";

	private static final String ATTRIBUTE_WEIGHT = "weight";

	private static final String BARCODE = "999999";

	private static final String STATUS = "Active";

	private static final String STROKE = "1145";

	private static final String STROKE_2 = "2245";

	private static final String COLOUR_CODE = "Y0";

	private static final String HIERARCHY_LEVEL_8_1 = "G8-T0441V";

	private static final String HIERARCHY_LEVEL_8_2 = "G8-T1440V";

	private static final String PRODUCT_ID_REGEX = "dummyRegex1";

	private static final String DESCRIPTION_REGEX = "dummyRegex2";

	private static final String BARCODE_REGEX = "dummyRegex3";

	private static final String STROKE_REGEX = "dummyRegex4";

	private static final String COLOUR_CODE_REGEX = "dummyRegex5";

	private static final String CONTRACT_RAML_RESPONSES_PATH = "contract/raml/responses/";

	private static final String CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "/get-products-200.schema.json";

	private static final String CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_XSD = CONTRACT_RAML_RESPONSES_PATH + "/get-products-200.schema.xsd";

	private static final String CONTRACT_RAML_RESPONSES_GET_PRODUCTS_LISTING_PAGED_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "/get-products-listings-paging-200.schema.json";

	private static final String CONTRACT_RAML_RESPONSES_POST_ITEM_IDS_GROUP_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "post-hierarchy-level-8-values-group-200.schema.json";

	private static final String PRODUCT_IDS_INPUT_XML = "<products>\n"
			+ "    <productId>1234</productId>\n"
			+ "    <productId>5678</productId>\n"
			+ "</products>";

	private static final String BARCODE_2 = "5678";

	private static final String PRODUCT_ID_2 = "5678";

	private static final int PAGE_NO = 0;

	private static final int PAGE_SIZE = 2;

	private static final int PAGE_TOTAL_ELEMENTS = 10;

	// request bodies should probably be extracted into their own files
	// in the meantime, these are required to pass checkstyle
	private static final String JSON_HIERARCHY_LEVEL_8_LIST_START = "{\"hierarchyLevel8\": [\"";

	private static final String JSON_LIST_OBJECT_END = "\"]}";

	private static final String JSON_LIST_SEPARATOR = "\", \"";

	private final Product defaultProduct = ProductFactory.getProduct();

	private final PageImpl<ProductListing> defaultProductList = ProductFactory.getProductList();

	private final PageRequest pageRequest = new PageRequest(PAGE_NO, PAGE_SIZE);

	final PageImpl<ProductListing> pagedProductList = new PageImpl<>(defaultProductList.getContent(), pageRequest, PAGE_TOTAL_ELEMENTS);

	final GroupList groupList = ProductFactory.getGroupList();

	final GroupList nestedGroupList = ProductFactory.getNestedGroupList();

	private final ProductService productService = mock(ProductServiceImpl.class);

	@Before
	public void setup() {
		final MockMvcBuilder mocMvcBuilder = MockMvcBuilders.standaloneSetup(new ProductController(productService)).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver());
		RestAssuredMockMvc.standaloneSetup(mocMvcBuilder);
	}

	@Test
	public void shouldGetProductListingForJson() throws Exception {
		when(productService.getProductsListings(any(Pageable.class))).thenReturn(defaultProductList);

		given()
				.accept(APPLICATION_JSON_VALUE)
				.queryParam(PARAMETER_PAGE_NO, PAGE_NO)
				.queryParam(PARAMETER_PAGE_SIZE, PAGE_SIZE)
		.when()
				.get(LISTING_PATH)
		.then()
				.statusCode(SC_OK)
				.body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_LISTING_PAGED_200_SCHEMA_JSON));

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
		when(productService.searchProductsByParamValueRegex(eq(PRODUCT_ID_REGEX), eq(DESCRIPTION_REGEX), eq(BARCODE_REGEX), eq(STROKE_REGEX), eq(COLOUR_CODE_REGEX), eq(pageRequest))).thenReturn(pagedProductList);

		given()
				.accept(APPLICATION_JSON_VALUE)
				.queryParam(PARAMETER_PRODUCT_ID, PRODUCT_ID_REGEX)
				.queryParam(PARAMETER_PRODUCT_DESCRIPTION, DESCRIPTION_REGEX)
				.queryParam(PARAMETER_BARCODE, BARCODE_REGEX)
				.queryParam(PARAMETER_STROKENUMBER, STROKE_REGEX)
				.queryParam(PARAMETER_COLOUR_CODE, COLOUR_CODE_REGEX)
				.queryParam(PARAMETER_PAGE_NO, PAGE_NO)
				.queryParam(PARAMETER_PAGE_SIZE, PAGE_SIZE)
		.when()
				.get(SEARCH_PATH)
		.then()
				.statusCode(SC_OK)
				.body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_LISTING_PAGED_200_SCHEMA_JSON))
				.body("products.listing.content.size()", equalTo(pagedProductList.getContent().size()))
				.body("products.listing.size",  equalTo(PAGE_SIZE))
				.body("products.listing.number",  equalTo(PAGE_NO))
				.body("products.listing.totalElements",  equalTo(PAGE_TOTAL_ELEMENTS));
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
				.body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_LISTING_PAGED_200_SCHEMA_JSON))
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
				.body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_LISTING_PAGED_200_SCHEMA_JSON))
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
		when(productService.getProductsByProductIdsFilterStrokeColourCode(Arrays.asList(PRODUCT_ID, PRODUCT_ID_2), "", "")).thenReturn(ProductFactory.getProductsList());

		given().accept(MediaType.APPLICATION_XML_VALUE)
				.contentType(ContentType.XML).body(PRODUCT_IDS_INPUT_XML)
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
		when(productService.getProductListingByAttributeWithOptionalFilter(pageRequest, ATTRIBUTE_HIERARCHY_LEVEL_8, Arrays.asList(HIERARCHY_LEVEL_8_1, HIERARCHY_LEVEL_8_2), ATTRIBUTE_STROKE_NUMBER, "")).thenReturn(pagedProductList);

		given()
				.accept(MediaType.APPLICATION_JSON_VALUE)
				.contentType(ContentType.JSON)
				.queryParam(PARAMETER_PAGE_NO, PAGE_NO)
				.queryParam(PARAMETER_PAGE_SIZE, PAGE_SIZE)
				.body(JSON_HIERARCHY_LEVEL_8_LIST_START + HIERARCHY_LEVEL_8_1 + JSON_LIST_SEPARATOR + HIERARCHY_LEVEL_8_2 + JSON_LIST_OBJECT_END)
		.when()
				.post(DETAILS_HIERARCHY_LEVEL_8_PATH)
		.then()
				.statusCode(SC_OK)
				.body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_LISTING_PAGED_200_SCHEMA_JSON));
	}

	@Test
	public void shouldGetProductsByPostItemIdsForXml() {
		when(productService.getProductListingByAttributeWithOptionalFilter(pageRequest, ATTRIBUTE_HIERARCHY_LEVEL_8, Arrays.asList(HIERARCHY_LEVEL_8_1, HIERARCHY_LEVEL_8_2), ATTRIBUTE_STROKE_NUMBER, "")).thenReturn(pagedProductList);

		given()
				.accept(MediaType.APPLICATION_JSON_VALUE)
				.contentType(ContentType.XML)
				.queryParam(PARAMETER_PAGE_NO, PAGE_NO)
				.queryParam(PARAMETER_PAGE_SIZE, PAGE_SIZE)
				.body("<?xml version=\"1.0\" encoding=\"UTF-8\" ?>\n"
						+ "<products>\n"
						+ "    <hierarchyLevel8>" + HIERARCHY_LEVEL_8_1 + "</hierarchyLevel8>\n"
						+ "    <hierarchyLevel8>" + HIERARCHY_LEVEL_8_2 + "</hierarchyLevel8>\n"
						+ "</products>")
		.when()
				.post(DETAILS_HIERARCHY_LEVEL_8_PATH)
		.then()
				.statusCode(SC_OK)
				.body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_LISTING_PAGED_200_SCHEMA_JSON));
	}

	@Test
	public void shouldGetProductsByPostItemIdsAndStrokeForJson() {
		when(productService.getProductListingByAttributeWithOptionalFilter(pageRequest, ATTRIBUTE_HIERARCHY_LEVEL_8, Arrays.asList(HIERARCHY_LEVEL_8_1, HIERARCHY_LEVEL_8_2), ATTRIBUTE_STROKE_NUMBER, STROKE)).thenReturn(pagedProductList);

		given()
				.accept(MediaType.APPLICATION_JSON_VALUE)
				.contentType(ContentType.JSON)
				.queryParam(PARAMETER_STROKE, STROKE)
				.queryParam(PARAMETER_PAGE_NO, PAGE_NO)
				.queryParam(PARAMETER_PAGE_SIZE, PAGE_SIZE)
				.body(JSON_HIERARCHY_LEVEL_8_LIST_START + HIERARCHY_LEVEL_8_1 + JSON_LIST_SEPARATOR + HIERARCHY_LEVEL_8_2 + JSON_LIST_OBJECT_END)
		.when()
				.post(DETAILS_HIERARCHY_LEVEL_8_PATH)
		.then()
				.statusCode(SC_OK)
				.body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_LISTING_PAGED_200_SCHEMA_JSON));
	}

	@Test
	public void shouldGetProductsByPostItemIdsAndStrokeForXml() {
		when(productService.getProductListingByAttributeWithOptionalFilter(pageRequest, ATTRIBUTE_HIERARCHY_LEVEL_8, Arrays.asList(HIERARCHY_LEVEL_8_1, HIERARCHY_LEVEL_8_2), ATTRIBUTE_STROKE_NUMBER, STROKE)).thenReturn(pagedProductList);

		given()
				.accept(MediaType.APPLICATION_JSON_VALUE)
				.contentType(ContentType.XML)
				.queryParam(PARAMETER_STROKE, STROKE)
				.queryParam(PARAMETER_PAGE_NO, PAGE_NO)
				.queryParam(PARAMETER_PAGE_SIZE, PAGE_SIZE)
				.body("<?xml version=\"1.0\" encoding=\"UTF-8\" ?>\n"
						+ "<products>\n"
						+ "    <hierarchyLevel8>" + HIERARCHY_LEVEL_8_1 + "</hierarchyLevel8>\n"
						+ "    <hierarchyLevel8>" + HIERARCHY_LEVEL_8_2 + "</hierarchyLevel8>\n"
						+ "</products>")
		.when()
				.post(DETAILS_HIERARCHY_LEVEL_8_PATH)
		.then()
				.statusCode(SC_OK)
				.body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_LISTING_PAGED_200_SCHEMA_JSON));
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

	@Test
	public void shouldGetProductsByPostProductIdsAndStrokeForJson() {
		when(productService.getProductsByProductIdsFilterStrokeColourCode(Arrays.asList(PRODUCT_ID, PRODUCT_ID_2), STROKE, "")).thenReturn(ProductFactory.getProductsList());

		given().accept(MediaType.APPLICATION_JSON_VALUE)
				.contentType(ContentType.JSON).body("{ \"productId\": [\"1234\", \"5678\"]}")
				.queryParam(PARAMETER_STROKE, STROKE)
				.when().post(DETAILS_PATH)
				.then().statusCode(SC_OK)
				.assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON));
	}

	@Test
	public void shouldGetProductsByPostProductIdsAndStrokeForXml() {
		when(productService.getProductsByProductIdsFilterStrokeColourCode(Arrays.asList(PRODUCT_ID, PRODUCT_ID_2), STROKE, "")).thenReturn(ProductFactory.getProductsList());

		given().accept(MediaType.APPLICATION_XML_VALUE)
				.contentType(ContentType.XML).body(PRODUCT_IDS_INPUT_XML)
				.queryParam(PARAMETER_STROKE, STROKE)
				.when().post(DETAILS_PATH).then().statusCode(SC_OK)
				.assertThat().body(matchesXsdInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_XSD));
	}

	@Test
	public void shouldGetProductsByPostProductIdsAndColourCodeForJson() {
		when(productService.getProductsByProductIdsFilterStrokeColourCode(Arrays.asList(PRODUCT_ID, PRODUCT_ID_2), "", COLOUR_CODE)).thenReturn(ProductFactory.getProductsList());

		given().accept(MediaType.APPLICATION_JSON_VALUE)
				.contentType(ContentType.JSON).body("{ \"productId\": [\"1234\", \"5678\"]}")
				.queryParam(PARAMETER_COLOUR_CODE, COLOUR_CODE)
				.when().post(DETAILS_PATH).then().statusCode(SC_OK)
				.assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON));
	}

	@Test
	public void shouldGetProductsByPostProductIdsAndColourCodeForXml() {
		when(productService.getProductsByProductIdsFilterStrokeColourCode(Arrays.asList(PRODUCT_ID, PRODUCT_ID_2), "", COLOUR_CODE)).thenReturn(ProductFactory.getProductsList());

		given().accept(MediaType.APPLICATION_XML_VALUE)
				.contentType(ContentType.XML).body(PRODUCT_IDS_INPUT_XML)
				.queryParam(PARAMETER_COLOUR_CODE, COLOUR_CODE)
				.when().post(DETAILS_PATH).then().statusCode(SC_OK)
				.assertThat().body(matchesXsdInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_XSD));
	}

	@Test
	public void shouldGetProductsByPostProductIdsAndStrokeAndColourCodeForJson() {
		when(productService.getProductsByProductIdsFilterStrokeColourCode(Arrays.asList(PRODUCT_ID, PRODUCT_ID_2), STROKE, COLOUR_CODE)).thenReturn(ProductFactory.getProductsList());

		given().accept(MediaType.APPLICATION_JSON_VALUE)
				.contentType(ContentType.JSON).body("{ \"productId\": [\"1234\", \"5678\"]}")
				.queryParam(PARAMETER_STROKE, STROKE)
				.queryParam(PARAMETER_COLOUR_CODE, COLOUR_CODE)
				.when().post(DETAILS_PATH).then().statusCode(SC_OK)
				.assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON));
	}

	@Test
	public void shouldGetProductsByPostProductIdsAndStrokeAndColourCodeForXml() {
		when(productService.getProductsByProductIdsFilterStrokeColourCode(Arrays.asList(PRODUCT_ID, PRODUCT_ID_2), STROKE, COLOUR_CODE)).thenReturn(ProductFactory.getProductsList());

		given().accept(MediaType.APPLICATION_XML_VALUE)
				.contentType(ContentType.XML).body(PRODUCT_IDS_INPUT_XML)
				.queryParam(PARAMETER_STROKE, STROKE)
				.queryParam(PARAMETER_COLOUR_CODE, COLOUR_CODE)
				.when().post(DETAILS_PATH).then().statusCode(SC_OK)
				.assertThat().body(matchesXsdInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_XSD));
	}

	@Test
	public void shouldGetProductIdsGroupedByStrokeByPostItemIdsForJson() {
		when(productService.getGroupsByGroupingWithAttributeWithOptionalFilter(ATTRIBUTE_STROKE_NUMBER, ATTRIBUTE_HIERARCHY_LEVEL_8, Arrays.asList(HIERARCHY_LEVEL_8_1, HIERARCHY_LEVEL_8_2), ATTRIBUTE_STROKE_NUMBER, "")).thenReturn(groupList);

		given()
				.accept(MediaType.APPLICATION_JSON_VALUE)
				.contentType(ContentType.JSON)
				.queryParam(PARAMETER_GROUPING, ATTRIBUTE_STROKE_NUMBER)
				.body(JSON_HIERARCHY_LEVEL_8_LIST_START + HIERARCHY_LEVEL_8_1 + JSON_LIST_SEPARATOR + HIERARCHY_LEVEL_8_2 + JSON_LIST_OBJECT_END)
		.when()
				.post(GROUPED_PRODUCT_IDS_PATH)
		.then()
				.statusCode(SC_OK)
				.body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_POST_ITEM_IDS_GROUP_200_SCHEMA_JSON));
	}

	@Test
	public void shouldGetProductIdsGroupedByParentProductIdByPostItemIdsForJson() {
		when(productService.getGroupsByGroupingWithAttributeWithOptionalFilter(ATTRIBUTE_PARENT_PRODUCT_ID, ATTRIBUTE_HIERARCHY_LEVEL_8, Arrays.asList(HIERARCHY_LEVEL_8_1, HIERARCHY_LEVEL_8_2), ATTRIBUTE_STROKE_NUMBER, "")).thenReturn(groupList);

		given()
				.accept(MediaType.APPLICATION_JSON_VALUE)
				.contentType(ContentType.JSON)
				.queryParam(PARAMETER_GROUPING, ATTRIBUTE_PARENT_PRODUCT_ID)
				.body(JSON_HIERARCHY_LEVEL_8_LIST_START + HIERARCHY_LEVEL_8_1 + JSON_LIST_SEPARATOR + HIERARCHY_LEVEL_8_2 + JSON_LIST_OBJECT_END)
		.when()
				.post(GROUPED_PRODUCT_IDS_PATH)
		.then()
				.statusCode(SC_OK)
				.body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_POST_ITEM_IDS_GROUP_200_SCHEMA_JSON));
	}

	@Test
	public void shouldGetProductIdsGroupedByParentProductIdwithOptionalFilterByPostItemIdsForJson() {
		when(productService.getGroupsByGroupingWithAttributeWithOptionalFilter(ATTRIBUTE_PARENT_PRODUCT_ID, ATTRIBUTE_HIERARCHY_LEVEL_8, Arrays.asList(HIERARCHY_LEVEL_8_1, HIERARCHY_LEVEL_8_2), ATTRIBUTE_STROKE_NUMBER, STROKE)).thenReturn(groupList);

		given()
				.accept(MediaType.APPLICATION_JSON_VALUE)
				.contentType(ContentType.JSON)
				.queryParam(PARAMETER_GROUPING, ATTRIBUTE_PARENT_PRODUCT_ID)
				.queryParam(PARAMETER_STROKE, STROKE)
				.body(JSON_HIERARCHY_LEVEL_8_LIST_START + HIERARCHY_LEVEL_8_1 + JSON_LIST_SEPARATOR + HIERARCHY_LEVEL_8_2 + JSON_LIST_OBJECT_END)
		.when()
				.post(GROUPED_PRODUCT_IDS_PATH)
		.then()
				.statusCode(SC_OK)
				.body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_POST_ITEM_IDS_GROUP_200_SCHEMA_JSON));
	}

	@Test
	public void shouldGet400ForProductIdsGroupedByUnsupportedGroupByPostItemIdsForJson() {
		when(productService.getGroupsByGroupingWithAttributeWithOptionalFilter(ATTRIBUTE_WEIGHT, ATTRIBUTE_HIERARCHY_LEVEL_8, Arrays.asList(HIERARCHY_LEVEL_8_1, HIERARCHY_LEVEL_8_2), ATTRIBUTE_STROKE_NUMBER, "")).thenThrow(new ValidationException(ATTRIBUTE_WEIGHT + " is not supported."));

		given()
				.accept(MediaType.APPLICATION_JSON_VALUE)
				.contentType(ContentType.JSON)
				.queryParam(PARAMETER_GROUPING, ATTRIBUTE_WEIGHT)
				.body(JSON_HIERARCHY_LEVEL_8_LIST_START + HIERARCHY_LEVEL_8_1 + JSON_LIST_SEPARATOR + HIERARCHY_LEVEL_8_2 + JSON_LIST_OBJECT_END)
		.when()
				.post(GROUPED_PRODUCT_IDS_PATH)
		.then()
				.statusCode(SC_BAD_REQUEST)
				.body(matchesJsonSchemaInClasspath("contract/raml/common/common-error-response.schema.json"));
	}

	@Test
	public void shouldGetNestedProductIdsByPostItemIdsForJson() {
		when(productService.getGroupsByGroupingWithAttributeWithOptionalFilter(ATTRIBUTE_COLOUR_CODE, ATTRIBUTE_HIERARCHY_LEVEL_8, Arrays.asList(HIERARCHY_LEVEL_8_1, HIERARCHY_LEVEL_8_2), ATTRIBUTE_STROKE_NUMBER, "")).thenReturn(nestedGroupList);

		given()
				.accept(MediaType.APPLICATION_JSON_VALUE)
				.contentType(ContentType.JSON)
				.queryParam(PARAMETER_GROUPING, ATTRIBUTE_COLOUR_CODE)
				.body(JSON_HIERARCHY_LEVEL_8_LIST_START + HIERARCHY_LEVEL_8_1 + JSON_LIST_SEPARATOR + HIERARCHY_LEVEL_8_2 + JSON_LIST_OBJECT_END)
		.when()
				.post(GROUPED_PRODUCT_IDS_PATH)
				.then()
				.statusCode(SC_OK)
				.body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_POST_ITEM_IDS_GROUP_200_SCHEMA_JSON));
	}

}
