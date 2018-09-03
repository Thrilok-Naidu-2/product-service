package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.helper.ExtractTimeUtils;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static com.marksandspencer.dataextract.domain.status.DataExtractStatus.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.status.DataExtractStatus.ExtractStatus.STARTED;

@Component
public class DataExtractStatusHelper {

    @Value("${blob.account.extractInterval}")
    private int extractInterval;

    private final DataExtractStatusRepository dataExtractStatusRepository;

    private final ExtractTimeUtils extractTimeUtils;

    @Autowired
    public DataExtractStatusHelper(final DataExtractStatusRepository dataExtractStatusRepository, final ExtractTimeUtils extractTimeUtils) {
        this.dataExtractStatusRepository = dataExtractStatusRepository;
        this.extractTimeUtils = extractTimeUtils;
    }

    public DataExtractStatus getDataExtractStatus(String extractorName) {
        return dataExtractStatusRepository.findByExtractName(extractorName);
    }

    public DataExtractStatus setExtractionStatus(final DataExtractStatus.ExtractStatus status, String extractorName ) {
        DataExtractStatus dataExtractStatus = getDataExtractStatus(extractorName);
        if (dataExtractStatus == null) {
            dataExtractStatus = new DataExtractStatus(extractorName, null, null);
        }
        dataExtractStatus.setExtractStatus(status);
        dataExtractStatus.setExtractTime(extractTimeUtils.getCurrentTime());

        dataExtractStatusRepository.save(dataExtractStatus);

        return dataExtractStatus;
    }

    public boolean isDataExtractionRunning(final DataExtractStatus dataExtractStatus) {
        return dataExtractStatus != null && (STARTED == dataExtractStatus.getExtractStatus() || IN_PROGRESS == dataExtractStatus.getExtractStatus());
    }

    public boolean needNewExtract(final DataExtractStatus dataExtractStatus) {
        if (dataExtractStatus == null) {
            return true;
        }

        final DataExtractStatus.ExtractStatus extractStatus = dataExtractStatus.getExtractStatus();

        switch (extractStatus) {
            case STARTED:
            case IN_PROGRESS: {
                return false;
            }
            case COMPLETED: {
                return hasExpired(dataExtractStatus);
            }
            case FAILED: {
                return true;
            }
            default: {
                throw new IllegalArgumentException("Unexpected extract status: " + extractStatus);
            }
        }
    }

    private boolean hasExpired(final DataExtractStatus dataExtractStatus) {
        final Instant lastExtractDateTime = dataExtractStatus.getExtractTime();
        final Instant currentDate = extractTimeUtils.getCurrentTime();

        return ChronoUnit.HOURS.between(lastExtractDateTime, currentDate) >= extractInterval;
    }

}
