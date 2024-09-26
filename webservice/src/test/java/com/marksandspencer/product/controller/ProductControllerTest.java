package com.marksandspencer.product.controller;


import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductListing;
import com.marksandspencer.product.domain.projections.ProductWithBom;
import com.marksandspencer.product.domain.wrappers.response.GroupList;
import com.marksandspencer.product.exception.NoProductFoundException;
import com.marksandspencer.product.exception.ValidationException;
import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.service.ProductService;
import com.mongodb.MongoException;
import io.restassured.http.ContentType;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.PatternSyntaxException;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static org.apache.http.HttpStatus.SC_BAD_REQUEST;
import static org.apache.http.HttpStatus.SC_INTERNAL_SERVER_ERROR;
import static org.apache.http.HttpStatus.SC_NOT_ACCEPTABLE;
import static org.apache.http.HttpStatus.SC_NOT_FOUND;
import static org.apache.http.HttpStatus.SC_OK;
import static org.apache.http.HttpStatus.SC_UNSUPPORTED_MEDIA_TYPE;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.text.IsEqualCompressingWhiteSpace.equalToCompressingWhiteSpace;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@ExtendWith(MockitoExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@MockitoSettings(strictness = Strictness.LENIENT)
public class ProductControllerTest {

    private static final String BARCODE_1 = "1234";

    private static final String PRODUCT_ID = BARCODE_1;

    private static final String BOM_ID = "000000000020001245";

    private static final String PRODUCT_SERVICE_PATH = "/api/products/v1/";

    private static final String PRODUCT_SERVICE_PATH_BOM = "/api/products/v1/bom/";

    private static final String LISTING_PATH = PRODUCT_SERVICE_PATH + "listing";

    private static final String LISTINGS_HIERARCHY_LEVEL_8_PATH = LISTING_PATH + "/items";

    private static final String LISTINGS_STROKE_NUMBER_PATH = LISTING_PATH + "/strokes";

    private static final String SINGLE_RESOURCE_PATH = PRODUCT_SERVICE_PATH + "id/" + PRODUCT_ID;

    private static final String SINGLE_RESOURCE_PATH_BOM = PRODUCT_SERVICE_PATH_BOM + "id/" + PRODUCT_ID;

    private static final String SEARCH_PATH = PRODUCT_SERVICE_PATH + "search";

    private static final String DETAILS_PATH = PRODUCT_SERVICE_PATH + "details";

    private static final String PRODUCT_BY_BOM_ID_PATH = DETAILS_PATH + "/bom/" + BOM_ID;

    public static final String DETAILS_HIERARCHYLEVEL8_VALUES_PATH = DETAILS_PATH + "/hierarchyLevel8Values";

    private static final String IDS_PATH = PRODUCT_SERVICE_PATH + "ids";

    private static final String BARCODES_PATH = DETAILS_PATH + "/barcodes";

    private static final String GROUPING_PATH = PRODUCT_SERVICE_PATH + "grouping";

    private static final String GROUPED_PRODUCT_IDS_PATH_HIERARCHY_LEVEL_8 = GROUPING_PATH + "/items";

    private static final String GROUPED_PRODUCT_IDS_PATH_STROKE_NUMBER = GROUPING_PATH + "/strokes";

    private static final String PARAMETER_PAGE_NO = "page";

    private static final String PARAMETER_PAGE_SIZE = "size";

    private static final String PARAMETER_PRODUCT_DESCRIPTION = "productDescription";

    private static final String PARAMETER_PRODUCT_ID = "productId";

    private static final String PARAMETER_BARCODE = "barcode";

    private static final String PARAMETER_BARCODE_TYPE = "barcodeType";

    private static final String PARAMETER_STROKE = "stroke";

    private static final String PARAMETER_REPLENISHMENT = "outletProduct";

    private static final String PARAMETER_STROKENUMBER = "strokeNumber";

    private static final String PARAMETER_COLOUR_CODE = "colourCode";

    private static final String PARAMETER_ASSORTMENT_LIST_TYPE = "assortmentListType";

    private static final String PARAMETER_STATUS = "status";

    private static final String PARAMETER_UPDATED_FROM_DATE = "updatedFromDate";

    private static final String PARAMETER_UPDATED_TO_DATE = "updatedToDate";

    private static final String PARAMETER_GROUPING = "grouping";

    private static final String ATTRIBUTE_HIERARCHY_LEVEL_8 = "hierarchyLevel8";

    private static final String ATTRIBUTE_STROKE_NUMBER = "strokeNumber";

    private static final String ATTRIBUTE_REPLENISHMENT_METHOD = "outletProduct";

    private static final String ATTRIBUTE_REPLENISHMENT_METHOD_VALUE = "outletProduct";

    private static final String ATTRIBUTE_PARENT_PRODUCT_ID = "parentProductId";

    private static final String ATTRIBUTE_COLOUR_CODE = "colourCode";

    private static final String ATTRIBUTE_WEIGHT = "weight";

    private static final String BARCODE = "999999";

    private static final String BARCODE_TYPE = "shortCode";

    private static final String STATUS = "01";

    private static final String STROKE = "1145";

    private static final String REPLENISHMENT = "N";

    private static final String STROKE_2 = "2245";

    private static final String COLOUR_CODE = "Y0";

    private static final String HIERARCHY_LEVEL_8_1 = "G8-T0441V";

    private static final String HIERARCHY_LEVEL_8_2 = "G8-T1440V";

    private static final String PRODUCT_POST_BODY = "{ \"barcodes\": [\"12345678\", \"87654321\"]}";

    public static final String HIERARCHY_XML = "<?xml version=\"1.0\" encoding=\"UTF-8\" ?>\n"
            + "<products>\n"
            + "    <hierarchyLevel8>" + HIERARCHY_LEVEL_8_1 + "</hierarchyLevel8>\n"
            + "    <hierarchyLevel8>" + HIERARCHY_LEVEL_8_2 + "</hierarchyLevel8>\n"
            + "</products>";

    private static final String PRODUCT_ID_REGEX = "dummyRegex1";

    private static final String DESCRIPTION_REGEX = "dummyRegex2";

    private static final String BARCODE_REGEX = "dummyRegex3";

    private static final String STROKE_REGEX = "dummyRegex4";

    private static final String COLOUR_CODE_REGEX = "dummyRegex5";

    private static final String ASSORTMENT_LIST_TYPE_REGEX = "dummyRegex6";

    private static final String ASSORTMENT_LIST_TYPE = "dummyAssortmentType";

    private static final String STATUS_REGEX = "dummyRegex7";

    private static final String UPDATED_FROM_DATE = "dummyRegex8";

    private static final String UPDATED_TO_DATE = "dummyRegex9";

    private static final String CONTRACT_RAML_PATH = "contract/raml";

    private static final String CONTRACT_RAML_RESPONSES_PATH = CONTRACT_RAML_PATH + "/responses";

    private static final String CONTRACT_RAML_COMMON_PATH = CONTRACT_RAML_PATH + "/common";

    private static final String CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "/get-products-200.schema.json";

    private static final String GET_PRODUCTS_LISTING_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "/get-products-listings-200.schema.json";

    private static final String CONTRACT_RAML_RESPONSES_GET_PRODUCT_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "/get-product-200.schema.json";

    private static final String CONTRACT_RAML_RESPONSES_GET_PRODUCT_BOM_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "/get-product-bom-200.schema.json";

    private static final String CONTRACT_RAML_RESPONSES_GET_PRODUCTS_LISTING_PAGED_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "/get-products-listings-paging-200.schema.json";

    private static final String CONTRACT_RAML_RESPONSES_POST_ITEM_IDS_GROUP_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "/group-200.schema.json";

    private static final String CONTRACT_RAML_RESPONSES_ERROR_SCHEMA_JSON = CONTRACT_RAML_COMMON_PATH + "/common-error-response.schema.json";

    private static final String CONTRACT_RAML_RESPONSES_GET_PRODUCT_HAZ_NO_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "/get-product-hazno-200.schema.json";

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

    private static final String JSON_STROKE_NUMBER_LIST_START = "{\"strokeNumber\": [\"";

    private static final String JSON_LIST_OBJECT_END = "\"]}";

    private static final String JSON_LIST_SEPARATOR = "\", \"";

    private static final String STROKE_NUMBER_LIST_JSON = "{\"strokeNumber\": [\"" + STROKE + "\", \"" + STROKE_2 + "\"]}";

    private static final String STROKE_NUMBER_LIST_XML = "<?xml version=\"1.0\" encoding=\"UTF-8\" ?>\n"
            + "<products>\n"
            + "    <strokeNumber>" + STROKE + "</strokeNumber>\n"
            + "    <strokeNumber>" + STROKE_2 + "</strokeNumber>\n"
            + "</products>";

    private static final String REQUEST_CONTENT_TYPE = "contentType";

    private static final String REQUEST_CONTENT_TYPE_JSON = ContentType.JSON.toString();

    private static final String REQUEST_ATTRIBUTE = "attribute";

    private static final String REQUEST_FILTER = "searchAttribute";

    private static final String REQUEST_BODY = "body";

    private static final String REQUEST_PATH = "path";

    private static final String EXPECTED_SCHEMA = "schema";

    public static final String PRODUCT_ID1 = " \"productId\"";

    private static final String INCORRECT_REGEX = "dummyRegex10???";

    public static final String TWO_PRODUCT_IDS_LIST_JSON = "{" + PRODUCT_ID1 + ": [\"1234\", \"5678\"]}";

    private final Product defaultProduct = ProductFactory.getProduct();

    private final ProductWithBom defaultProductBom = ProductFactory.getProductBom();

    private final PageImpl<ProductListing> defaultProductList = ProductFactory.getProductList();

    private final PageRequest pageRequest = PageRequest.of(PAGE_NO, PAGE_SIZE);

    final PageImpl<ProductListing> pagedProductList = new PageImpl<>(defaultProductList.getContent(), pageRequest, PAGE_TOTAL_ELEMENTS);

    final GroupList groupList = ProductFactory.getGroupList();

    final GroupList nestedGroupList = ProductFactory.getNestedGroupList();

    @Mock
    ProductService productService;

    private final Map<String, String> request = new HashMap<>();

    private final Map<String, String> parameters = new HashMap<>();

    private final Map<String, String> expected = new HashMap<>();


    @BeforeEach
    public void setup() {
        final MockMvcBuilder mocMvcBuilder = MockMvcBuilders.standaloneSetup(new ProductController(productService)).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()).setControllerAdvice(new RestResponseEntityExceptionHandler());
        RestAssuredMockMvc.standaloneSetup(mocMvcBuilder);
    }

    @Test
    public void shouldGetProductListingForJson() throws Exception {
        when(productService.getProductsListings(any(Pageable.class), anyString(), anyString(), anyString())).thenReturn(defaultProductList);

        given()
                .accept(APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_PAGE_NO, PAGE_NO)
                .queryParam(PARAMETER_PAGE_SIZE, PAGE_SIZE)
                .queryParam(PARAMETER_UPDATED_FROM_DATE, UPDATED_FROM_DATE)
                .queryParam(PARAMETER_UPDATED_TO_DATE, UPDATED_TO_DATE)
                .queryParam(PARAMETER_ASSORTMENT_LIST_TYPE, ASSORTMENT_LIST_TYPE)
                .when()
                .get(LISTING_PATH)
                .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_LISTING_PAGED_200_SCHEMA_JSON));

        verify(productService, times(1)).getProductsListings(any(Pageable.class), anyString(), anyString(), anyString());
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
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCT_200_SCHEMA_JSON));
    }

    @Test
    public void shouldGetHazardousMaterialNumberAndDescriptionByProductIdForJson() {
        when(productService.getProductByProductId(PRODUCT_ID)).thenReturn(defaultProduct);

        given()
                .accept(APPLICATION_JSON_VALUE)
                .when()
                .get(SINGLE_RESOURCE_PATH)
                .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCT_HAZ_NO_200_SCHEMA_JSON));
    }

    @Test
    public void shouldGetBomByProductIdForJson() {
        when(productService.getBomByProductId(PRODUCT_ID)).thenReturn(defaultProductBom);

        given()
                .accept(APPLICATION_JSON_VALUE)
                .when()
                .get(SINGLE_RESOURCE_PATH_BOM)
                .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCT_BOM_200_SCHEMA_JSON));
    }

    @Test
    public void shouldGetProductsByBomIdForJson() {
        when(productService.getProductsByBomId(any(Pageable.class), anyString())).thenReturn(ProductFactory.getProductList());

        given()
                .accept(APPLICATION_JSON_VALUE)
                .when()
                .get(PRODUCT_BY_BOM_ID_PATH)
                .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_LISTING_PAGED_200_SCHEMA_JSON));
    }

    @Test
    public void shouldGetNotAcceptableForGetProductByProductIdForXml() {
        when(productService.getProductByProductId(PRODUCT_ID)).thenReturn(defaultProduct);

        given()
                .accept(MediaType.APPLICATION_XML_VALUE)
                .when()
                .get(SINGLE_RESOURCE_PATH)
                .then()
                .statusCode(SC_NOT_ACCEPTABLE);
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
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_ERROR_SCHEMA_JSON));
    }

    @Test
    public void shouldGetPaginatedProductListWhenSearchByParamValueRegex() {
        when(productService.searchProductsByParamValueRegex(eq(PRODUCT_ID_REGEX), eq(DESCRIPTION_REGEX), eq(BARCODE_REGEX), eq(BARCODE_TYPE), eq(STROKE_REGEX), eq(COLOUR_CODE_REGEX), eq(ASSORTMENT_LIST_TYPE_REGEX), eq(STATUS_REGEX),
                eq(UPDATED_FROM_DATE), eq(UPDATED_TO_DATE), eq(pageRequest))).thenReturn(pagedProductList);

        given()
                .accept(APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_PRODUCT_ID, PRODUCT_ID_REGEX)
                .queryParam(PARAMETER_PRODUCT_DESCRIPTION, DESCRIPTION_REGEX)
                .queryParam(PARAMETER_BARCODE, BARCODE_REGEX)
                .queryParam(PARAMETER_BARCODE_TYPE, BARCODE_TYPE)
                .queryParam(PARAMETER_STROKENUMBER, STROKE_REGEX)
                .queryParam(PARAMETER_COLOUR_CODE, COLOUR_CODE_REGEX)
                .queryParam(PARAMETER_PAGE_NO, PAGE_NO)
                .queryParam(PARAMETER_ASSORTMENT_LIST_TYPE, ASSORTMENT_LIST_TYPE_REGEX)
                .queryParam(PARAMETER_STATUS, STATUS_REGEX)
                .queryParam(PARAMETER_UPDATED_FROM_DATE, UPDATED_FROM_DATE)
                .queryParam(PARAMETER_UPDATED_TO_DATE, UPDATED_TO_DATE)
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
        final Page<ProductListing> noProductResult = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
        when(productService.searchProductsByParamValueRegex(eq(PRODUCT_ID_REGEX), eq(DESCRIPTION_REGEX), eq(BARCODE_REGEX), eq(BARCODE_TYPE), eq(STROKE_REGEX), eq(COLOUR_CODE_REGEX), eq(ASSORTMENT_LIST_TYPE_REGEX), eq(STATUS_REGEX),
                eq(UPDATED_FROM_DATE), eq(UPDATED_TO_DATE), any(Pageable.class))).thenReturn(noProductResult);

        given()
                .accept(APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_PRODUCT_ID, PRODUCT_ID_REGEX)
                .queryParam(PARAMETER_PRODUCT_DESCRIPTION, DESCRIPTION_REGEX)
                .queryParam(PARAMETER_BARCODE, BARCODE_REGEX)
                .queryParam(PARAMETER_BARCODE_TYPE, BARCODE_TYPE)
                .queryParam(PARAMETER_STROKENUMBER, STROKE_REGEX)
                .queryParam(PARAMETER_COLOUR_CODE, COLOUR_CODE_REGEX)
                .queryParam(PARAMETER_ASSORTMENT_LIST_TYPE, ASSORTMENT_LIST_TYPE_REGEX)
                .queryParam(PARAMETER_STATUS, STATUS_REGEX)
                .queryParam(PARAMETER_UPDATED_FROM_DATE, UPDATED_FROM_DATE)
                .queryParam(PARAMETER_UPDATED_TO_DATE, UPDATED_TO_DATE)
                .when()
                .get(SEARCH_PATH)
                .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_LISTING_PAGED_200_SCHEMA_JSON))
                .body("products.listing.content.size()", equalTo(0));
    }

    @Test
    public void searchShouldHandleOptionalParamRegex() {
        when(productService.searchProductsByParamValueRegex(anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString(),
                anyString(), anyString(), any(Pageable.class))).thenReturn(defaultProductList);


        given()
                .accept(APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_PRODUCT_ID, PRODUCT_ID_REGEX)
                .queryParam(PARAMETER_PRODUCT_DESCRIPTION, DESCRIPTION_REGEX)
                .queryParam(PARAMETER_BARCODE, BARCODE_REGEX)
                .queryParam(PARAMETER_BARCODE_TYPE, BARCODE_TYPE)
                .queryParam(PARAMETER_STROKENUMBER, STROKE_REGEX)
                .queryParam(PARAMETER_COLOUR_CODE, COLOUR_CODE_REGEX)
                .queryParam(PARAMETER_PAGE_NO, PAGE_NO)
                .queryParam(PARAMETER_ASSORTMENT_LIST_TYPE, ASSORTMENT_LIST_TYPE_REGEX)
                .queryParam(PARAMETER_STATUS, STATUS_REGEX)
                .queryParam(PARAMETER_UPDATED_FROM_DATE, UPDATED_FROM_DATE)
                .queryParam(PARAMETER_UPDATED_TO_DATE, UPDATED_TO_DATE)
                .queryParam(PARAMETER_PAGE_SIZE, PAGE_SIZE)
                .when()
                .get(SEARCH_PATH)
                .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_LISTING_PAGED_200_SCHEMA_JSON))
                .body("products.listing.content.size()", equalTo(defaultProductList.getContent().size()));
    }

    @Test
    public void shouldGet400ForSearchByParamValueRegexWithIncorrectSyntax() {
        when(productService.searchProductsByParamValueRegex(eq(INCORRECT_REGEX), eq(INCORRECT_REGEX), eq(INCORRECT_REGEX), eq(INCORRECT_REGEX), eq(INCORRECT_REGEX), eq(INCORRECT_REGEX), eq(INCORRECT_REGEX), eq(INCORRECT_REGEX),
                eq(INCORRECT_REGEX), eq(INCORRECT_REGEX), eq(pageRequest))).thenThrow(new PatternSyntaxException("Invalid character", INCORRECT_REGEX, 14));

        given()
                .accept(APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_PRODUCT_ID, INCORRECT_REGEX)
                .queryParam(PARAMETER_PRODUCT_DESCRIPTION, INCORRECT_REGEX)
                .queryParam(PARAMETER_BARCODE, INCORRECT_REGEX)
                .queryParam(PARAMETER_BARCODE_TYPE, INCORRECT_REGEX)
                .queryParam(PARAMETER_STROKENUMBER, INCORRECT_REGEX)
                .queryParam(PARAMETER_COLOUR_CODE, INCORRECT_REGEX)
                .queryParam(PARAMETER_PAGE_NO, PAGE_NO)
                .queryParam(PARAMETER_ASSORTMENT_LIST_TYPE, INCORRECT_REGEX)
                .queryParam(PARAMETER_STATUS, INCORRECT_REGEX)
                .queryParam(PARAMETER_UPDATED_FROM_DATE, INCORRECT_REGEX)
                .queryParam(PARAMETER_UPDATED_TO_DATE, INCORRECT_REGEX)
                .queryParam(PARAMETER_PAGE_SIZE, PAGE_SIZE)
                .when()
                .get(SEARCH_PATH)
                .then()
                .statusCode(SC_BAD_REQUEST)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_ERROR_SCHEMA_JSON));

    }

    @Test
    public void shouldGetProductByBarcodeAndStatusForJson() {
        when(productService.getProductByBarcodeAndStatusAndType(BARCODE, STATUS, BARCODE_TYPE)).thenReturn(defaultProduct);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_BARCODE, BARCODE)
                .queryParam(PARAMETER_STATUS, STATUS)
                .queryParam(PARAMETER_BARCODE_TYPE, BARCODE_TYPE)
                .when()
                .get(DETAILS_PATH)
                .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCT_200_SCHEMA_JSON));
    }

    @Test
    public void shouldGetNotAcceptableForGetProductByBarcodeAndStatusForXml() {
        when(productService.getProductByBarcodeAndStatusAndType(BARCODE, STATUS, BARCODE_TYPE)).thenReturn(defaultProduct);

        given()
                .accept(MediaType.APPLICATION_XML_VALUE)
                .queryParam(PARAMETER_BARCODE, BARCODE)
                .queryParam(PARAMETER_STATUS, STATUS)
                .queryParam(PARAMETER_BARCODE_TYPE, BARCODE_TYPE)
                .when()
                .get(DETAILS_PATH)
                .then()
                .statusCode(SC_NOT_ACCEPTABLE);
    }

    @Test
    public void shouldGetProductByBarcodeForJson() {
        when(productService.getProductByBarcodeAndStatusAndType(BARCODE, "", BARCODE_TYPE)).thenReturn(defaultProduct);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_BARCODE, BARCODE)
                .queryParam(PARAMETER_BARCODE_TYPE, BARCODE_TYPE)
                .when()
                .get(DETAILS_PATH)
                .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCT_200_SCHEMA_JSON));
    }

    @Test
    public void shouldGetNotAcceptableForGetProductByBarcodeForXml() {
        when(productService.getProductByBarcodeAndStatusAndType(BARCODE, null, BARCODE_TYPE)).thenReturn(defaultProduct);

        given()
                .accept(MediaType.APPLICATION_XML_VALUE)
                .queryParam(PARAMETER_BARCODE, BARCODE)
                .queryParam(PARAMETER_BARCODE_TYPE, BARCODE_TYPE)
                .when()
                .get(DETAILS_PATH)
                .then()
                .statusCode(SC_NOT_ACCEPTABLE);
    }

    @Test
    public void shouldGet404ForUnavailableProductByBarcodeAndStatus() {
        when(productService.getProductByBarcodeAndStatusAndType(BARCODE, STATUS, BARCODE_TYPE)).thenThrow(new NoProductFoundException("No product with barcode " + BARCODE + " and " + STATUS + " found."));

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_BARCODE, BARCODE)
                .queryParam(PARAMETER_STATUS, STATUS)
                .queryParam(PARAMETER_BARCODE_TYPE, BARCODE_TYPE)
                .when()
                .get(DETAILS_PATH)
                .then()
                .statusCode(SC_NOT_FOUND)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_ERROR_SCHEMA_JSON));
    }

    @Test
    public void shouldGet404ForUnavailableProductByBarcode() {
        when(productService.getProductByBarcodeAndStatusAndType(BARCODE, "", BARCODE_TYPE)).thenThrow(new NoProductFoundException("No product with barcode " + BARCODE + " and " + STATUS + " found."));

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_BARCODE, BARCODE)
                .queryParam(PARAMETER_BARCODE_TYPE, BARCODE_TYPE)
                .when()
                .get(DETAILS_PATH)
                .then()
                .statusCode(SC_NOT_FOUND)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_ERROR_SCHEMA_JSON));
    }

    @Test
    public void shouldGetProductsByPostProductIdsForJson() {
        when(productService.getProductByAttribute(PARAMETER_PRODUCT_ID, Arrays.asList(new String[] {BARCODE_1, BARCODE_2}))).thenReturn(ProductFactory.getProductsList());

        given().accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON).body(TWO_PRODUCT_IDS_LIST_JSON)
                .when().post(IDS_PATH).then().statusCode(SC_OK)
                .assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON));
    }

    @Test
    public void shouldGetProductsByMaxPostProductIdsForJson() {
        when(productService.getProductByAttribute(PARAMETER_PRODUCT_ID, Arrays.asList(new String[] {BARCODE_1, BARCODE_2}))).thenReturn(ProductFactory.getProductsList());

        given().accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON).body("{" + PRODUCT_ID1 + ": [\"1234\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\", "
                + "\"1234\", \"5678\", \"1234\", \"5678\", \"1234\",\"1234\", \"5678\", \"1234\", \"5678\", "
                + "\"1234\", \"5678\", \"1234\", \"5678\",\"1234\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\",\"1234\", \"5678\", "
                + "\"1234\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\",\"1234\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\",\"1234\", \"5678\", "
                + "\"1234\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\",\"1234\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\",\"1234\", \"5678\", "
                + "\"1234\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\", "
                + "\"1234\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\", \"1234\", "
                + "\"5678\", \"1234\", \"5678\", \"1234\", \"5678\"]}")
                .when().post(IDS_PATH).then().statusCode(SC_OK)
                .assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON));
    }

    @Test
    public void shouldGetUnsupportedMediaTypeForGetProductsByPostProductIdsForXml() {
        when(productService.getProductsByProductIdsFilterStrokeColourCodeAndReplenishmentMethod(Arrays.asList(PRODUCT_ID, PRODUCT_ID_2), "", "", "")).thenReturn(ProductFactory.getProductsList());

        given().accept(MediaType.APPLICATION_XML_VALUE)
                .contentType(ContentType.XML).body(PRODUCT_IDS_INPUT_XML)
                .when().post(IDS_PATH).then().statusCode(SC_UNSUPPORTED_MEDIA_TYPE);
    }

    @Test
    public void shouldGetProductsByPostBarcodesForJson() {
        when(productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(Arrays.asList(BARCODE_1, BARCODE_2), "", "", "", "")).thenReturn(ProductFactory.getProductsList());

        given().accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON).body(PRODUCT_POST_BODY)
                .when().post(BARCODES_PATH).then().statusCode(SC_OK)
                .assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON));
    }

    @Test
    public void shouldGetProductsByPostBarcodesForJsonWithAllFilters() {
        when(productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(Arrays.asList(BARCODE_1, BARCODE_2), STROKE, COLOUR_CODE, ATTRIBUTE_REPLENISHMENT_METHOD_VALUE, BARCODE_TYPE)).thenReturn(ProductFactory.getProductsList());

        given().accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON).body(PRODUCT_POST_BODY)
                .when().post(BARCODES_PATH).then().statusCode(SC_OK)
                .assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON));
    }

    @Test
    public void shouldGetProductsByPostBarcodesForJsonWithFiltersExceptReplenishment() {
        when(productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(Arrays.asList(BARCODE_1, BARCODE_2), STROKE, COLOUR_CODE, "", BARCODE_TYPE)).thenReturn(ProductFactory.getProductsList());

        given().accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON).body(PRODUCT_POST_BODY)
                .when().post(BARCODES_PATH).then().statusCode(SC_OK)
                .assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON));
    }

    @Test
    public void shouldGetProductsByPostBarcodesForJsonWithFiltersExceptColourCode() {
        when(productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(Arrays.asList(BARCODE_1, BARCODE_2), STROKE, "", ATTRIBUTE_REPLENISHMENT_METHOD_VALUE, BARCODE_TYPE)).thenReturn(ProductFactory.getProductsList());

        given().accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON).body(PRODUCT_POST_BODY)
                .when().post(BARCODES_PATH).then().statusCode(SC_OK)
                .assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON));
    }

    @Test
    public void shouldGetProductsByPostBarcodesForJsonWithFiltersExceptStroke() {
        when(productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(Arrays.asList(BARCODE_1, BARCODE_2), "", COLOUR_CODE, ATTRIBUTE_REPLENISHMENT_METHOD_VALUE, BARCODE_TYPE)).thenReturn(ProductFactory.getProductsList());

        given().accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON).body(PRODUCT_POST_BODY)
                .when().post(BARCODES_PATH).then().statusCode(SC_OK)
                .assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON));
    }

    @Test
    public void shouldGetProductsByPostBarcodesForJsonWithFiltersColourCodeAndBarcodeType() {
        when(productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(Arrays.asList(BARCODE_1, BARCODE_2), "", COLOUR_CODE, "", BARCODE_TYPE)).thenReturn(ProductFactory.getProductsList());

        given().accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON).body(PRODUCT_POST_BODY)
                .when().post(BARCODES_PATH).then().statusCode(SC_OK)
                .assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON));
    }

    @Test
    public void shouldGetProductsByPostBarcodesForJsonWithFiltersRMAndBarcodeType() {
        when(productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(Arrays.asList(BARCODE_1, BARCODE_2), "", "", ATTRIBUTE_REPLENISHMENT_METHOD_VALUE, BARCODE_TYPE)).thenReturn(ProductFactory.getProductsList());

        given().accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON).body(PRODUCT_POST_BODY)
                .when().post(BARCODES_PATH).then().statusCode(SC_OK)
                .assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON));
    }

    @Test
    public void shouldGetProductsByPostBarcodesForJsonWithFiltersStrokeAndColourCode() {
        when(productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(Arrays.asList(BARCODE_1, BARCODE_2), STROKE, COLOUR_CODE, "", "")).thenReturn(ProductFactory.getProductsList());

        given().accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON).body(PRODUCT_POST_BODY)
                .when().post(BARCODES_PATH).then().statusCode(SC_OK)
                .assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON));
    }

    @Test
    public void shouldGetProductsByPostBarcodesForJsonWithFiltersStrokeAndRM() {
        when(productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(Arrays.asList(BARCODE_1, BARCODE_2), STROKE, "", ATTRIBUTE_REPLENISHMENT_METHOD_VALUE, "")).thenReturn(ProductFactory.getProductsList());

        given().accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON).body(PRODUCT_POST_BODY)
                .when().post(BARCODES_PATH).then().statusCode(SC_OK)
                .assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON));
    }

    @Test
    public void shouldGetProductsByPostBarcodesForJsonWithFiltersColourCodeAndRM() {
        when(productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(Arrays.asList(BARCODE_1, BARCODE_2), "", COLOUR_CODE, ATTRIBUTE_REPLENISHMENT_METHOD_VALUE, "")).thenReturn(ProductFactory.getProductsList());

        given().accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON).body(PRODUCT_POST_BODY)
                .when().post(BARCODES_PATH).then().statusCode(SC_OK)
                .assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON));
    }

    @Test
    public void shouldGetProductsByPostBarcodesForJsonWithOnlyStrokeFilter() {
        when(productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(Arrays.asList(BARCODE_1, BARCODE_2), STROKE, "", "", "")).thenReturn(ProductFactory.getProductsList());

        given().accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON).body(PRODUCT_POST_BODY)
                .when().post(BARCODES_PATH).then().statusCode(SC_OK)
                .assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON));
    }

    @Test
    public void shouldGetProductsByPostBarcodesForJsonWithOnlyColourCodeFilter() {
        when(productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(Arrays.asList(BARCODE_1, BARCODE_2), "", COLOUR_CODE, "", "")).thenReturn(ProductFactory.getProductsList());

        given().accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON).body(PRODUCT_POST_BODY)
                .when().post(BARCODES_PATH).then().statusCode(SC_OK)
                .assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON));
    }

    @Test
    public void shouldGetProductsByPostBarcodesForJsonWithOnlyRMFilter() {
        when(productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(Arrays.asList(BARCODE_1, BARCODE_2), "", "", ATTRIBUTE_REPLENISHMENT_METHOD_VALUE, "")).thenReturn(ProductFactory.getProductsList());

        given().accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON).body(PRODUCT_POST_BODY)
                .when().post(BARCODES_PATH).then().statusCode(SC_OK)
                .assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON));
    }

    @Test
    public void shouldGetProductsByPostBarcodesForJsonWithOnlyBarcodeTypeFilter() {
        when(productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(Arrays.asList(BARCODE_1, BARCODE_2), "", "", "", BARCODE_TYPE)).thenReturn(ProductFactory.getProductsList());

        given().accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON).body(PRODUCT_POST_BODY)
                .when().post(BARCODES_PATH).then().statusCode(SC_OK)
                .assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON));
    }

    @Test
    public void shouldGetUNsupportedMediaTypeForGetProductsByPostBarcodesForXml() {
        when(productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(Arrays.asList(BARCODE_1, BARCODE_2), "", "", "", "")).thenReturn(ProductFactory.getProductsList());

        given().accept(MediaType.APPLICATION_XML_VALUE)
                .contentType(ContentType.XML).body("<barcodes>\n"
                + "    <barcode>1234</barcode>\n"
                + "    <barcode>5678</barcode>\n"
                + "</barcodes>")
                .when().post(BARCODES_PATH).then().statusCode(SC_UNSUPPORTED_MEDIA_TYPE);
    }

    @Test
    public void shouldGetProductsByPostItemIdsForJson() {
        when(productService.getProductListingByAttributeWithOptionalFilter(pageRequest, ATTRIBUTE_HIERARCHY_LEVEL_8, Arrays.asList(HIERARCHY_LEVEL_8_1, HIERARCHY_LEVEL_8_2), ATTRIBUTE_STROKE_NUMBER, "", ATTRIBUTE_REPLENISHMENT_METHOD, "")).thenReturn(pagedProductList);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON)
                .queryParam(PARAMETER_PAGE_NO, PAGE_NO)
                .queryParam(PARAMETER_PAGE_SIZE, PAGE_SIZE)
                .body(JSON_HIERARCHY_LEVEL_8_LIST_START + HIERARCHY_LEVEL_8_1 + JSON_LIST_SEPARATOR + HIERARCHY_LEVEL_8_2 + JSON_LIST_OBJECT_END)
                .when()
                .post(LISTINGS_HIERARCHY_LEVEL_8_PATH)
                .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_LISTING_PAGED_200_SCHEMA_JSON));
    }

    @Test
    public void shouldNotGetProductsByPostItemIdsForXml() {
        when(productService.getProductListingByAttributeWithOptionalFilter(pageRequest, ATTRIBUTE_HIERARCHY_LEVEL_8, Arrays.asList(HIERARCHY_LEVEL_8_1, HIERARCHY_LEVEL_8_2), ATTRIBUTE_STROKE_NUMBER, "", ATTRIBUTE_REPLENISHMENT_METHOD, "")).thenReturn(pagedProductList);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.XML)
                .queryParam(PARAMETER_PAGE_NO, PAGE_NO)
                .queryParam(PARAMETER_PAGE_SIZE, PAGE_SIZE)
                .body(HIERARCHY_XML)
                .when()
                .post(LISTINGS_HIERARCHY_LEVEL_8_PATH)
                .then()
                .statusCode(SC_UNSUPPORTED_MEDIA_TYPE);
    }


    @Test
    public void shouldGetProductsByPostHierarchyLevel8ValuesAndStrokeForJson() {
        when(productService.getProductListingByAttributeWithOptionalFilter(pageRequest, ATTRIBUTE_HIERARCHY_LEVEL_8, Arrays.asList(HIERARCHY_LEVEL_8_1, HIERARCHY_LEVEL_8_2), ATTRIBUTE_STROKE_NUMBER, STROKE, ATTRIBUTE_REPLENISHMENT_METHOD, "")).thenReturn(pagedProductList);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON)
                .queryParam(PARAMETER_STROKE, STROKE)
                .queryParam(PARAMETER_PAGE_NO, PAGE_NO)
                .queryParam(PARAMETER_PAGE_SIZE, PAGE_SIZE)
                .body(JSON_HIERARCHY_LEVEL_8_LIST_START + HIERARCHY_LEVEL_8_1 + JSON_LIST_SEPARATOR + HIERARCHY_LEVEL_8_2 + JSON_LIST_OBJECT_END)
                .when()
                .post(LISTINGS_HIERARCHY_LEVEL_8_PATH)
                .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_LISTING_PAGED_200_SCHEMA_JSON));
    }

    @Test
    public void shouldNotGetProductsByPostItemIdsAndStrokeForXml() {
        when(productService.getProductListingByAttributeWithOptionalFilter(pageRequest, ATTRIBUTE_HIERARCHY_LEVEL_8, Arrays.asList(HIERARCHY_LEVEL_8_1, HIERARCHY_LEVEL_8_2), ATTRIBUTE_STROKE_NUMBER, STROKE, ATTRIBUTE_REPLENISHMENT_METHOD, "")).thenReturn(pagedProductList);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.XML)
                .queryParam(PARAMETER_STROKE, STROKE)
                .queryParam(PARAMETER_PAGE_NO, PAGE_NO)
                .queryParam(PARAMETER_PAGE_SIZE, PAGE_SIZE)
                .body(HIERARCHY_XML)
                .when()
                .post(LISTINGS_HIERARCHY_LEVEL_8_PATH)
                .then()
                .statusCode(SC_UNSUPPORTED_MEDIA_TYPE);
    }


    @Test
    public void shouldGetListingsByPostStrokeNumbersForJson() {
        when(productService.getProductListingByAttributeWithOptionalFilter(pageRequest, ATTRIBUTE_STROKE_NUMBER, Arrays.asList(STROKE, STROKE_2), ATTRIBUTE_COLOUR_CODE, "", ATTRIBUTE_REPLENISHMENT_METHOD, "")).thenReturn(pagedProductList);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON)
                .queryParam(PARAMETER_PAGE_NO, PAGE_NO)
                .queryParam(PARAMETER_PAGE_SIZE, PAGE_SIZE)
                .body(STROKE_NUMBER_LIST_JSON)
                .when()
                .post(LISTINGS_STROKE_NUMBER_PATH)
                .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_LISTING_PAGED_200_SCHEMA_JSON));
    }

    @Test
    public void shouldGetProductsGroupedByStrokeNumberForHierarchyLevel8() {
        when(productService.getGroupsByGroupingWithAttributeWithOptionalFilter(ATTRIBUTE_STROKE_NUMBER, "", ATTRIBUTE_HIERARCHY_LEVEL_8, Arrays.asList(HIERARCHY_LEVEL_8_1, HIERARCHY_LEVEL_8_2), ATTRIBUTE_STROKE_NUMBER, "", ATTRIBUTE_REPLENISHMENT_METHOD, "")).thenReturn(groupList);

        ArrayList<String> stroke = new ArrayList<>(Arrays.asList(ATTRIBUTE_STROKE_NUMBER));

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON)
                .queryParam(PARAMETER_GROUPING, stroke)
                .queryParam(PARAMETER_PAGE_NO, PAGE_NO)
                .queryParam(PARAMETER_PAGE_SIZE, PAGE_SIZE)
                .body(JSON_HIERARCHY_LEVEL_8_LIST_START + HIERARCHY_LEVEL_8_1 + JSON_LIST_SEPARATOR + HIERARCHY_LEVEL_8_2 + JSON_LIST_OBJECT_END)
                .when()
                .post(DETAILS_HIERARCHYLEVEL8_VALUES_PATH)
                .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_POST_ITEM_IDS_GROUP_200_SCHEMA_JSON))
                .header("Content-Type", equalToCompressingWhiteSpace("application/x-group-stroke+json"));
    }



    @Test
    public void shouldGetProductsGroupedByStrokeNumberAndColourCodeForHierarchyLevel8() {
        when(productService.getGroupsByGroupingWithAttributeWithOptionalFilter(ATTRIBUTE_STROKE_NUMBER, ATTRIBUTE_COLOUR_CODE, ATTRIBUTE_HIERARCHY_LEVEL_8, Arrays.asList(HIERARCHY_LEVEL_8_1, HIERARCHY_LEVEL_8_2),
                ATTRIBUTE_STROKE_NUMBER, "", ATTRIBUTE_REPLENISHMENT_METHOD, "")).thenReturn(groupList);
        ArrayList<String> strokeColour = new ArrayList<>(Arrays.asList(ATTRIBUTE_STROKE_NUMBER, ATTRIBUTE_COLOUR_CODE));

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON)
                .queryParam(PARAMETER_GROUPING, strokeColour)
                .queryParam(PARAMETER_PAGE_NO, PAGE_NO)
                .queryParam(PARAMETER_PAGE_SIZE, PAGE_SIZE)
                .body(JSON_HIERARCHY_LEVEL_8_LIST_START + HIERARCHY_LEVEL_8_1 + JSON_LIST_SEPARATOR + HIERARCHY_LEVEL_8_2 + JSON_LIST_OBJECT_END)
                .when()
                .post(DETAILS_HIERARCHYLEVEL8_VALUES_PATH)
                .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_POST_ITEM_IDS_GROUP_200_SCHEMA_JSON))
                .header("Content-Type", equalToCompressingWhiteSpace("application/x-group-stroke-colour+json"));
    }

    @Test
    public void shouldGetProductsGroupedByParentProductIdForHierarchyLevel8() {
        when(productService.getGroupsByGroupingWithAttributeWithOptionalFilter(ATTRIBUTE_PARENT_PRODUCT_ID, "", ATTRIBUTE_HIERARCHY_LEVEL_8, Arrays.asList(HIERARCHY_LEVEL_8_1, HIERARCHY_LEVEL_8_2), ATTRIBUTE_STROKE_NUMBER, "", ATTRIBUTE_REPLENISHMENT_METHOD, "")).thenReturn(groupList);

        ArrayList<String> parentProduct = new ArrayList<>(Arrays.asList(ATTRIBUTE_PARENT_PRODUCT_ID));

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON)
                .queryParam(PARAMETER_GROUPING, parentProduct)
                .queryParam(PARAMETER_PAGE_NO, PAGE_NO)
                .queryParam(PARAMETER_PAGE_SIZE, PAGE_SIZE)
                .body(JSON_HIERARCHY_LEVEL_8_LIST_START + HIERARCHY_LEVEL_8_1 + JSON_LIST_SEPARATOR + HIERARCHY_LEVEL_8_2 + JSON_LIST_OBJECT_END)
                .when()
                .post(DETAILS_HIERARCHYLEVEL8_VALUES_PATH)
                .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_POST_ITEM_IDS_GROUP_200_SCHEMA_JSON))
                .header("Content-Type", equalToCompressingWhiteSpace("application/x-group-parentproduct+json"));
    }

    @Test
    public void shouldNotGetProductsGroupedByWrongGrouping() {
        when(productService.getGroupsByGroupingWithAttributeWithOptionalFilter("colourDesc", "", ATTRIBUTE_HIERARCHY_LEVEL_8, Arrays.asList(HIERARCHY_LEVEL_8_1, HIERARCHY_LEVEL_8_2), ATTRIBUTE_STROKE_NUMBER, "", ATTRIBUTE_REPLENISHMENT_METHOD, "")).thenReturn(groupList);

        ArrayList<String> colour = new ArrayList<>(Arrays.asList("colourDesc"));

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON)
                .queryParam(PARAMETER_GROUPING, colour)
                .queryParam(PARAMETER_PAGE_NO, PAGE_NO)
                .queryParam(PARAMETER_PAGE_SIZE, PAGE_SIZE)
                .body(JSON_HIERARCHY_LEVEL_8_LIST_START + HIERARCHY_LEVEL_8_1 + JSON_LIST_SEPARATOR + HIERARCHY_LEVEL_8_2 + JSON_LIST_OBJECT_END)
                .when()
                .post(DETAILS_HIERARCHYLEVEL8_VALUES_PATH)
                .then()
                .statusCode(SC_BAD_REQUEST);
    }


    @Test
    public void shouldGetListingsByPostStrokeNumbersAndColourCodesForJson() {
        when(productService.getProductListingByAttributeWithOptionalFilter(pageRequest, ATTRIBUTE_STROKE_NUMBER, Arrays.asList(STROKE, STROKE_2), ATTRIBUTE_COLOUR_CODE, COLOUR_CODE, ATTRIBUTE_REPLENISHMENT_METHOD, "")).thenReturn(pagedProductList);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON)
                .queryParam(PARAMETER_COLOUR_CODE, COLOUR_CODE)
                .queryParam(PARAMETER_PAGE_NO, PAGE_NO)
                .queryParam(PARAMETER_PAGE_SIZE, PAGE_SIZE)
                .body(STROKE_NUMBER_LIST_JSON)
                .when()
                .post(LISTINGS_STROKE_NUMBER_PATH)
                .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_LISTING_PAGED_200_SCHEMA_JSON));
    }

    @Test
    public void shouldNotGetListingsByPostStrokeNumbersForXml() {
        when(productService.getProductListingByAttributeWithOptionalFilter(pageRequest, ATTRIBUTE_STROKE_NUMBER, Arrays.asList(STROKE, STROKE_2), ATTRIBUTE_COLOUR_CODE, "", ATTRIBUTE_REPLENISHMENT_METHOD, "")).thenReturn(pagedProductList);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.XML)
                .queryParam(PARAMETER_STROKE, STROKE)
                .queryParam(PARAMETER_PAGE_NO, PAGE_NO)
                .queryParam(PARAMETER_PAGE_SIZE, PAGE_SIZE)
                .body(STROKE_NUMBER_LIST_XML)
                .when()
                .post(LISTINGS_STROKE_NUMBER_PATH)
                .then()
                .statusCode(SC_UNSUPPORTED_MEDIA_TYPE);
    }

    @Test
    public void shouldGetListingsByPostStrokeNumbersAndColourCodeForJson() {
        when(productService.getProductListingByAttributeWithOptionalFilter(pageRequest, ATTRIBUTE_STROKE_NUMBER, Arrays.asList(STROKE, STROKE_2), ATTRIBUTE_COLOUR_CODE, COLOUR_CODE, ATTRIBUTE_REPLENISHMENT_METHOD, "")).thenReturn(pagedProductList);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON)
                .queryParam(PARAMETER_COLOUR_CODE, COLOUR_CODE)
                .queryParam(PARAMETER_STROKE, STROKE)
                .queryParam(PARAMETER_PAGE_NO, PAGE_NO)
                .queryParam(PARAMETER_PAGE_SIZE, PAGE_SIZE)
                .body(STROKE_NUMBER_LIST_JSON)
                .when()
                .post(LISTINGS_STROKE_NUMBER_PATH)
                .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_LISTING_PAGED_200_SCHEMA_JSON));
    }

    @Test
    public void shouldGetProductsByPostBarcodesAndStrokeForJson() {
        when(productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(Arrays.asList(BARCODE_1, BARCODE_2), STROKE, "", "", "")).thenReturn(ProductFactory.getProductsList());

        given().accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON).body(PRODUCT_POST_BODY)
                .queryParam(PARAMETER_STROKE, STROKE)
                .when().post(BARCODES_PATH)
                .then().statusCode(SC_OK)
                .assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON));
    }

    @Test
    public void shouldGetUnsupportedMediaTypeForPostProductsByPostBarcodesAndStrokeForXml() {
        when(productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(Arrays.asList(BARCODE_1, BARCODE_2), STROKE, "", "", "")).thenReturn(ProductFactory.getProductsList());

        given().accept(MediaType.APPLICATION_XML_VALUE)
                .contentType(ContentType.XML).body("<barcodes>\n"
                + "    <barcode>1234</barcode>\n"
                + "    <barcode>5678</barcode>\n"
                + "</barcodes>")
                .queryParam(PARAMETER_STROKE, STROKE)
                .when().post(BARCODES_PATH).then().statusCode(SC_UNSUPPORTED_MEDIA_TYPE);
    }

    @Test
    public void shouldGetProductsByPostBarcodesAndColourCodeForJson() {
        when(productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(Arrays.asList(BARCODE_1, BARCODE_2), "", COLOUR_CODE, "", "")).thenReturn(ProductFactory.getProductsList());

        given().accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON).body(PRODUCT_POST_BODY)
                .queryParam(PARAMETER_COLOUR_CODE, COLOUR_CODE)
                .when().post(BARCODES_PATH).then().statusCode(SC_OK)
                .assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON));
    }

    @Test
    public void shouldGetUnsupportedMediaTypeForPostProductsByPostBarcodesAndColourCodeForXml() {
        when(productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(Arrays.asList(BARCODE_1, BARCODE_2), "", COLOUR_CODE, "", "")).thenReturn(ProductFactory.getProductsList());

        given().accept(MediaType.APPLICATION_XML_VALUE)
                .contentType(ContentType.XML).body("<barcodes>\n"
                + "    <barcode>1234</barcode>\n"
                + "    <barcode>5678</barcode>\n"
                + "</barcodes>")
                .queryParam(PARAMETER_COLOUR_CODE, COLOUR_CODE)
                .when().post(BARCODES_PATH).then().statusCode(SC_UNSUPPORTED_MEDIA_TYPE);
    }

    @Test
    public void shouldGetProductsByPostBarcodesAndStrokeAndColourCodeForJson() {
        when(productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(Arrays.asList(BARCODE_1, BARCODE_2), STROKE, COLOUR_CODE, "", "")).thenReturn(ProductFactory.getProductsList());

        given().accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON).body(PRODUCT_POST_BODY)
                .queryParam(PARAMETER_STROKE, STROKE)
                .queryParam(PARAMETER_COLOUR_CODE, COLOUR_CODE)
                .when().post(BARCODES_PATH).then().statusCode(SC_OK)
                .assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON));
    }

    @Test
    public void shouldNotGetProductsByPostBarcodesAndStrokeAndColourCodeForXml() {
        when(productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(Arrays.asList(BARCODE_1, BARCODE_2), STROKE, COLOUR_CODE, "", "")).thenReturn(ProductFactory.getProductsList());

        given().accept(MediaType.APPLICATION_XML_VALUE)
                .contentType(ContentType.XML).body("<barcodes>\n"
                + "    <barcode>1234</barcode>\n"
                + "    <barcode>5678</barcode>\n"
                + "</barcodes>")
                .queryParam(PARAMETER_STROKE, STROKE)
                .queryParam(PARAMETER_COLOUR_CODE, COLOUR_CODE)
                .when().post(BARCODES_PATH).then().statusCode(SC_UNSUPPORTED_MEDIA_TYPE);
    }

    @Test
    public void shouldGetProductsByPostProductIdsAndStrokeForJson() {
        when(productService.getProductsByProductIdsFilterStrokeColourCodeAndReplenishmentMethod(Arrays.asList(PRODUCT_ID, PRODUCT_ID_2), STROKE, "", "")).thenReturn(ProductFactory.getProductsList());

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON)
                .queryParam(PARAMETER_STROKE, STROKE)
                .body(TWO_PRODUCT_IDS_LIST_JSON)
                .when()
                .post(IDS_PATH)
                .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON));
    }

    @Test
    public void shouldGetUnsupportedMediaTypeForProductsByPostProductIdsAndStrokeForXml() {
        when(productService.getProductsByProductIdsFilterStrokeColourCodeAndReplenishmentMethod(Arrays.asList(PRODUCT_ID, PRODUCT_ID_2), STROKE, "", "")).thenReturn(ProductFactory.getProductsList());

        given().accept(MediaType.APPLICATION_XML_VALUE)
                .contentType(ContentType.XML).body(PRODUCT_IDS_INPUT_XML)
                .queryParam(PARAMETER_STROKE, STROKE)
                .when().post(IDS_PATH).then().statusCode(SC_UNSUPPORTED_MEDIA_TYPE);
    }

    @Test
    public void shouldGetProductsByPostProductIdsAndColourCodeForJson() {
        when(productService.getProductsByProductIdsFilterStrokeColourCodeAndReplenishmentMethod(Arrays.asList(PRODUCT_ID, PRODUCT_ID_2), "", COLOUR_CODE, "")).thenReturn(ProductFactory.getProductsList());

        given().accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON).body(TWO_PRODUCT_IDS_LIST_JSON)
                .queryParam(PARAMETER_COLOUR_CODE, COLOUR_CODE)
                .when().post(IDS_PATH).then().statusCode(SC_OK)
                .assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON));
    }

    @Test
    public void shouldGetUnsupportedMediaTypeForPostProductsByPostProductIdsAndColourCodeForXml() {
        when(productService.getProductsByProductIdsFilterStrokeColourCodeAndReplenishmentMethod(Arrays.asList(PRODUCT_ID, PRODUCT_ID_2), "", COLOUR_CODE, "")).thenReturn(ProductFactory.getProductsList());

        given().accept(MediaType.APPLICATION_XML_VALUE)
                .contentType(ContentType.XML).body(PRODUCT_IDS_INPUT_XML)
                .queryParam(PARAMETER_COLOUR_CODE, COLOUR_CODE)
                .when().post(IDS_PATH).then().statusCode(SC_UNSUPPORTED_MEDIA_TYPE);
    }

    @Test
    public void shouldGetProductsByPostProductIdsAndStrokeAndColourCodeForJson() {
        when(productService.getProductsByProductIdsFilterStrokeColourCodeAndReplenishmentMethod(Arrays.asList(PRODUCT_ID, PRODUCT_ID_2), STROKE, COLOUR_CODE, "")).thenReturn(ProductFactory.getProductsList());

        given().accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON).body(TWO_PRODUCT_IDS_LIST_JSON)
                .queryParam(PARAMETER_STROKE, STROKE)
                .queryParam(PARAMETER_COLOUR_CODE, COLOUR_CODE)
                .when().post(IDS_PATH).then().statusCode(SC_OK)
                .assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON));
    }

    @Test
    public void shouldGetUnsupportedMediaTypeForProductsByPostProductIdsAndStrokeAndColourCodeForXml() {
        when(productService.getProductsByProductIdsFilterStrokeColourCodeAndReplenishmentMethod(Arrays.asList(PRODUCT_ID, PRODUCT_ID_2), STROKE, COLOUR_CODE, "")).thenReturn(ProductFactory.getProductsList());

        given().accept(MediaType.APPLICATION_XML_VALUE)
                .contentType(ContentType.XML).body(PRODUCT_IDS_INPUT_XML)
                .queryParam(PARAMETER_STROKE, STROKE)
                .queryParam(PARAMETER_COLOUR_CODE, COLOUR_CODE)
                .when().post(IDS_PATH).then().statusCode(SC_UNSUPPORTED_MEDIA_TYPE);
    }

    @Test
    public void shouldGetProductIdsGroupedByStrokeByPostHierarchyLevel8ValuesForJson() {
        shouldGetProductIdsGroupedByGroupingByPostHierarchyLevel8ValuesForJsonSuccess(ATTRIBUTE_STROKE_NUMBER, "", groupList);
    }

    @Test
    public void shouldGetProductIdsGroupedByParentProductIdByPostHierarchyLevel8ValuesForJson() {
        shouldGetProductIdsGroupedByGroupingByPostHierarchyLevel8ValuesForJsonSuccess(ATTRIBUTE_PARENT_PRODUCT_ID, "", groupList);
    }

    @Test
    public void shouldGetProductIdsGroupedByParentProductIdByPostHierarchyLevel8ValuesWithOptionalStrokeNumberFilterForJson() {
        shouldGetProductIdsGroupedByGroupingByPostHierarchyLevel8ValuesForJsonSuccess(ATTRIBUTE_PARENT_PRODUCT_ID, STROKE, groupList);
    }

    @Test
    public void shouldGetProductIdsGroupedByColourCodeAndStrokeNumberByPostHierarchyLevel8ValuesForJson() {
        shouldGetProductIdsGroupedByGroupingByPostHierarchyLevel8ValuesForJsonSuccess(ATTRIBUTE_COLOUR_CODE, "", nestedGroupList);
    }

    @Test
    public void shouldGet400ForProductIdsGroupedByUnsupportedGroupByPostItemIdsForJson() {
        shouldGetProductIdsGroupedByGroupingByPostHierarchyLevel8ValuesForJsonFailure(ATTRIBUTE_WEIGHT, "");
    }

    @Test
    public void shouldGet500ForDatabaseException() {
        when(productService.getProductByProductId(anyString())).thenThrow(new MongoException("test mongo exception"));

        given()
                .accept(APPLICATION_JSON_VALUE)
                .when()
                .get(SINGLE_RESOURCE_PATH)
                .then()
                .statusCode(SC_INTERNAL_SERVER_ERROR)
                .body(matchesJsonSchemaInClasspath("contract/raml/common/common-error-response.schema.json"));
    }


    @Test
    public void shouldGetProductIdsGroupedByStrokeByPostStrokeNumbersForJson() {
        shouldGetProductIdsGroupedByGroupingByPostStrokeNumbersForJsonSuccess(ATTRIBUTE_STROKE_NUMBER, "", groupList);
    }



    @Test
    public void shouldGetProductIdsGroupedByParentProductIdByPostStrokeNumbersForJson() {
        shouldGetProductIdsGroupedByGroupingByPostStrokeNumbersForJsonSuccess(ATTRIBUTE_PARENT_PRODUCT_ID, "", groupList);
    }

    @Test
    public void shouldGetProductIdsGroupedByParentProductIdByPostStrokeNumbersWithOptionalColourCodeFilterForJson() {
        shouldGetProductIdsGroupedByGroupingByPostStrokeNumbersForJsonSuccess(ATTRIBUTE_PARENT_PRODUCT_ID, COLOUR_CODE, groupList);
    }

    @Test
    public void shouldGetProductIdsGroupedByColourCodeAndStrokeNumberByPostStrokeNumbersForJson() {
        shouldGetProductIdsGroupedByGroupingByPostStrokeNumbersForJsonSuccess(ATTRIBUTE_COLOUR_CODE, "", nestedGroupList);
    }

    @Test
    public void shouldGet400ForProductIdsGroupedByUnsupportedGroupByPostStrokeNumbersForJson() {
        shouldGetProductIdsGroupedByGroupingByPostStrokeNumbersForJsonFailure(ATTRIBUTE_WEIGHT, "");
    }

    private void shouldGetProductIdsGroupedByGroupingByPostHierarchyLevel8ValuesForJsonSuccess(final String grouping, final String filterValue, final GroupList groupList) {
        groupingByHierarchyLevel8(filterValue);
        shouldGetProductIdsGroupedByGroupingByPostAttributeForJsonSuccess(grouping, filterValue, groupList, HIERARCHY_LEVEL_8_1, HIERARCHY_LEVEL_8_2);
    }

    private void shouldGetProductIdsGroupedByGroupingByPostHierarchyLevel8ValuesForJsonFailure(final String grouping, final String filterValue) {
        groupingByHierarchyLevel8(filterValue);
        shouldGetProductIdsGroupedByGroupingByPostAttributeForJsonFailure(grouping, filterValue, HIERARCHY_LEVEL_8_1, HIERARCHY_LEVEL_8_2);
    }

    private void shouldGetProductIdsGroupedByGroupingByPostStrokeNumbersForJsonSuccess(final String grouping, final String filterValue, final GroupList groupList) {
        groupingByStrokeNumber(filterValue);
        shouldGetProductIdsGroupedByGroupingByPostAttributeForJsonSuccess(grouping, filterValue, groupList, STROKE, STROKE_2);
    }

    private void shouldGetProductIdsGroupedByGroupingByPostStrokeNumbersForJsonFailure(final String grouping, final String filterValue) {
        groupingByStrokeNumber(filterValue);
        shouldGetProductIdsGroupedByGroupingByPostAttributeForJsonFailure(grouping, filterValue, STROKE, STROKE_2);
    }

    private void groupingByHierarchyLevel8(final String filterValue) {
        withRequest(REQUEST_PATH, GROUPED_PRODUCT_IDS_PATH_HIERARCHY_LEVEL_8);
        withRequest(REQUEST_ATTRIBUTE, ATTRIBUTE_HIERARCHY_LEVEL_8);
        withRequest(REQUEST_FILTER, ATTRIBUTE_STROKE_NUMBER);
        withRequest(REQUEST_BODY, JSON_HIERARCHY_LEVEL_8_LIST_START + HIERARCHY_LEVEL_8_1 + JSON_LIST_SEPARATOR + HIERARCHY_LEVEL_8_2 + JSON_LIST_OBJECT_END);

        withParameter(PARAMETER_STROKE, filterValue);
    }

    private void groupingByStrokeNumber(final String filterValue) {
        withRequest(REQUEST_PATH, GROUPED_PRODUCT_IDS_PATH_STROKE_NUMBER);
        withRequest(REQUEST_ATTRIBUTE, ATTRIBUTE_STROKE_NUMBER);
        withRequest(REQUEST_FILTER, ATTRIBUTE_COLOUR_CODE);
        withRequest(REQUEST_BODY, JSON_STROKE_NUMBER_LIST_START + STROKE + JSON_LIST_SEPARATOR + STROKE_2 + JSON_LIST_OBJECT_END);

        withParameter(PARAMETER_COLOUR_CODE, filterValue);
    }

    private void shouldGetProductIdsGroupedByGroupingByPostAttributeForJsonSuccess(final String grouping, final String filterValue, final GroupList groupList, final String... attributeValues) {
        when(productService.getGroupsByGroupingWithAttributeWithOptionalFilter(grouping, "", request.get(REQUEST_ATTRIBUTE), Arrays.asList(attributeValues), request.get(REQUEST_FILTER), filterValue, "", "")).thenReturn(groupList);
        groupingForJson(grouping);

        postAndExpectSuccessJson();
    }


    private void shouldGetProductIdsGroupedByGroupingByPostAttributeForJsonFailure(final String grouping, final String filterValue, final String... attributeValues) {
        when(productService.getGroupsByGroupingWithAttributeWithOptionalFilter(grouping, "", request.get(REQUEST_ATTRIBUTE), Arrays.asList(attributeValues), request.get(REQUEST_FILTER), filterValue, "", "")).thenThrow(new ValidationException(ATTRIBUTE_WEIGHT + " is not supported."));
        groupingForJson(grouping);

        postAndExpectBadRequestJson();
    }

    private void groupingForJson(final String grouping) {
        withRequest(REQUEST_CONTENT_TYPE, REQUEST_CONTENT_TYPE_JSON);

        withParameter(PARAMETER_GROUPING, grouping);
    }

    private void withRequest(final String key, final String value) {
        request.put(key, value);
    }

    private void withParameter(final String key, final String value) {
        parameters.put(key, value);
    }

    private void expect(final String key, final String value) {
        expected.put(key, value);
    }

    private void postAndExpectSuccessJson() {
        expect(EXPECTED_SCHEMA, CONTRACT_RAML_RESPONSES_POST_ITEM_IDS_GROUP_200_SCHEMA_JSON);
        postAndExpectResponseJson(SC_OK);
    }

    private void postAndExpectBadRequestJson() {
        expect(EXPECTED_SCHEMA, CONTRACT_RAML_RESPONSES_ERROR_SCHEMA_JSON);
        postAndExpectResponseJson(SC_BAD_REQUEST);
    }

    private void postAndExpectResponseJson(final int statusCode) {
        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(request.get(REQUEST_CONTENT_TYPE))
                .queryParams(parameters)
                .body(request.get(REQUEST_BODY))
                .when()
                .post(request.get(REQUEST_PATH))
                .then()
                .statusCode(statusCode)
                .body(matchesJsonSchemaInClasspath(expected.get(EXPECTED_SCHEMA)));
    }

    @Test
    public void shouldGetProductsByPostIdsForJson() {
        when(productService.getProductByAttribute("productId", Arrays.asList(new String[] {BARCODE_1, BARCODE_2}))).thenReturn(ProductFactory.getProductsList());

        given().accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON).body(TWO_PRODUCT_IDS_LIST_JSON)
                .when().post(IDS_PATH).then().statusCode(SC_OK)
                .assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON));
    }

    @Test
    public void shouldGetProductsByMaxPostIdsForJson() {
        when(productService.getProductByAttribute(PARAMETER_PRODUCT_ID, Arrays.asList(new String[] {BARCODE_1, BARCODE_2}))).thenReturn(ProductFactory.getProductsList());

        given().accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON).body("{" + PRODUCT_ID1 + ": [\"1234\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\", "
                + "\"1234\", \"5678\", \"1234\", \"5678\", \"1234\",\"1234\", \"5678\", \"1234\", \"5678\", "
                + "\"1234\", \"5678\", \"1234\", \"5678\",\"1234\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\",\"1234\", \"5678\", "
                + "\"1234\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\",\"1234\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\",\"1234\", \"5678\", "
                + "\"1234\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\",\"1234\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\",\"1234\", \"5678\", "
                + "\"1234\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\", "
                + "\"1234\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\", \"1234\", \"5678\", \"1234\", "
                + "\"5678\", \"1234\", \"5678\", \"1234\", \"5678\"]}")
                .when().post(IDS_PATH).then().statusCode(SC_OK)
                .assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON));
    }

    @Test
    public void shouldGetUnsupportedMediaTypeForGetProductsByPostIdsForXml() {
        when(productService.getProductsByProductIdsFilterStrokeColourCodeAndReplenishmentMethod(Arrays.asList(PRODUCT_ID, PRODUCT_ID_2), "", "", "")).thenReturn(ProductFactory.getProductsList());

        given().accept(MediaType.APPLICATION_XML_VALUE)
                .contentType(ContentType.XML).body(PRODUCT_IDS_INPUT_XML)
                .when().post(IDS_PATH).then().statusCode(SC_UNSUPPORTED_MEDIA_TYPE);
    }

    @Test
    public void shouldGetProductsByHierarchyLevel8WithoutOptionalFields() {
        when(productService.getProductListingByAttributeWithOptionalFilter(ATTRIBUTE_HIERARCHY_LEVEL_8, Arrays.asList(HIERARCHY_LEVEL_8_1, HIERARCHY_LEVEL_8_2), ATTRIBUTE_STROKE_NUMBER, "", ATTRIBUTE_REPLENISHMENT_METHOD, "")).thenReturn(ProductFactory.getProductListNoPage());

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON)
                .queryParam(PARAMETER_PAGE_NO, PAGE_NO)
                .queryParam(PARAMETER_PAGE_SIZE, PAGE_SIZE)
                .body(JSON_HIERARCHY_LEVEL_8_LIST_START + HIERARCHY_LEVEL_8_1 + JSON_LIST_SEPARATOR + HIERARCHY_LEVEL_8_2 + JSON_LIST_OBJECT_END)
                .when()
                .post(DETAILS_HIERARCHYLEVEL8_VALUES_PATH)
                .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(GET_PRODUCTS_LISTING_200_SCHEMA_JSON));
    }

    @Test
    public void shouldNotGetProductsByHierarchyLevel8WithUnsupportedMediaType() {
        when(productService.getProductListingByAttributeWithOptionalFilter(ATTRIBUTE_HIERARCHY_LEVEL_8, Arrays.asList(HIERARCHY_LEVEL_8_1, HIERARCHY_LEVEL_8_2), ATTRIBUTE_STROKE_NUMBER, "", ATTRIBUTE_REPLENISHMENT_METHOD, "")).thenReturn(ProductFactory.getProductListNoPage());

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.XML)
                .queryParam(PARAMETER_PAGE_NO, PAGE_NO)
                .queryParam(PARAMETER_PAGE_SIZE, PAGE_SIZE)
                .body(HIERARCHY_XML)
                .when()
                .post(DETAILS_HIERARCHYLEVEL8_VALUES_PATH)
                .then()
                .statusCode(SC_UNSUPPORTED_MEDIA_TYPE);
    }

    @Test
    public void shouldGetProductsByHierarchyLevel8WithStroke() {
        when(productService.getProductListingByAttributeWithOptionalFilter(ATTRIBUTE_HIERARCHY_LEVEL_8, Arrays.asList(HIERARCHY_LEVEL_8_1, HIERARCHY_LEVEL_8_2), ATTRIBUTE_STROKE_NUMBER, STROKE, ATTRIBUTE_REPLENISHMENT_METHOD, "")).thenReturn(ProductFactory.getProductListNoPage());

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON)
                .queryParam(PARAMETER_PAGE_NO, PAGE_NO)
                .queryParam(PARAMETER_PAGE_SIZE, PAGE_SIZE)
                .queryParam(PARAMETER_STROKE, STROKE)
                .queryParam(PARAMETER_REPLENISHMENT, REPLENISHMENT)
                .body(JSON_HIERARCHY_LEVEL_8_LIST_START + HIERARCHY_LEVEL_8_1 + JSON_LIST_SEPARATOR + HIERARCHY_LEVEL_8_2 + JSON_LIST_OBJECT_END)
                .when()
                .post(DETAILS_HIERARCHYLEVEL8_VALUES_PATH)
                .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(GET_PRODUCTS_LISTING_200_SCHEMA_JSON));
    }



}
