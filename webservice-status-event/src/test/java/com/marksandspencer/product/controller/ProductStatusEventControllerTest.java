package com.marksandspencer.product.controller;


import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductListing;
import com.marksandspencer.product.domain.ProductStatusEvent;
import com.marksandspencer.product.domain.projections.ProductWithBom;
import com.marksandspencer.product.domain.wrappers.response.GroupList;
import com.marksandspencer.product.exception.NoProductFoundException;
import com.marksandspencer.product.exception.ValidationException;
import com.marksandspencer.product.factory.ProductStatusEventFactory;
import com.marksandspencer.product.service.ProductStatusEventService;
import com.marksandspencer.product.service.impl.ProductStatusEventServiceImpl;
import com.mongodb.MongoException;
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
import java.util.HashMap;
import java.util.Map;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static org.apache.http.HttpStatus.SC_BAD_REQUEST;
import static org.apache.http.HttpStatus.SC_INTERNAL_SERVER_ERROR;
import static org.apache.http.HttpStatus.SC_NOT_FOUND;
import static org.apache.http.HttpStatus.SC_OK;
import static org.apache.http.HttpStatus.SC_UNSUPPORTED_MEDIA_TYPE;
import static org.apache.http.HttpStatus.SC_NOT_ACCEPTABLE;
import static org.hamcrest.Matchers.equalTo;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Matchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;


public class ProductStatusEventControllerTest {

	private static final String BARCODE_1 = "1234";

	private static final String PRODUCT_ID = BARCODE_1;

	private static final String PRODUCT_SERVICE_PATH = "/api/products/v1/";

	private static final String PRODUCT_SERVICE_PATH_BOM = "/api/products/v1/bom/";

	private static final String LISTING_PATH = PRODUCT_SERVICE_PATH + "listing";

	private static final String LISTINGS_HIERARCHY_LEVEL_8_PATH = LISTING_PATH + "/items";

	private static final String LISTINGS_STROKE_NUMBER_PATH = LISTING_PATH + "/strokes";

	private static final String SINGLE_RESOURCE_PATH = PRODUCT_SERVICE_PATH + "id/" + PRODUCT_ID;

	private static final String SINGLE_RESOURCE_PATH_BOM = PRODUCT_SERVICE_PATH_BOM + "id/" + PRODUCT_ID;

	private static final String SEARCH_PATH = PRODUCT_SERVICE_PATH + "search";

	private static final String DETAILS_PATH = PRODUCT_SERVICE_PATH + "details";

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

	private static final String STROKE_2 = "2245";

	private static final String COLOUR_CODE = "Y0";

	private static final String HIERARCHY_LEVEL_8_1 = "G8-T0441V";

	private static final String HIERARCHY_LEVEL_8_2 = "G8-T1440V";

	private static final String PRODUCT_POST_BODY = "{ \"barcodes\": [\"1234\", \"5678\"]}";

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

	public static final String TWO_PRODUCT_IDS_LIST_JSON = "{" + PRODUCT_ID1 + ": [\"1234\", \"5678\"]}";

	private final ProductStatusEvent defaultProduct = ProductStatusEventFactory.getProduct();

	private final ProductWithBom defaultProductBom = ProductStatusEventFactory.getProductBom();

	private final PageImpl<ProductListing> defaultProductList = ProductStatusEventFactory.getProductList();

	private final PageRequest pageRequest = new PageRequest(PAGE_NO, PAGE_SIZE);

	final PageImpl<ProductListing> pagedProductList = new PageImpl<>(defaultProductList.getContent(), pageRequest, PAGE_TOTAL_ELEMENTS);

	final GroupList groupList = ProductStatusEventFactory.getGroupList();

	final GroupList nestedGroupList = ProductStatusEventFactory.getNestedGroupList();

	private final ProductStatusEventService productStatusEventService = mock(ProductStatusEventServiceImpl.class);

	private final Map<String, String> request = new HashMap<>();

	private final Map<String, String> parameters = new HashMap<>();

	private final Map<String, String> expected = new HashMap<>();

	@Before
	public void setup() {
		final MockMvcBuilder mocMvcBuilder = MockMvcBuilders.standaloneSetup(new ProductStatusEventController(productStatusEventService)).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()).setControllerAdvice(new RestResponseEntityExceptionHandler());
		RestAssuredMockMvc.standaloneSetup(mocMvcBuilder);
	}

	@Test
	public void shouldGetProductByProductIdForJson() {
		when(productStatusEventService.getFirstProductStatusEventByProductIdAndStatus(PRODUCT_ID, "05")).thenReturn(defaultProduct);

		given()
				.accept(APPLICATION_JSON_VALUE)
				.when()
				.get(SINGLE_RESOURCE_PATH)
				.then()
				.statusCode(SC_OK)
				.body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCT_200_SCHEMA_JSON));
	}

}
