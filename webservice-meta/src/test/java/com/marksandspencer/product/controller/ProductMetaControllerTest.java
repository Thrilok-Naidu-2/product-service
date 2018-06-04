package com.marksandspencer.product.controller;


import com.marksandspencer.product.domain.ProductIntegrityData;
import com.marksandspencer.product.domain.response.ProductCountResponse;
import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.service.ProductMetaService;
import com.marksandspencer.product.service.impl.ProductMetaServiceImpl;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.Before;
import org.junit.Test;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.io.File;
import java.util.List;

import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static org.apache.http.HttpStatus.SC_METHOD_NOT_ALLOWED;
import static org.apache.http.HttpStatus.SC_OK;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


public class ProductMetaControllerTest {

	private static final String META_SERVICE_PATH = "/api/meta/";

	private static final String COUNT_PATH = META_SERVICE_PATH + "count";

	private static final String DATA_INTEGRITY_PATH = META_SERVICE_PATH + "data/integrity";

	private final String fromDateStr = "28-05-2018";

	private final String toDateStr = "29-05-2018";

	private final ProductIntegrityData defaultProductIntegrityData = ProductFactory.getProductIntegrityData();

	private final List<ProductIntegrityData> defaultProductIntegrityDataList = ProductFactory.getProductIntegrityDataList();

	private final ProductMetaService productMetaService = mock(ProductMetaServiceImpl.class);

	@Before
	public void setup() {
		final MockMvcBuilder mocMvcBuilder = MockMvcBuilders.standaloneSetup(new ProductMetaController(productMetaService)).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()).setControllerAdvice(new RestResponseEntityExceptionHandler());
		RestAssuredMockMvc.standaloneSetup(mocMvcBuilder);
	}

	@Test
	public void shouldGetProductsCount() throws Exception {
		when(productMetaService.getProductsCount()).thenReturn(new ProductCountResponse(100L));

		given()
				.when()
				.get(COUNT_PATH)
				.then()
				.statusCode(SC_OK);
		verify(productMetaService, times(1)).getProductsCount();
	}

	@Test
	public void shouldThrowMethodNotAllowedForProductDataIntegrityCheck() throws Exception {

		MockMultipartFile firstFile = new MockMultipartFile("data", "filename.txt", "text/plain", "0000001643171231".getBytes());
		when(productMetaService.reconcileProductData(fromDateStr, toDateStr, firstFile)).thenReturn(defaultProductIntegrityData);

		given()
				.accept(MediaType.APPLICATION_JSON_VALUE)
				.queryParam("fromdate", fromDateStr)
				.queryParam("toDate", toDateStr)
				.when()
				.get(DATA_INTEGRITY_PATH)
				.then()
				.statusCode(SC_METHOD_NOT_ALLOWED);
		verify(productMetaService, times(0)).reconcileProductData(fromDateStr, toDateStr, firstFile);

	}

	@Test
	public void shouldReturnSuccessForProductDataIntegrityCheck() throws Exception {
		File file = new File(Thread.currentThread().getContextClassLoader().getResource("test-data.csv").getFile());
		MockMultipartFile firstFile = new MockMultipartFile("data", "filename.txt", "text/plain", "0000001643171231".getBytes());
		when(productMetaService.reconcileProductData(fromDateStr, toDateStr, firstFile)).thenReturn(defaultProductIntegrityData);

		given()
				.multiPart(file)
				.queryParam("fromdate", fromDateStr)
				.queryParam("toDate", toDateStr)
				.when()
				.post(DATA_INTEGRITY_PATH)
				.then()
				.statusCode(SC_OK);
		verify(productMetaService, times(0)).reconcileProductData(fromDateStr, toDateStr, firstFile);
	}

	@Test
	public void shouldReturnSuccessForProductIntegrityDataListForDateRange() throws Exception {
		when(productMetaService.getProductIntegrityDataListForDateRange(fromDateStr, toDateStr)).thenReturn(defaultProductIntegrityDataList);

		given()
				.queryParam("fromdate", fromDateStr)
				.queryParam("toDate", toDateStr)
				.when()
				.get(DATA_INTEGRITY_PATH)
				.then()
				.statusCode(SC_OK);
		verify(productMetaService, times(0)).getProductIntegrityDataListForDateRange(fromDateStr, toDateStr);
	}

}
