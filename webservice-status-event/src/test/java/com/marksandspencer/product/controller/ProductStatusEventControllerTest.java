package com.marksandspencer.product.controller;


import com.marksandspencer.product.domain.ProductStatusEvent;
import com.marksandspencer.product.factory.ProductStatusEventFactory;
import com.marksandspencer.product.service.ProductStatusEventService;
import com.marksandspencer.product.service.impl.ProductStatusEventServiceImpl;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.Before;
import org.junit.Test;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static org.apache.http.HttpStatus.SC_OK;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;


public class ProductStatusEventControllerTest {

	private static final String BARCODE_1 = "1234";

	private static final String PRODUCT_ID = BARCODE_1;

	private static final String PRODUCT_SERVICE_PATH = "/api/products/v1/productstatus/";

	private static final String SINGLE_RESOURCE_PATH = PRODUCT_SERVICE_PATH + "id/" + PRODUCT_ID;

	private static final String CONTRACT_RAML_PATH = "contract/raml";

	private static final String CONTRACT_RAML_RESPONSES_PATH = CONTRACT_RAML_PATH + "/responses";

	private static final String CONTRACT_RAML_RESPONSES_GET_PRODUCT_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "/get-product-status-200.schema.json";


	private final ProductStatusEvent defaultProduct = ProductStatusEventFactory.getProductStatusEvent();

	private final ProductStatusEventService productStatusEventService = mock(ProductStatusEventServiceImpl.class);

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
