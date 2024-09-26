package com.marksandspencer.product.controller;


import com.marksandspencer.product.domain.ProductStatusEvent;
import com.marksandspencer.product.factory.ProductStatusEventFactory;
import com.marksandspencer.product.helper.Constant;
import com.marksandspencer.product.service.ProductStatusEventService;
import com.marksandspencer.product.service.impl.ProductStatusEventServiceImpl;
import io.restassured.http.ContentType;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static java.util.Arrays.asList;
import static org.apache.http.HttpStatus.SC_OK;
import static org.apache.http.HttpStatus.SC_UNSUPPORTED_MEDIA_TYPE;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.http.MediaType.APPLICATION_XML_VALUE;


public class ProductStatusEventControllerTest {

    private static final String PRODUCTID_1 = "1234";

    private static final String PRODUCTID_2 = "5123";

    private static final String PRODUCT_FIRSTLIVE_SERVICE_PATH = "/api/products/v1/firstlive/";

    private static final String SINGLE_RESOURCE_PATH = PRODUCT_FIRSTLIVE_SERVICE_PATH + "id/" + PRODUCTID_1;

    private static final String IDS_PATH = PRODUCT_FIRSTLIVE_SERVICE_PATH + "ids";

    public static final String PRODUCT_ID1 = " \"productId\"";

    public static final String TWO_PRODUCT_IDS_LIST_JSON = "{" + PRODUCT_ID1 + ": [\"1234\", \"5123\"]}";

    private static final String CONTRACT_RAML_PATH = "contract/raml";

    private static final String PARAMETER_PAGE_NO = "page";

    private static final String PARAMETER_PAGE_SIZE = "size";

    private static final int PAGE_NO = 0;

    private static final int PAGE_SIZE = 2;

    private static final String PRODUCT_SERVICE_PATH = "/api/products/v1/";

    private static final String LISTING_PATH = PRODUCT_SERVICE_PATH + "firstlive/listing";

    private static final String CONTRACT_RAML_RESPONSES_PATH = CONTRACT_RAML_PATH + "/responses";

    private static final String CONTRACT_RAML_RESPONSES_GET_PRODUCT_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "/get-product-status-200.schema.json";

    private static final String CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "/get-products-status-200.schema.json";

    private static final String CONTRACT_RAML_RESPONSES_GET_PRODUCTS_LISTING_PAGED_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "/get-products-firstlive-listings-paging-200.example.json";


    private static final String PRODUCT_IDS_INPUT_XML = "<products>\n"
            + "    <productId>1234</productId>\n"
            + "    <productId>5123</productId>\n"
            + "</products>";

    private final ProductStatusEvent defaultProduct = ProductStatusEventFactory.getProductStatusEvent();

    private final ProductStatusEventService productStatusEventService = mock(ProductStatusEventServiceImpl.class);

    @BeforeEach
    public void setup() {
        final MockMvcBuilder mocMvcBuilder = MockMvcBuilders.standaloneSetup(new ProductStatusEventController(productStatusEventService)).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()).setControllerAdvice(new RestResponseEntityExceptionHandler());
        RestAssuredMockMvc.standaloneSetup(mocMvcBuilder);
    }

    @Test
    public void shouldGetProductListingForJson() {
        when(productStatusEventService.getProductStatusEventListing(any(Pageable.class), anyString())).thenReturn(ProductStatusEventFactory.getProductStatusEventsListing());

        given()
                .accept(APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_PAGE_NO, PAGE_NO)
                .queryParam(PARAMETER_PAGE_SIZE, PAGE_SIZE)
                .when()
                .get(LISTING_PATH)
                .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_LISTING_PAGED_200_SCHEMA_JSON));

        verify(productStatusEventService, times(1)).getProductStatusEventListing(any(Pageable.class), anyString());
    }

    @Test
    public void shouldGetProductByProductIdForJson() {
        when(productStatusEventService.getFirstProductStatusEventByProductIdAndStatus(PRODUCTID_1, Constant.PRODUCT_LIVE_STATUS)).thenReturn(defaultProduct);

        given()
                .accept(APPLICATION_JSON_VALUE)
                .when()
                .get(SINGLE_RESOURCE_PATH)
                .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCT_200_SCHEMA_JSON));
    }

    @Test
    public void shouldGetProductsByPostProductIdsForJson() {
        when(productStatusEventService.getProductStatusEventsByProductIds(asList(PRODUCTID_1, PRODUCTID_2), Constant.PRODUCT_LIVE_STATUS)).thenReturn(ProductStatusEventFactory.getProductStatusEventsList());

        given().accept(APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON).body(TWO_PRODUCT_IDS_LIST_JSON)
                .when().post(IDS_PATH).then().statusCode(SC_OK)
                .assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON));
    }

    @Test
    public void shouldGetProductsByMaxPostProductIdsForJson() {
        when(productStatusEventService.getProductStatusEventsByProductIds(asList(PRODUCTID_1, PRODUCTID_2), Constant.PRODUCT_LIVE_STATUS)).thenReturn(ProductStatusEventFactory.getProductStatusEventsList());

        given().accept(APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON).body("{" + PRODUCT_ID1 + ": [\"1234\", \"5123\", \"1234\", \"5123\", \"1234\", \"5123\", "
                + "\"1234\", \"5123\", \"1234\", \"5123\", \"1234\",\"1234\", \"5123\", \"1234\", \"5123\", "
                + "\"1234\", \"5123\", \"1234\", \"5123\",\"1234\", \"5123\", \"1234\", \"5123\", \"1234\", \"5123\", \"1234\", \"5123\",\"1234\", \"5123\", "
                + "\"1234\", \"5123\", \"1234\", \"5123\", \"1234\", \"5123\",\"1234\", \"5123\", \"1234\", \"5123\", \"1234\", \"5123\", \"1234\", \"5123\",\"1234\", \"5123\", "
                + "\"1234\", \"5123\", \"1234\", \"5123\", \"1234\", \"5123\",\"1234\", \"5123\", \"1234\", \"5123\", \"1234\", \"5123\", \"1234\", \"5123\",\"1234\", \"5123\", "
                + "\"1234\", \"5123\", \"1234\", \"5123\", \"1234\", \"5123\", \"5123\", \"1234\", \"5123\", \"1234\", \"5123\", \"1234\", \"5123\", \"1234\", \"5123\", \"1234\", \"5123\", "
                + "\"1234\", \"5123\", \"1234\", \"5123\", \"1234\", \"5123\", \"1234\", \"5123\", \"1234\", \"5123\", \"1234\", \"5123\", \"1234\", \"5123\", \"1234\", \"5123\", \"1234\", "
                + "\"5123\", \"1234\", \"5123\", \"1234\", \"5123\"]}")
                .when().post(IDS_PATH).then().statusCode(SC_OK)
                .assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_200_SCHEMA_JSON));
    }

    @Test
    public void shouldGetUnsupportedMediaTypeForGetProductsByPostProductIdsForXml() {
        when(productStatusEventService.getProductStatusEventsByProductIds(asList(PRODUCTID_1, PRODUCTID_2), "")).thenReturn(ProductStatusEventFactory.getProductStatusEventsList());

        given().accept(APPLICATION_XML_VALUE)
                .contentType(ContentType.XML).body(PRODUCT_IDS_INPUT_XML)
                .when().post(IDS_PATH).then().statusCode(SC_UNSUPPORTED_MEDIA_TYPE);
    }

}
