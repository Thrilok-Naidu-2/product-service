package com.marksandspencer.product.controller;

import com.marksandspencer.product.domain.ProductPackListing;
import com.marksandspencer.product.exception.NoProductFoundException;
import com.marksandspencer.product.factory.ProductPackFactory;
import com.marksandspencer.product.service.ProductPackService;
import com.marksandspencer.product.service.impl.ProductPackServiceImpl;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.Before;
import org.junit.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static org.apache.http.HttpStatus.SC_NOT_FOUND;
import static org.apache.http.HttpStatus.SC_OK;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.eq;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

public class ProductPackControllerTest {

    private static final String PRODUCT_ID = "1235";

    private static final String PRODUCT_SERVICE_PATH = "/api/products/v1/";

    private static final String LISTING_PATH = PRODUCT_SERVICE_PATH + "packs/listing/id/" + PRODUCT_ID;

    private static final String PARAMETER_PAGE_NO = "page";

    private static final String PARAMETER_PAGE_SIZE = "size";

    private static final String CONTRACT_RAML_PATH = "contract/raml";

    private static final String CONTRACT_RAML_RESPONSES_PATH = CONTRACT_RAML_PATH + "/responses";

    private static final String CONTRACT_RAML_COMMON_PATH = CONTRACT_RAML_PATH + "/common";

    private static final String CONTRACT_RAML_RESPONSES_GET_PRODUCTS_LISTING_PAGED_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "/get-products-pack-listings-paging-200.schema.json";

    private static final String CONTRACT_RAML_RESPONSES_ERROR_SCHEMA_JSON = CONTRACT_RAML_COMMON_PATH + "/common-error-response.schema.json";

    private static final int PAGE_NO = 0;

    private static final int PAGE_SIZE = 2;

    private static final int PAGE_TOTAL_ELEMENTS = 10;

    private final PageImpl<ProductPackListing> defaultProductPackList = ProductPackFactory.getProductPackList();

    private final PageRequest pageRequest = new PageRequest(PAGE_NO, PAGE_SIZE);

    final PageImpl<ProductPackListing> pagedProductPackList = new PageImpl<>(defaultProductPackList.getContent(), pageRequest, PAGE_TOTAL_ELEMENTS);

    private final ProductPackService productPackService = mock(ProductPackServiceImpl.class);

    @Before
    public void setup() {
        final MockMvcBuilder mocMvcBuilder = MockMvcBuilders.standaloneSetup(new ProductPackController(productPackService)).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()).setControllerAdvice(new RestResponseEntityExceptionHandler());
        RestAssuredMockMvc.standaloneSetup(mocMvcBuilder);
    }

    @Test
    public void shouldGetPackListingByProductIdForJson() {
        when(productPackService.getProductPackByProductId(any(Pageable.class), eq(PRODUCT_ID))).thenReturn(defaultProductPackList);


        given()
                .accept(APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_PAGE_NO, PAGE_NO)
                .queryParam(PARAMETER_PAGE_SIZE, PAGE_SIZE)
        .when()
                .get(LISTING_PATH)
        .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_LISTING_PAGED_200_SCHEMA_JSON));

        verify(productPackService, times(1)).getProductPackByProductId(any(Pageable.class), eq(PRODUCT_ID));
    }

    @Test
    public void shouldGet404ForUnavailableProductByProductId() {
        when(productPackService.getProductPackByProductId(any(Pageable.class), eq(PRODUCT_ID))).thenThrow(new NoProductFoundException("No product pack for product ID " + PRODUCT_ID + " found."));

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
        .when()
                .get(LISTING_PATH)
        .then()
                .statusCode(SC_NOT_FOUND)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_ERROR_SCHEMA_JSON));
    }
}
