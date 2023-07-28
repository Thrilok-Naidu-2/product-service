package com.marksandspencer.dataextract.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.dataextract.domain.DataExtractStatus;
import com.marksandspencer.dataextract.domain.ProductRequest;
import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.domain.response.ErrorResponse;
import com.marksandspencer.dataextract.domain.response.OngoingResponse;
import com.marksandspencer.dataextract.exception.InvalidStatusCodeException;
import com.marksandspencer.dataextract.helper.ProductRequestBuilder;
import com.marksandspencer.dataextract.helper.ProductStatusValidator;
import com.marksandspencer.dataextract.service.ParallelDataExtractService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;

import static com.marksandspencer.dataextract.domain.ExtractStatus.STARTED;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class ProductDataExtractControllerTest {

    private static final Instant CURRENT_TIME = Instant.parse("2017-06-19T10:20:30.456Z");

    private static final Instant EXPECTED_AT = Instant.parse("2017-06-19T11:20:30.456Z");

    private static final String SAS_TEST_URL = "https://sastesturl";

    private static final String SAS_ZIPPED_TEST_URL = "https://sastesturlzipped";

    private static final String EXTRACT_TYPE = "SupplyChain";

    private static final HttpStatus ANY_STATUS_CODE = HttpStatus.ACCEPTED;

    private static final int HTTP_CODE_INTERNAL_SERVER_ERROR = 500;

    private static final int HTTP_CODE_BAD_REQUEST = 400;

    private static final String PRODUCTS_DATAEXTRACT_PATH = "/api/products/v1/context/dataextract/supplyChainMethod";

    private static final String PRODUCTS_DATAEXTRACT_PATH_STATUS = "/api/products/v1/context/dataextract/supplyChainMethod?status=09";

    private static final String TEST_EXCEPTION_MESSAGE = "TestException";

    private static final OngoingResponse DUMMY_RESPONSE = new OngoingResponse(STARTED, SAS_TEST_URL, SAS_ZIPPED_TEST_URL, CURRENT_TIME, EXPECTED_AT);

    private static final ErrorResponse ERROR_RESPONSE = new ErrorResponse(TEST_EXCEPTION_MESSAGE);

    private MockMvc mockMvc;

    @Mock
    private ParallelDataExtractService parallelDataExtractService;

    @Mock
    private ResponseBuilder responseBuilder;

    @Mock
    ProductRequest productRequest;

    @Mock
    ProductRequestBuilder productRequestBuilder;

    @Mock
    private DataExtractStatus dataExtractStatus;

    @Mock
    private ProductStatusValidator productStatusValidator;

    @InjectMocks
    private ProductDataExtractController dataExtractController;

    @BeforeEach
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(dataExtractController).build();
    }

    @Test
    public void shouldReturnResponseBasedOnStatus() throws Exception {



        buildProductRequest();

        when(parallelDataExtractService.extractData(productRequest)).thenReturn(dataExtractStatus);
        when(responseBuilder.createResponse(dataExtractStatus, EXTRACT_TYPE)).thenReturn(DUMMY_RESPONSE);
        when(responseBuilder.selectStatusCode(dataExtractStatus)).thenReturn(ANY_STATUS_CODE);

        mockMvc
                .perform(get(PRODUCTS_DATAEXTRACT_PATH).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().is(ANY_STATUS_CODE.value()))
                .andExpect(content().json(asJson(DUMMY_RESPONSE)));
    }

    @Test
    public void shouldReturnErrorMessageForException() throws Exception {
        final Throwable throwable = new NullPointerException(TEST_EXCEPTION_MESSAGE);
        buildProductRequest();
        when(parallelDataExtractService.extractData(productRequest)).thenThrow(throwable);
        when(responseBuilder.createErrorResponse(throwable)).thenReturn(ERROR_RESPONSE);

        mockMvc
                .perform(get(PRODUCTS_DATAEXTRACT_PATH).accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().is(HTTP_CODE_INTERNAL_SERVER_ERROR))
                .andExpect(content().json(asJson(ERROR_RESPONSE)));
    }

    @Test
    public void shouldReturnErrorMessageForInvalidStatusCodeException() throws Exception {
        final InvalidStatusCodeException invalidStatusCodeException = new InvalidStatusCodeException(TEST_EXCEPTION_MESSAGE);
        buildProductRequest();
        when(parallelDataExtractService.extractData(productRequest)).thenThrow(invalidStatusCodeException);
        when(responseBuilder.createErrorResponse(invalidStatusCodeException)).thenReturn(ERROR_RESPONSE);

        mockMvc
                .perform(get(PRODUCTS_DATAEXTRACT_PATH_STATUS).accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().is(HTTP_CODE_BAD_REQUEST))
                .andExpect(content().json(asJson(ERROR_RESPONSE)));
    }

    private void buildProductRequest() {

        when(productRequestBuilder.url(anyString())).thenReturn(productRequestBuilder);
        when(productRequestBuilder.extractType(anyString())).thenReturn(productRequestBuilder);
        when(productRequestBuilder.status(any())).thenReturn(productRequestBuilder);
        when(productRequestBuilder.build()).thenReturn(productRequest);

    }

    private String asJson(final DataExtractResponse response) throws JsonProcessingException {
        return new ObjectMapper().writeValueAsString(response);
    }

}
