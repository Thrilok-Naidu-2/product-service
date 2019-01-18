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
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;

import java.time.Instant;

public class ResponseBuilder {

    private final DataExtractTimeUtils dataExtractTimeUtils;

    private final BlobManager jsonBlobManager;

    private final BlobManager zippedBlobManager;

    private final BlobManagerHelper blobManagerHelper;

    private static final String ONGOING_STATUS = "ONGOING";

    private static final String COMPLETED_STATUS = "COMPLETED";


    public ResponseBuilder(final DataExtractTimeUtils dataExtractTimeUtils, final BlobManager blobManager, final BlobManager zippedBlobManager, final BlobManagerHelper blobManagerHelper) {
        this.dataExtractTimeUtils = dataExtractTimeUtils;
        this.jsonBlobManager = blobManager;
        this.zippedBlobManager = zippedBlobManager;
        this.blobManagerHelper = blobManagerHelper;
    }

    public DataExtractResponse createResponse(final DataExtractStatus dataExtractStatus) {

        final ExtractStatus extractStatus = dataExtractStatus.getExtractStatus();

        switch (extractStatus) {
            case STARTED: {
                return createStartedResponse(dataExtractStatus);
            }
            case IN_PROGRESS: {
                return createInProgressResponse(dataExtractStatus);
            }

            case COMPLETED: {
                return createCompletedResponse(dataExtractStatus);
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

    private OngoingResponse createStartedResponse(final DataExtractStatus dataExtractStatus) {

        return createOngoingResponse(dataExtractStatus, ExtractStatus.STARTED);
    }

    private OngoingResponse createInProgressResponse(final DataExtractStatus dataExtractStatus) {

        return createOngoingResponse(dataExtractStatus, ExtractStatus.IN_PROGRESS);
    }

    private OngoingResponse createOngoingResponse(final DataExtractStatus dataExtractStatus, final ExtractStatus extractStatus) {
        final Instant startedAt = dataExtractStatus.getExtractTime();

        final Instant expectedAt = dataExtractTimeUtils.getExpectedTime(startedAt);
        final Instant heartbeat = dataExtractStatus.getHeartbeat();
        final String transactionId = dataExtractStatus.getTransactionId();

        final OngoingResponse response = (OngoingResponse) getProductResponse( dataExtractStatus , extractStatus , ONGOING_STATUS , startedAt , heartbeat , expectedAt, null);

        return response;
    }

    private CompletedResponse createCompletedResponse(final DataExtractStatus dataExtractStatus) {

        final Instant createdAt = dataExtractStatus.getExtractTime();

        final Instant expiresAt = dataExtractTimeUtils.getExpiryTime(createdAt);

        final Instant heartbeat = dataExtractStatus.getHeartbeat();
        final String transactionId = dataExtractStatus.getTransactionId();

        final CompletedResponse response;


            response = (CompletedResponse) getProductResponse( dataExtractStatus , null , COMPLETED_STATUS , createdAt , heartbeat , null, expiresAt);

           //response = new CompletedResponse(ExtractStatus.COMPLETED, getSasUrl(), getZippedSasUrl(), createdAt, expiresAt, transactionId);


        //final CompletedResponse response = new CompletedResponse(ExtractStatus.COMPLETED, getSasUrl(), getZippedSasUrl(), createdAt, expiresAt);

        return response;
    }

    private DataExtractResponse getProductResponse(final DataExtractStatus dataExtractStatus , final ExtractStatus extractStatus , final String responseType , final Instant startedAt , final Instant heartbeat, final Instant expectedAt , final Instant expiresAt) {
        final String uncompressedSharedAccessUrl = blobManagerHelper.getSharedAccessBlobUrl(dataExtractStatus);
        final String zippedSharedAccessUrl = blobManagerHelper.getZippedSharedAccessBlobUrl(dataExtractStatus);
        final String transactionId = dataExtractStatus.getTransactionId();
        DataExtractResponse response = null;
        if (StringUtils.equals(responseType , ONGOING_STATUS)) {
            response = new OngoingResponse(extractStatus, uncompressedSharedAccessUrl, zippedSharedAccessUrl, startedAt, expectedAt, transactionId);
        } else if (StringUtils.equals(responseType , COMPLETED_STATUS)) {
            response = new CompletedResponse(ExtractStatus.COMPLETED, uncompressedSharedAccessUrl, zippedSharedAccessUrl, startedAt, expiresAt, transactionId);
        }
        return response;

    }

    public ErrorResponse createErrorResponse(final Throwable throwable) {
        return createErrorResponse(throwable.getMessage());
    }

    public ErrorResponse createErrorResponse(String message) {
        return new ErrorResponse(message);
    }

    private String getSasUrl() {
        return jsonBlobManager.getSharedAccessSignatureUriWithPolicy();
    }

    private String getZippedSasUrl() {
        return zippedBlobManager.getSharedAccessSignatureUriWithPolicy();
    }
}
