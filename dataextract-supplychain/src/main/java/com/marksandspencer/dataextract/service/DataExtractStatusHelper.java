package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.configuration.ParallelExtractProcessingConfig;
import com.marksandspencer.dataextract.domain.DataExtractStatus;
import com.marksandspencer.dataextract.domain.ExtractStatus;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.utils.serverless.helper.DataExtractTimeUtils;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static com.marksandspencer.dataextract.domain.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.ExtractStatus.STARTED;

public class DataExtractStatusHelper {

    private final DataExtractStatusRepository dataExtractStatusRepository;

    private final ParallelExtractProcessingConfig parallelExtractProcessingConfig;

    private final String zippedDataextractExtension = ".json.gz";

    private final String dataextractExtension = ".json";

    private final String parallelExtractName = "extract";

    private final String extractName;

    public DataExtractStatusHelper(final DataExtractStatusRepository dataExtractStatusRepository,
                                   final String extractName,
                                   final ParallelExtractProcessingConfig parallelExtractProcessingConfig) {
        this.parallelExtractProcessingConfig = parallelExtractProcessingConfig;
        this.dataExtractStatusRepository = dataExtractStatusRepository;
        this.extractName = extractName;
    }

    //TODO commented to fix issues. dont delete , uncomment later
    public DataExtractStatus getDataExtractStatus() {
        return dataExtractStatusRepository.findByExtractName(extractName);
    }

    public DataExtractStatus getDataExtractStatusByRequestUrl(final String extractUrl) {
        return dataExtractStatusRepository.findByExtractNameAndExtractUrl(extractName , extractUrl);
    }

    //TODO commented to fix issues. dont delete , uncomment later
    public DataExtractStatus setExtractionStatus(final ExtractStatus status) {
        DataExtractStatus dataExtractStatus = getDataExtractStatus();
        if (dataExtractStatus == null) {
            dataExtractStatus = new DataExtractStatus(extractName, null, null, null, null);
        }
        dataExtractStatus.setExtractStatus(status);
        dataExtractStatus.setExtractTime(DataExtractTimeUtils.getCurrentTime());
        dataExtractStatusRepository.save(dataExtractStatus);
        return dataExtractStatus;
    }

    public DataExtractStatus setExtractionStatusByUrl(final ExtractStatus status, final String urlCheck) {
        final String blobName = getBlobName(getCurrentTimestampAsString(), dataextractExtension);
        final String zippedBlobName = getBlobName(getCurrentTimestampAsString(), zippedDataextractExtension);
        return setExtractionStatusByUrl(status, urlCheck, blobName, zippedBlobName);
    }

    public DataExtractStatus setExtractionStatusByUrl(final ExtractStatus status, final String urlCheck, final DataExtractStatus previousDataExtractStatus) {
        return setExtractionStatusByUrl(status, urlCheck, previousDataExtractStatus.getBlobName(), previousDataExtractStatus.getZippedBlobName());
    }

    public DataExtractStatus setExtractionStatusByUrl(final ExtractStatus status, final String urlCheck, final String blobName, final String zippedBlobName) {
        DataExtractStatus dataExtractStatus = getDataExtractStatusByRequestUrl(urlCheck);
        if (dataExtractStatus == null) {
            dataExtractStatus = new DataExtractStatus(extractName, null, null, urlCheck, null);
        }
        dataExtractStatus.setExtractStatus(status);
        dataExtractStatus.setExtractTime(DataExtractTimeUtils.getCurrentTime());
        dataExtractStatus.setBlobName(blobName);
        dataExtractStatus.setZippedBlobName(zippedBlobName);
        dataExtractStatusRepository.save(dataExtractStatus);
        return dataExtractStatus;
    }

    private String getBlobName(final String timestamp, final String extension) {
        return parallelExtractName + timestamp + extension;
    }

    public boolean isDataExtractionRunning(final DataExtractStatus dataExtractStatus) {
        return dataExtractStatus != null && (STARTED == dataExtractStatus.getExtractStatus() || IN_PROGRESS == dataExtractStatus.getExtractStatus());
    }

    public boolean isDataExtractFailed(final DataExtractStatus dataExtractStatus) {
        return isOldDataExtractHeartbeat(dataExtractStatus) && isOldDataExtractTime(dataExtractStatus);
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
        return DataExtractTimeUtils.hasExpired(dataExtractStatus.getExtractTime(), parallelExtractProcessingConfig.getExtractInterval());
    }

    //TODO commented to identify usage. dont delete , check weather needed
    /*public String getExtractName() {
        return extractName;
    }*/

    private String getCurrentTimestampAsString() {
        final LocalDateTime localDateTime =  LocalDateTime.now();
        return localDateTime.format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
    }

    private boolean isOldDataExtractTime(final DataExtractStatus dataExtractStatus) {
        return !isDataExtractWithExtractTime(dataExtractStatus) || isOldTime(dataExtractStatus.getExtractTime());
    }

    private boolean isOldDataExtractHeartbeat(final DataExtractStatus dataExtractStatus) {
        return !isDataExtractWithHeartbeat(dataExtractStatus) || isOldTime(dataExtractStatus.getHeartbeat());
    }

    private boolean isDataExtractWithHeartbeat(final DataExtractStatus dataExtractStatus) {
        return dataExtractStatus.getHeartbeat() != null;
    }

    private boolean isDataExtractWithExtractTime(final DataExtractStatus dataExtractStatus) {
        return dataExtractStatus.getExtractTime() != null;
    }

    private boolean isOldTime(final Instant time) {
        final Instant currentTime = DataExtractTimeUtils.getCurrentTime();
        final long ageInSeconds = Duration.between(time, currentTime).getSeconds();
        return ageInSeconds > parallelExtractProcessingConfig.getMaxHeartbeatAgeInSec();
    }

}
