package com.marksandspencer.pack.controller;

import com.marksandspencer.pack.domain.ProductPack;
import com.marksandspencer.pack.factory.ProductPackFactory;
import com.marksandspencer.pack.service.ProductPackService;
import com.marksandspencer.pack.service.impl.ProductPackServiceImpl;
import com.marksandspencer.product.controller.RestResponseEntityExceptionHandler;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static org.apache.http.HttpStatus.SC_OK;
import static org.mockito.Mockito.*;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

public class ProductPackControllerTest {

    private static final String PRODUCT_ID = "1235";

    private static final String PRODUCT_SERVICE_PATH = "/api/packs/v1/";

    private static final String PATH = PRODUCT_SERVICE_PATH + "productId/" + PRODUCT_ID;

    private static final String CONTRACT_RAML_PATH = "contract/raml";

    private static final String CONTRACT_RAML_RESPONSES_PATH = CONTRACT_RAML_PATH + "/responses";

    private static final String CONTRACT_RAML_COMMON_PATH = CONTRACT_RAML_PATH + "/common";

    private static final String CONTRACT_RAML_RESPONSES_ERROR_SCHEMA_JSON = CONTRACT_RAML_COMMON_PATH + "/common-error-response.schema.json";

    private static final String PRODUCT_PACKS_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "/get-product-packs-200.schema.json";

    private final List<ProductPack> defaultProductPack = ProductPackFactory.getProductPacksList();

    @Mock
    private final ProductPackService productPackService = mock(ProductPackServiceImpl.class);

    @Before
    public void setup() {
        final MockMvcBuilder mockMvcBuilder = MockMvcBuilders.standaloneSetup(new ProductPackController(productPackService)).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()).setControllerAdvice(new RestResponseEntityExceptionHandler());
        RestAssuredMockMvc.standaloneSetup(mockMvcBuilder);
    }



    @Test
    public void shouldGetProductPacksByProductId(){
        when(productPackService.getProductPacksByProductId(eq(PRODUCT_ID))).thenReturn(defaultProductPack);

        given()
                .accept(APPLICATION_JSON_VALUE)
        .when()
                .get(PATH)
        .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(PRODUCT_PACKS_200_SCHEMA_JSON));

        verify(productPackService, times(1)).getProductPacksByProductId(eq(PRODUCT_ID));
    }


   /* @Test
    public void shouldGet404ForUnavailableProductByProductId() {
        when(productPackService.getProductPackByProductId(eq(PRODUCT_ID))).thenThrow(new NoProductPackFoundException("No product pack for product ID " + PRODUCT_ID + " found."));

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
        .when()
                .get(LISTING_PATH)
        .then()
                .statusCode(SC_NOT_FOUND)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_ERROR_SCHEMA_JSON));
    }*/
}
