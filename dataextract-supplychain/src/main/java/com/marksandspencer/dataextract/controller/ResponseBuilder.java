package com.marksandspencer.dataextract.controller;

import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.domain.DataExtractStatus;
import com.marksandspencer.dataextract.domain.ExtractStatus;
import com.marksandspencer.dataextract.domain.response.CompletedResponse;
import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.domain.response.ErrorResponse;
import com.marksandspencer.dataextract.domain.response.OngoingResponse;
import com.marksandspencer.dataextract.helper.ExtractTimeUtils;
import org.apache.commons.lang3.NotImplementedException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class ResponseBuilder {

    private final ExtractTimeUtils extractTimeUtils;

    private final CloudBlobService cloudBlobService;

    @Autowired
    public ResponseBuilder(final ExtractTimeUtils extractTimeUtils, final CloudBlobService cloudBlobService) {
        this.extractTimeUtils = extractTimeUtils;
        this.cloudBlobService = cloudBlobService;
    }

    public DataExtractResponse createResponse(final DataExtractStatus dataExtractStatus) {

        final ExtractStatus extractStatus = dataExtractStatus.getExtractStatus();

        switch (extractStatus) {
            case STARTED: {
                return createStartedReponse(dataExtractStatus);
            }

            case IN_PROGRESS: {
                return createInProgressReponse(dataExtractStatus);
            }

            case COMPLETED: {
                return createCompletedReponse(dataExtractStatus);
            }

            case FAILED: {
                throw new NotImplementedException("There is no use case where we return response with FAILED status.");
            }

            default: {
                throw new IllegalArgumentException("Unexpected extract status: " + extractStatus);
            }
        }

    }

    public HttpStatus selectStatusCode(final DataExtractStatus dataExtractStatus) {

        final ExtractStatus extractStatus = dataExtractStatus.getExtractStatus();

        switch (extractStatus) {
            case STARTED: {
                return HttpStatus.ACCEPTED;
            }

            case IN_PROGRESS: {
                return HttpStatus.ACCEPTED;
            }

            case COMPLETED: {
                return HttpStatus.CREATED;
            }

            case FAILED: {
                throw new NotImplementedException("There is no use case where we return response with FAILED status.");
            }

            default: {
                throw new IllegalArgumentException("Unexpected extract status: " + extractStatus);
            }
        }

    }

    private OngoingResponse createStartedReponse(final DataExtractStatus dataExtractStatus) {

        return createOngoingReponse(dataExtractStatus, ExtractStatus.STARTED);
    }

    private OngoingResponse createInProgressReponse(final DataExtractStatus dataExtractStatus) {

        return createOngoingReponse(dataExtractStatus, ExtractStatus.IN_PROGRESS);
    }

    private OngoingResponse createOngoingReponse(final DataExtractStatus dataExtractStatus, final ExtractStatus extractStatus) {
        final Instant startedAt = dataExtractStatus.getExtractTime();

        final Instant expectedAt = extractTimeUtils.getExpectedTime(startedAt);

        final OngoingResponse response = new OngoingResponse(extractStatus, getSasUrl(), startedAt, expectedAt);

        return response;
    }

    private CompletedResponse createCompletedReponse(final DataExtractStatus dataExtractStatus) {

        final Instant createdAt = dataExtractStatus.getExtractTime();

        final Instant expiresAt = extractTimeUtils.getExpiryTime(createdAt);

        final CompletedResponse response = new CompletedResponse(ExtractStatus.COMPLETED, getSasUrl(), createdAt, expiresAt);

        return response;
    }

    public ErrorResponse createErrorReponse(final Throwable throwable) {
        return new ErrorResponse(throwable.getMessage());
    }

    private String getSasUrl() {
        return cloudBlobService.getSharedAccessSignatureUriWithPolicy();
    }

}
