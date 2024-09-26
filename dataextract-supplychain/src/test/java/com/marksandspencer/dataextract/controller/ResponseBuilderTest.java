package com.marksandspencer.dataextract.controller;

import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.dataextract.domain.DataExtractStatus;
import com.marksandspencer.dataextract.domain.ExtractStatus;
import com.marksandspencer.dataextract.domain.response.CompletedResponse;
import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.domain.response.ErrorResponse;
import com.marksandspencer.dataextract.domain.response.OngoingResponse;
import com.marksandspencer.dataextract.helper.ParallelDataExtractUtils;
import org.apache.commons.lang3.NotImplementedException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.time.Instant;

import static com.marksandspencer.dataextract.domain.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.ExtractStatus.FAILED;
import static com.marksandspencer.dataextract.domain.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.ExtractStatus.STARTED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ResponseBuilderTest {

    private static final Instant CURRENT_TIME = Instant.parse("2017-06-19T10:20:30.456Z");

    private static final Instant EXPECTED_AT = Instant.parse("2017-06-19T11:20:30.456Z");

    private static final Instant CREATED_AT = Instant.parse("2017-06-19T12:20:30.456Z");

    private static final Instant EXPIRES_AT = Instant.parse("2017-06-20T04:20:30.456Z");

    private static final String EXTRACT_NAME = "anyExtractName";

    private static final String EXTRACT_URL = "/api/product/v1/dataextract";

    private static final String SAS_TEST_URL = "https://sastesturl";

    private static final String SAS_ZIPPED_TEST_URL = "https://sastesturlzipped";

    private static final String TEST_EXCEPTION_MESSAGE = "TestException";

    private static final int HTTP_CODE_CREATED = 201;

    private static final int HTTP_CODE_ACCEPTED = 202;

    @Mock
    DataExtractStatus dataExtractStatus;

    @Mock(name = "blobManagerJson")
    private BlobManager blobManagerJson;

    @Mock(name = "blobManagerZipped")
    private BlobManager blobManagerZipped;

    @Mock(name = "parallelDataExtractUtils")
    private ParallelDataExtractUtils parallelDataExtractUtils;

    private static final String EXTRACT_TYPE = "SupplyChain";

    private ResponseBuilder responseBuilder;

    @BeforeEach
    public void setup() {
        responseBuilder = new ResponseBuilder(parallelDataExtractUtils, blobManagerJson, blobManagerZipped);
    }

    @Test
    public void createStartedResponse() {
        testOngoingResponseCreation(STARTED);
    }

    @Test
    public void createInProgressResponse() {
        testOngoingResponseCreation(IN_PROGRESS);
    }

    private void testOngoingResponseCreation(final ExtractStatus extractStatus) {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, CURRENT_TIME, extractStatus, EXTRACT_URL, CURRENT_TIME, null);

        when(parallelDataExtractUtils.getEstimatedTimeToCreateInSec(EXTRACT_TYPE)).thenReturn(3600);
        when(blobManagerJson.getSharedAccessSignatureUriWithPolicy()).thenReturn(SAS_TEST_URL);
        when(blobManagerZipped.getSharedAccessSignatureUriWithPolicy()).thenReturn(SAS_ZIPPED_TEST_URL);

        final DataExtractResponse result = responseBuilder.createResponse(dataExtractStatus, EXTRACT_TYPE);

        final OngoingResponse expectedResponse = new OngoingResponse(extractStatus, SAS_TEST_URL, SAS_ZIPPED_TEST_URL, CURRENT_TIME, EXPECTED_AT);
        assertEquals(expectedResponse, result);
    }

    @Test
    public void createCompletedResponse() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, CREATED_AT, COMPLETED, EXTRACT_URL, CURRENT_TIME, null);

        when(parallelDataExtractUtils.getExtractInterval(EXTRACT_TYPE)).thenReturn(16);
        when(blobManagerJson.getSharedAccessSignatureUriWithPolicy()).thenReturn(SAS_TEST_URL);
        when(blobManagerZipped.getSharedAccessSignatureUriWithPolicy()).thenReturn(SAS_ZIPPED_TEST_URL);

        final DataExtractResponse result = responseBuilder.createResponse(dataExtractStatus, EXTRACT_TYPE);

        final CompletedResponse expectedResponse = new CompletedResponse(COMPLETED, SAS_TEST_URL, SAS_ZIPPED_TEST_URL, CREATED_AT, EXPIRES_AT);
        assertEquals(expectedResponse, result);
    }

    @Test
    public void createResponseNotImplementedForFailedStatus() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, CURRENT_TIME, FAILED, EXTRACT_URL, CURRENT_TIME, null);
        Throwable exception = Assertions.assertThrows(NotImplementedException.class, () -> {
            responseBuilder.createResponse(dataExtractStatus, EXTRACT_TYPE);
        });
        Assertions.assertEquals("There is no use case where we return response with FAILED status.", exception.getMessage());

    }

    @Test
    public void createErrorResponse() {
        final Throwable throwable = new IllegalArgumentException(TEST_EXCEPTION_MESSAGE);

        final ErrorResponse completedResponse = responseBuilder.createErrorResponse(throwable);

        final ErrorResponse expectedResponse = new ErrorResponse(TEST_EXCEPTION_MESSAGE);
        assertEquals(expectedResponse, completedResponse);
    }

    @Test
    public void selectStatusCodeForStarted() {
        when(dataExtractStatus.getExtractStatus()).thenReturn(STARTED);

        final HttpStatus statusCode = responseBuilder.selectStatusCode(dataExtractStatus);

        assertEquals(HTTP_CODE_ACCEPTED, statusCode.value());
    }

    @Test
    public void selectStatusCodeForInProgress() {
        when(dataExtractStatus.getExtractStatus()).thenReturn(IN_PROGRESS);

        final HttpStatus statusCode = responseBuilder.selectStatusCode(dataExtractStatus);

        assertEquals(HTTP_CODE_ACCEPTED, statusCode.value());
    }

    @Test
    public void selectStatusCodeForCompleted() {
        when(dataExtractStatus.getExtractStatus()).thenReturn(COMPLETED);

        final HttpStatus statusCode = responseBuilder.selectStatusCode(dataExtractStatus);

        assertEquals(HTTP_CODE_CREATED, statusCode.value());
    }

    @Test
    public void selectStatusCodeNotImplementedForFailedStatus() {
        when(dataExtractStatus.getExtractStatus()).thenReturn(FAILED);
        Throwable exception = Assertions.assertThrows(NotImplementedException.class, () -> {
            responseBuilder.selectStatusCode(dataExtractStatus);
        });
        Assertions.assertEquals("There is no use case where we return response with FAILED status.", exception.getMessage());
    }

}