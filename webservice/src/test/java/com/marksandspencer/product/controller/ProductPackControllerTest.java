package com.marksandspencer.product.controller;

import com.marksandspencer.product.domain.ProductPack;
import com.marksandspencer.product.domain.ProductPackListing;
import com.marksandspencer.product.factory.ProductPackFactory;
import com.marksandspencer.product.service.ProductPackService;
import com.marksandspencer.product.service.impl.ProductPackServiceImpl;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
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

    private static final String PRODUCT_SERVICE_PATH = "/api/products/v1/packs/";

    private static final String LISTING_PATH = PRODUCT_SERVICE_PATH + "listing/id/" + PRODUCT_ID;

    private static final String PATH = PRODUCT_SERVICE_PATH + "details/productId/" + PRODUCT_ID;

    private static final String PARAMETER_PAGE_NO = "page";

    private static final String PARAMETER_PAGE_SIZE = "size";

    private static final String CONTRACT_RAML_PATH = "contract/raml";

    private static final String CONTRACT_RAML_RESPONSES_PATH = CONTRACT_RAML_PATH + "/responses";

    private static final String CONTRACT_RAML_COMMON_PATH = CONTRACT_RAML_PATH + "/common";

    private static final String PRODUCTS_LISTING_PAGED_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "/get-products-pack-listings-paging-200.schema.json";

    private static final String CONTRACT_RAML_RESPONSES_ERROR_SCHEMA_JSON = CONTRACT_RAML_COMMON_PATH + "/common-error-response.schema.json";

    private static final String PRODUCT_PACKS_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "/get-product-packs-200.schema.json";
    private static final int PAGE_NO = 0;

    private static final int PAGE_SIZE = 2;

    private final PageImpl<ProductPackListing> defaultProductPackList = ProductPackFactory.getProductPackList();

    private final List<ProductPack> DEFAULT_PRODUCT_PACK = ProductPackFactory.getProductPacksList();

    @Mock
    private final ProductPackService productPackService = mock(ProductPackServiceImpl.class);

    @Before
    public void setup() {
        final MockMvcBuilder mockMvcBuilder = MockMvcBuilders.standaloneSetup(new ProductPackController(productPackService)).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()).setControllerAdvice(new RestResponseEntityExceptionHandler());
        RestAssuredMockMvc.standaloneSetup(mockMvcBuilder);
    }

    @Test
    public void shouldGetPackListingByProductId() {
        when(productPackService.getProductPackByProductId(any(Pageable.class), eq(PRODUCT_ID))).thenReturn(defaultProductPackList);


        given()
                .accept(APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_PAGE_NO, PAGE_NO)
                .queryParam(PARAMETER_PAGE_SIZE, PAGE_SIZE)
        .when()
                .get(LISTING_PATH)
        .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(PRODUCTS_LISTING_PAGED_200_SCHEMA_JSON));

        verify(productPackService, times(1)).getProductPackByProductId(any(Pageable.class), eq(PRODUCT_ID));
    }

   /* @Test
    public void shouldGet404ForUnavailableProductByProductId() {
        when(productPackService.getProductPackByProductId(any(Pageable.class), eq(PRODUCT_ID))).thenThrow(new NoProductFoundException("No product pack for product ID " + PRODUCT_ID + " found."));

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
        .when()
                .get(LISTING_PATH)
        .then()
                .statusCode(SC_NOT_FOUND)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_ERROR_SCHEMA_JSON));
    }*/

    @Test
    public void shouldGetProductPacksByProductId(){
        when(productPackService.getProductPacksByProductId(eq(PRODUCT_ID))).thenReturn(DEFAULT_PRODUCT_PACK);


        given()
                .accept(APPLICATION_JSON_VALUE)
        .when()
                .get(PATH)
        .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(PRODUCT_PACKS_200_SCHEMA_JSON));

        verify(productPackService, times(1)).getProductPacksByProductId(eq(PRODUCT_ID));
    }
}
