package com.marksandspencer.product.controller;


import com.marksandspencer.product.domain.response.ProductCountResponse;
import com.marksandspencer.product.service.ProductMetaService;
import com.marksandspencer.product.service.impl.ProductMetaServiceImpl;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.Before;
import org.junit.Test;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static org.apache.http.HttpStatus.SC_OK;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


public class ProductMetaControllerTest {

	private static final String META_SERVICE_PATH = "/api/meta/";

	private static final String COUNT_PATH = META_SERVICE_PATH + "count";


	private final ProductMetaService productMetaService = mock(ProductMetaServiceImpl.class);

	@Before
	public void setup() {
		final MockMvcBuilder mocMvcBuilder = MockMvcBuilders.standaloneSetup(new ProductMetaController(productMetaService)).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()).setControllerAdvice(new RestResponseEntityExceptionHandler());
		RestAssuredMockMvc.standaloneSetup(mocMvcBuilder);
	}

	@Test
	public void shouldGetProductListingForJson() throws Exception {
		when(productMetaService.getProductsCount()).thenReturn(new ProductCountResponse(100L));

		given()
				.when()
				.get(COUNT_PATH)
				.then()
				.statusCode(SC_OK);
		verify(productMetaService, times(1)).getProductsCount();
	}


}
