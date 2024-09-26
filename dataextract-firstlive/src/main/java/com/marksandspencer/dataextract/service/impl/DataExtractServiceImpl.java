package com.marksandspencer.dataextract.service.impl;

import com.marksandspencer.dataextract.domain.StatusEventRequest;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.service.AsyncExtractor;
import com.marksandspencer.dataextract.service.DataExtractService;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;

public class DataExtractServiceImpl implements DataExtractService {

    private final DataExtractStatusHelper statusHelper;

    private final AsyncExtractor asyncExtractor;

    public DataExtractServiceImpl(final DataExtractStatusHelper statusHelper, final AsyncExtractor asyncExtractor) {
        this.statusHelper = statusHelper;
        this.asyncExtractor = asyncExtractor;
    }

    @Override
    public DataExtractStatus extractDataByStatus(final StatusEventRequest statusEventRequest) {
        DataExtractStatus dataExtractStatus = statusHelper.getDataExtractStatusByRequestUrl(statusEventRequest.getUrl());
        if (statusHelper.needNewExtract(dataExtractStatus)) {
            dataExtractStatus = startDataExtract(statusEventRequest);
        } else if (statusHelper.isDataExtractionRunning(dataExtractStatus)) {
            dataExtractStatus.setExtractStatus(IN_PROGRESS);
        }

        return dataExtractStatus;
    }

    private DataExtractStatus startDataExtract(final StatusEventRequest statusEventRequest) {
        final DataExtractStatus dataExtractStatus = statusHelper.setExtractionStatusByUrl(STARTED, statusEventRequest.getUrl());
        asyncExtractor.startDataExtractAsync(statusEventRequest);

        return dataExtractStatus;
    }

}
