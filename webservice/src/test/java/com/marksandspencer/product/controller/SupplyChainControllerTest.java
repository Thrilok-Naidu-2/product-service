package com.marksandspencer.product.controller;


import com.marksandspencer.product.domain.projections.ProductWithDeliveryData;
import com.marksandspencer.product.domain.wrappers.response.ProductWithDeliveryDataList;
import com.marksandspencer.product.exception.NoProductFoundException;
import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.service.SupplyChainService;
import com.marksandspencer.product.service.impl.SupplyChainServiceImpl;
import io.restassured.http.ContentType;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.Before;
import org.junit.Test;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;
import java.util.List;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static org.apache.http.HttpStatus.SC_BAD_REQUEST;
import static org.apache.http.HttpStatus.SC_NOT_FOUND;
import static org.apache.http.HttpStatus.SC_OK;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;


public class SupplyChainControllerTest {

	private static final String BARCODE_1 = "1234";

	private static final String PRODUCT_ID = BARCODE_1;

    private static final String PRODUCT_ID_2 = "5678";

    private static final List<String> PRODUCT_IDS = Arrays.asList(PRODUCT_ID, PRODUCT_ID_2);

	private static final String PRODUCT_SERVICE_PATH = "/api/products/v1/context/supplychain";

	private static final String SINGLE_RESOURCE_PATH = PRODUCT_SERVICE_PATH + "/id/" + PRODUCT_ID;

	private static final String MULTIPLE_RESOURCE_PATH = PRODUCT_SERVICE_PATH + "/ids";

    public static final String PRODUCT_ID1 = " \"productId\"";

    public static final String TWO_PRODUCT_IDS_LIST_JSON = "{" + PRODUCT_ID1 + ": [\"1234\", \"5678\"]}";

    public static final String INVALID_PRODUCT_IDS_LIST_JSON = "{" + PRODUCT_ID1 + ": []}";

	private final SupplyChainService supplyChainService = mock(SupplyChainServiceImpl.class);

	private final ProductWithDeliveryData defaultDeliveryData = ProductFactory.getProductWithDeliveryData();

	private final ProductWithDeliveryDataList deliveryDataList = ProductFactory.getProductWithDeliveryDataList();

	private static final String CONTRACT_RAML_PATH = "contract/raml";

	private static final String CONTRACT_RAML_RESPONSES_PATH = CONTRACT_RAML_PATH + "/responses";

	private static final String CONTRACT_RAML_RESPONSES_GET_DELIVERY_DATA_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "/get-deliverydata-200.schema.json";

	private static final String CONTRACT_RAML_RESPONSES_GET_DELIVERY_DATA_LIST_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "/get-deliverydatalist-200.schema.json";

	private static final String CONTRACT_RAML_COMMON_PATH = CONTRACT_RAML_PATH + "/common";

	private static final String CONTRACT_RAML_RESPONSES_ERROR_SCHEMA_JSON = CONTRACT_RAML_COMMON_PATH + "/common-error-response.schema.json";


	@Before
	public void setup() {
		final MockMvcBuilder mocMvcBuilder = MockMvcBuilders.standaloneSetup(new SupplyChainController(supplyChainService)).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()).setControllerAdvice(new RestResponseEntityExceptionHandler());
		RestAssuredMockMvc.standaloneSetup(mocMvcBuilder);
	}

	@Test
	public void shouldGetProductByProductIdForJson() {
		when(supplyChainService.getDeliveryDataByProductId(PRODUCT_ID)).thenReturn(defaultDeliveryData);
		given()
				.accept(APPLICATION_JSON_VALUE)
				.when()
				.get(SINGLE_RESOURCE_PATH)
				.then()
				.statusCode(SC_OK)
				.body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_DELIVERY_DATA_200_SCHEMA_JSON));
	}


	@Test
	public void getNullProductDeliveryDataForInvalidProductId() {
		when(supplyChainService.getDeliveryDataByProductId(PRODUCT_ID)).thenThrow(new NoProductFoundException("No product with product ID " + PRODUCT_ID + " found."));
		given()
				.accept(MediaType.APPLICATION_JSON_VALUE)
				.when()
				.get(SINGLE_RESOURCE_PATH)
				.then()
				.statusCode(SC_NOT_FOUND)
				.body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_ERROR_SCHEMA_JSON));
	}

    @Test
	public void shouldGetDeliveryDataListByProductIdsJson() {
        when(supplyChainService.getDeliveryDataListByProductIds(PRODUCT_IDS)).thenReturn(deliveryDataList.getDeliveryDataList());
        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON)
                .body(TWO_PRODUCT_IDS_LIST_JSON)
                .when()
                .post(MULTIPLE_RESOURCE_PATH)
                .then()
                .statusCode(SC_OK)
                .assertThat()
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_DELIVERY_DATA_LIST_200_SCHEMA_JSON));
    }

    @Test
    public void getErrorResponseDeliveryDataListByProductIds() {
	    when(supplyChainService.getDeliveryDataListByProductIds(PRODUCT_IDS)).thenThrow(new NoProductFoundException("Products with ids " + PRODUCT_IDS + " could not be found."));
        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON)
                .body(TWO_PRODUCT_IDS_LIST_JSON)
                .when()
                .post(MULTIPLE_RESOURCE_PATH)
                .then()
                .statusCode(SC_NOT_FOUND)
                .assertThat()
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_ERROR_SCHEMA_JSON));
    }

    @Test
    public void getErrorInvalidRequestDeliveryDataListByProductIds() {
        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON)
                .body(INVALID_PRODUCT_IDS_LIST_JSON)
                .when()
                .post(MULTIPLE_RESOURCE_PATH)
                .then()
                .statusCode(SC_BAD_REQUEST)
                .assertThat()
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_ERROR_SCHEMA_JSON));
    }
}
