package com.marksandspencer.dataextract.controller;

import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.domain.status.ExtractStatus;
import com.marksandspencer.dataextract.domain.response.CompletedResponse;
import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.domain.response.ErrorResponse;
import com.marksandspencer.dataextract.domain.response.OngoingResponse;
import com.marksandspencer.dataextract.helper.ExtractTimeUtils;
import org.apache.commons.lang3.NotImplementedException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.springframework.http.HttpStatus;

import java.time.Instant;

import static com.marksandspencer.dataextract.configuration.Constant.EXTRACT_NAME;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.FAILED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ResponseBuilderTest {

    private static final Instant CURRENT_TIME = Instant.parse("2017-06-19T10:20:30.456Z");

    private static final Instant EXPECTED_AT = Instant.parse("2017-06-19T11:20:30.456Z");

    private static final Instant CREATED_AT = Instant.parse("2017-06-19T12:20:30.456Z");

    private static final Instant EXPIRES_AT = Instant.parse("2017-06-19T13:20:30.456Z");

    private static final String SAS_TEST_URL = "https://sastesturl";

    private static final String TEST_EXCEPTION_MESSAGE = "TestException";

    private static final int HTTP_CODE_CREATED = 201;

    private static final int HTTP_CODE_ACCEPTED = 202;

    @Mock
	DataExtractStatus dataExtractStatus;

    @Mock
    private ExtractTimeUtils extractTimeUtils;

    @Mock
    private BlobManager blobManager;

    @InjectMocks
    private ResponseBuilder responseBuilder;

    @Test
    public void createStartedReponse() {
        testOngoingResponseCreation(STARTED);
    }

    @Test
    public void createInProgressReponse() {
        testOngoingResponseCreation(IN_PROGRESS);
    }

    private void testOngoingResponseCreation(final ExtractStatus extractStatus) {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, CURRENT_TIME, extractStatus);

        when(extractTimeUtils.getExpectedTime(CURRENT_TIME)).thenReturn(EXPECTED_AT);
        when(blobManager.getSharedAccessSignatureUriWithPolicy()).thenReturn(SAS_TEST_URL);

        final DataExtractResponse result = responseBuilder.createResponse(dataExtractStatus);

        final OngoingResponse expectedResponse = new OngoingResponse(extractStatus, SAS_TEST_URL, CURRENT_TIME, EXPECTED_AT);
        assertEquals(expectedResponse, result);
    }

    @Test
    public void createCompletedReponse() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, CREATED_AT, COMPLETED);

        when(extractTimeUtils.getExpiryTime(CREATED_AT)).thenReturn(EXPIRES_AT);
        when(blobManager.getSharedAccessSignatureUriWithPolicy()).thenReturn(SAS_TEST_URL);

        final DataExtractResponse result = responseBuilder.createResponse(dataExtractStatus);

        final CompletedResponse expectedResponse = new CompletedResponse(COMPLETED, SAS_TEST_URL, CREATED_AT, EXPIRES_AT);
        assertEquals(expectedResponse, result);
    }

    @Test(expected = NotImplementedException.class)
    public void createReponseNotImplementedForFailedStatus() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, CURRENT_TIME, FAILED);

        responseBuilder.createResponse(dataExtractStatus);
    }

    @Test
    public void createErrorReponse() {
        final Throwable throwable = new IllegalArgumentException(TEST_EXCEPTION_MESSAGE);

        final ErrorResponse completedReponse = responseBuilder.createErrorReponse(throwable);

        final ErrorResponse expectedResponse = new ErrorResponse(TEST_EXCEPTION_MESSAGE);
        assertEquals(expectedResponse, completedReponse);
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

    @Test(expected = NotImplementedException.class)
    public void selectStatusCodeNotImplementedForFailedStatus() {
        when(dataExtractStatus.getExtractStatus()).thenReturn(FAILED);

        responseBuilder.selectStatusCode(dataExtractStatus);
    }

}