package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.DataExtractStatus;
import com.marksandspencer.dataextract.domain.ExtractStatus;
import com.marksandspencer.dataextract.helper.ParallelDataExtractUtils;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.utils.serverless.helper.DataExtractTimeUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static com.marksandspencer.dataextract.domain.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.ExtractStatus.RESTARTED;
import static com.marksandspencer.dataextract.domain.ExtractStatus.STARTED;

public class DataExtractStatusHelper {

    private final DataExtractStatusRepository dataExtractStatusRepository;

    private final ParallelDataExtractUtils parallelDataExtractUtils;

    private final String zippedDataextractExtension = ".json.gz";

    private final String dataextractExtension = ".json";

    private final String parallelExtractName = "extract";

    private final String extractName;

    Logger logger = LoggerFactory.getLogger(DataExtractStatusHelper.class);

    public DataExtractStatusHelper(final DataExtractStatusRepository dataExtractStatusRepository,
                                   final String extractName,
                                   final ParallelDataExtractUtils parallelDataExtractUtils) {
        this.parallelDataExtractUtils = parallelDataExtractUtils;
        this.dataExtractStatusRepository = dataExtractStatusRepository;
        this.extractName = extractName;
    }

    public DataExtractStatus getDataExtractStatus() {
        return dataExtractStatusRepository.findByExtractName(extractName);
    }

    public DataExtractStatus getDataExtractStatusByRequestUrl(final String extractUrl) {
        return dataExtractStatusRepository.findByExtractNameAndExtractUrl(extractName, extractUrl);
    }

    public DataExtractStatus setExtractionStatus(final ExtractStatus status) {
        DataExtractStatus dataExtractStatus = getDataExtractStatus();
        if (dataExtractStatus == null) {
            dataExtractStatus = new DataExtractStatus(extractName, null, null, null, null, null);
        }
        dataExtractStatus.setExtractStatus(status);
        dataExtractStatus.setExtractTime(DataExtractTimeUtils.getCurrentTime());
        dataExtractStatusRepository.save(dataExtractStatus);
        return dataExtractStatus;
    }

    public DataExtractStatus setExtractionStatusByUrl(final ExtractStatus status, final String urlCheck, String transactionId) {
        final String blobName = getBlobName(getCurrentTimestampAsString(), dataextractExtension);
        final String zippedBlobName = getBlobName(getCurrentTimestampAsString(), zippedDataextractExtension);
        return setExtractionStatusByUrl(status, urlCheck, blobName, zippedBlobName, transactionId);
    }

    public DataExtractStatus setExtractionStatusByUrl(final ExtractStatus status, final String urlCheck, final DataExtractStatus previousDataExtractStatus, String transactionId) {
        return setExtractionStatusByUrl(status, urlCheck, previousDataExtractStatus.getBlobName(), previousDataExtractStatus.getZippedBlobName(), transactionId);
    }

    public DataExtractStatus setExtractionStatusByUrl(final ExtractStatus status, final String urlCheck, final String blobName, final String zippedBlobName, final String transactionId) {
        DataExtractStatus dataExtractStatus = getDataExtractStatusByRequestUrl(urlCheck);
        if (dataExtractStatus == null) {

            dataExtractStatus = new DataExtractStatus(extractName, null, null, urlCheck, null, transactionId);
        }
        setExtractValues(dataExtractStatus, status, blobName, zippedBlobName, transactionId);

        try {
            dataExtractStatusRepository.save(dataExtractStatus);
        } catch (DuplicateKeyException ex) {
            dataExtractStatus = getDataExtractStatusByRequestUrl(urlCheck);
            setExtractValues(dataExtractStatus, status, blobName, zippedBlobName, transactionId);
            dataExtractStatusRepository.save(dataExtractStatus);
        }
        return dataExtractStatus;
    }

    private void setExtractValues(DataExtractStatus dataExtractStatus, ExtractStatus status, String blobName, String zippedBlobName, String transactionId) {
        dataExtractStatus.setExtractStatus(status);
        dataExtractStatus.setExtractTime(DataExtractTimeUtils.getCurrentTime());
        dataExtractStatus.setBlobName(blobName);
        dataExtractStatus.setZippedBlobName(zippedBlobName);
        dataExtractStatus.setTransactionId(transactionId);
    }

    private String getBlobName(final String timestamp, final String extension) {
        return parallelExtractName + timestamp + extension;
    }

    public boolean isDataExtractionRunning(final DataExtractStatus dataExtractStatus) {
        return dataExtractStatus != null && (STARTED == dataExtractStatus.getExtractStatus() || IN_PROGRESS == dataExtractStatus.getExtractStatus());
    }

    public boolean isDataExtractFailed(final DataExtractStatus dataExtractStatus, final String extractType) {
        return isOldDataExtractHeartbeat(dataExtractStatus, extractType) && isOldDataExtractTime(dataExtractStatus, extractType);
    }

    public boolean needNewExtract(final DataExtractStatus dataExtractStatus, final String extractType) {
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
                return hasExpired(dataExtractStatus, extractType);
            }
            case FAILED: {
                return true;
            }
            default: {
                throw new IllegalArgumentException("Unexpected extract status: " + extractStatus);
            }
        }
    }

    private boolean hasExpired(final DataExtractStatus dataExtractStatus, final String extractType) {
        return DataExtractTimeUtils.hasExpired(dataExtractStatus.getExtractTime(), parallelDataExtractUtils.getExtractInterval(extractType));
    }

    private String getCurrentTimestampAsString() {
        final LocalDateTime localDateTime =  LocalDateTime.now();
        return localDateTime.format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmssSSS"));
    }

    private boolean isOldDataExtractTime(final DataExtractStatus dataExtractStatus, final String extractType) {
        return !isDataExtractWithExtractTime(dataExtractStatus) || isOldTime(dataExtractStatus.getExtractTime(), extractType);
    }

    private boolean isOldDataExtractHeartbeat(final DataExtractStatus dataExtractStatus, final String extractType) {
        return !isDataExtractWithHeartbeat(dataExtractStatus) || isOldTime(dataExtractStatus.getHeartbeat(), extractType);
    }

    private boolean isDataExtractWithHeartbeat(final DataExtractStatus dataExtractStatus) {
        return dataExtractStatus.getHeartbeat() != null;
    }

    private boolean isDataExtractWithExtractTime(final DataExtractStatus dataExtractStatus) {
        return dataExtractStatus.getExtractTime() != null;
    }

    private boolean isOldTime(final Instant time, final String extractType) {
        final Instant currentTime = DataExtractTimeUtils.getCurrentTime();
        final long ageInSeconds = Duration.between(time, currentTime).getSeconds();
        return ageInSeconds > parallelDataExtractUtils.getMaxHeartbeatAgeInSec(extractType);
    }

    public boolean isDataExtractionRunningOrRestarted(final DataExtractStatus dataExtractStatus) {
        return dataExtractStatus != null && (STARTED == dataExtractStatus.getExtractStatus() || IN_PROGRESS == dataExtractStatus.getExtractStatus() || RESTARTED == dataExtractStatus.getExtractStatus());
    }

}
