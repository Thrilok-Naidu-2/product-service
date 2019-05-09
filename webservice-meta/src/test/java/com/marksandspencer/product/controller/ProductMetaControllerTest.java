package com.marksandspencer.product.controller;


import com.marksandspencer.product.domain.ProductIntegrityData;
import com.marksandspencer.product.domain.response.ProductCountResponse;
import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.service.ProductMetaService;
import com.marksandspencer.product.service.impl.ProductMetaServiceImpl;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.io.File;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.Matchers.equalTo;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(SpringExtension.class)
@ActiveProfiles("test")
public class ProductMetaControllerTest {

	private static final String META_SERVICE_PATH = "/api/meta/v1/";

	private static final String COUNT_PATH = META_SERVICE_PATH + "count";

	private static final String DATA_INTEGRITY_PATH = META_SERVICE_PATH + "data/integrity";

	private final String fromDateStr = "28-05-2018";

	private final String toDateStr = "29-05-2018";

	private final ProductIntegrityData defaultProductIntegrityData = ProductFactory.getProductIntegrityData();

	private final ProductMetaService productMetaService = mock(ProductMetaServiceImpl.class);

	public static final String QUERY_PARAM_FROMDATE = "fromDate";

	public static final String QUERY_PARAM_TODATE = "toDate";


	private static final String CONTRACT_RAML_RESPONSES_PATH = "contract/raml/responses/";

	private static final String CONTRACT_RAML_RESPONSES_GET_PRODUCT_INTEGRITY_DATA_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "get-product-integrity-data-200.schema.json";


	@BeforeEach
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
				.statusCode(SC_OK)
				.body("count", equalTo(100));
		verify(productMetaService, times(1)).getProductsCount();
	}

	@Test
	public void shouldReturnSuccessForProductDataIntegrityCheck() throws Exception {
		File file = new File(Thread.currentThread().getContextClassLoader().getResource("test-data.csv").getFile());
		MockMultipartFile firstFile = new MockMultipartFile("data", "filename.txt", "text/plain", "0000001643171231".getBytes());
		when(productMetaService.reconcileProductData(fromDateStr, toDateStr, firstFile)).thenReturn(defaultProductIntegrityData);

		given()
				.multiPart(file)
				.queryParam(QUERY_PARAM_FROMDATE, fromDateStr)
				.queryParam(QUERY_PARAM_TODATE, toDateStr)
				.when()
				.post(DATA_INTEGRITY_PATH)
				.then()
				.statusCode(SC_OK);
	}

	@Test
	public void shouldReturnSuccessForProductIntegrityDataListForDateRange() throws Exception {
		when(productMetaService.getProductIntegrityDataForDateRange(fromDateStr, toDateStr)).thenReturn(defaultProductIntegrityData);

		given()
				.queryParam(QUERY_PARAM_FROMDATE, fromDateStr)
				.queryParam(QUERY_PARAM_TODATE, toDateStr)
				.when()
				.get(DATA_INTEGRITY_PATH)
				.then()
				.statusCode(SC_OK)
				.body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCT_INTEGRITY_DATA_200_SCHEMA_JSON));
		verify(productMetaService, times(1)).getProductIntegrityDataForDateRange(fromDateStr, toDateStr);
	}

}
