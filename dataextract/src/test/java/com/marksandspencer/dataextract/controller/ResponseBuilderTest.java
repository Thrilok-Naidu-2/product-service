package com.marksandspencer.dataextract.controller;

import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.dataextract.domain.response.CompletedResponse;
import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.domain.response.ErrorResponse;
import com.marksandspencer.dataextract.domain.response.OngoingResponse;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.domain.status.ExtractStatus;
import com.marksandspencer.dataextract.helper.BlobManagerHelper;
import com.marksandspencer.dataextract.helper.DataExtractTimeUtils;
import org.apache.commons.lang3.NotImplementedException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.time.Instant;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.FAILED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ResponseBuilderTest {

    private static final String EXTRACT_NAME = "anyExtractName";

    private static final Instant CURRENT_TIME = Instant.parse("2017-06-19T10:20:30.456Z");

    private static final Instant EXPECTED_AT = Instant.parse("2017-06-19T11:20:30.456Z");

    private static final Instant CREATED_AT = Instant.parse("2017-06-19T12:20:30.456Z");

    private static final Instant EXPIRES_AT = Instant.parse("2017-06-19T13:20:30.456Z");

    private static final String SAS_TEST_URL = "https://sastesturl";

    private static final String SAS_TEST_ZIP_URL = "https://sastestzipurl";

    private static final String TEST_EXCEPTION_MESSAGE = "TestException";

    private static final int HTTP_CODE_CREATED = 201;

    private static final int HTTP_CODE_ACCEPTED = 202;

    private static final String ERROR_MESSAGE = "error message";

    private static final String BLOB_URL = "https://blobtesturl";

    private static final String ZIPPED_BLOB_URL = "https://zippedtestzippedurl";

    @Mock
    DataExtractStatus dataExtractStatus;

    @Mock
    private DataExtractTimeUtils dataExtractTimeUtils;

    @Mock(name = "fullExtractBlobManager")
    private BlobManager jsonBlobManager;

    @Mock(name = "fullExtractZippedBlobManager")
    private BlobManager zipBlobManager;

    private ResponseBuilder responseBuilder;

    @Mock
    private BlobManagerHelper blobManagerHelper;


    // Had to set constructor here so the correct blobmanagers are initialised
    @BeforeEach
    public void setup() {
        responseBuilder = new ResponseBuilder(dataExtractTimeUtils, blobManagerHelper);
    }

    @Test
    public void createStartedResponse() {
        testOngoingResponseCreation(STARTED);
    }

    @Test
    public void createInProgressResponse() {
        testOngoingResponseCreation(IN_PROGRESS);
    }

    private void testOngoingResponseCreation(ExtractStatus extractStatus) {
        DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, CURRENT_TIME, extractStatus, null, null, null);

        when(dataExtractTimeUtils.getExpectedTime(CURRENT_TIME, EXTRACT_NAME)).thenReturn(EXPECTED_AT);
        when(blobManagerHelper.getSharedAccessBlobUrl(dataExtractStatus)).thenReturn(BLOB_URL);
        when(blobManagerHelper.getZippedSharedAccessBlobUrl(dataExtractStatus)).thenReturn(ZIPPED_BLOB_URL);

        DataExtractResponse result = responseBuilder.createResponse(dataExtractStatus);

        OngoingResponse expectedResponse = new OngoingResponse(extractStatus, BLOB_URL, ZIPPED_BLOB_URL, CURRENT_TIME, EXPECTED_AT, null);
        assertEquals(expectedResponse, result);
    }

    @Test
    public void createCompletedResponse() {
        DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, CREATED_AT, COMPLETED, null, null, null);

        when(dataExtractTimeUtils.getExpiryTime(CREATED_AT, EXTRACT_NAME)).thenReturn(EXPIRES_AT);
        when(blobManagerHelper.getSharedAccessBlobUrl(dataExtractStatus)).thenReturn(BLOB_URL);
        when(blobManagerHelper.getZippedSharedAccessBlobUrl(dataExtractStatus)).thenReturn(ZIPPED_BLOB_URL);


        DataExtractResponse result = responseBuilder.createResponse(dataExtractStatus);

        CompletedResponse expectedResponse = new CompletedResponse(COMPLETED, BLOB_URL, ZIPPED_BLOB_URL, CREATED_AT, EXPIRES_AT, null);
        assertEquals(expectedResponse, result);
    }

    @Test
    public void createResponseNotImplementedForFailedStatus() {
        DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, CURRENT_TIME, FAILED, null,  null, null);
        Throwable exception = Assertions.assertThrows(NotImplementedException.class, () -> {
            DataExtractResponse result = responseBuilder.createResponse(dataExtractStatus);
        });
        Assertions.assertEquals("There is no use case where we return response with FAILED status.", exception.getMessage());
    }

    @Test
    public void createErrorResponseWithMessage() {
        ErrorResponse completedResponse = responseBuilder.createErrorResponse(ERROR_MESSAGE);

        ErrorResponse expectedResponse = new ErrorResponse(ERROR_MESSAGE);
        assertEquals(expectedResponse, completedResponse);
    }

    @Test
    public void createErrorResponseFromException() {
        Throwable throwable = new IllegalArgumentException(TEST_EXCEPTION_MESSAGE);

        ErrorResponse completedResponse = responseBuilder.createErrorResponse(throwable);

        ErrorResponse expectedResponse = new ErrorResponse(TEST_EXCEPTION_MESSAGE);
        assertEquals(expectedResponse, completedResponse);
    }

    @Test
    public void selectStatusCodeForStarted() {
        when(dataExtractStatus.getExtractStatus()).thenReturn(STARTED);

        HttpStatus statusCode = responseBuilder.selectStatusCode(dataExtractStatus);

        assertEquals(HTTP_CODE_ACCEPTED, statusCode.value());
    }

    @Test
    public void selectStatusCodeForInProgress() {
        when(dataExtractStatus.getExtractStatus()).thenReturn(IN_PROGRESS);

        HttpStatus statusCode = responseBuilder.selectStatusCode(dataExtractStatus);

        assertEquals(HTTP_CODE_ACCEPTED, statusCode.value());
    }

    @Test
    public void selectStatusCodeForCompleted() {
        when(dataExtractStatus.getExtractStatus()).thenReturn(COMPLETED);

        HttpStatus statusCode = responseBuilder.selectStatusCode(dataExtractStatus);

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