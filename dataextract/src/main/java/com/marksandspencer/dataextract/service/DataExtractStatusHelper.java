package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.configuration.Constant;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.domain.status.ExtractStatus;
import com.marksandspencer.dataextract.helper.ExtractTimeUtils;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;

@Component
public class DataExtractStatusHelper {

    @Value("${storage.blob.resourceContext.fullExtract.extractInterval}")
    private int extractInterval;

    private final DataExtractStatusRepository dataExtractStatusRepository;

    private final ExtractTimeUtils extractTimeUtils;

    @Autowired
    public DataExtractStatusHelper(final DataExtractStatusRepository dataExtractStatusRepository, final ExtractTimeUtils extractTimeUtils) {
        this.dataExtractStatusRepository = dataExtractStatusRepository;
        this.extractTimeUtils = extractTimeUtils;
    }

    public DataExtractStatus getDataExtractStatus() {
        return dataExtractStatusRepository.findByExtractName(Constant.EXTRACT_NAME);
    }

    public DataExtractStatus setExtractionStatus(final ExtractStatus status) {
        DataExtractStatus dataExtractStatus = getDataExtractStatus();
        if (dataExtractStatus == null) {
            dataExtractStatus = new DataExtractStatus(Constant.EXTRACT_NAME, null, null);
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

        final ExtractStatus extractStatus = dataExtractStatus.getExtractStatus();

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
