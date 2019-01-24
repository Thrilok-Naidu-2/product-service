package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.configuration.CommonProcessingConfig;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.domain.status.ExtractStatus;
import com.marksandspencer.dataextract.helper.DataExtractTimeUtils;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


import static com.marksandspencer.dataextract.domain.status.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;

public class DataExtractStatusHelper {

	private final DataExtractStatusRepository dataExtractStatusRepository;

	private final DataExtractTimeUtils dataExtractTimeUtils;


	private final CommonProcessingConfig processingConfig;

	private final String dataextractExtension = ".json";

	private final String zippedDataextractExtension = ".json.gz";

	private final String parallelExtractName = "extract";

	public DataExtractStatusHelper(DataExtractStatusRepository dataExtractStatusRepository, DataExtractTimeUtils dataExtractTimeUtils, CommonProcessingConfig processingConfig) {
		this.dataExtractStatusRepository = dataExtractStatusRepository;
		this.dataExtractTimeUtils = dataExtractTimeUtils;
		this.processingConfig = processingConfig;
	}

//	public DataExtractStatus getDataExtractStatus() {
//		return dataExtractStatusRepository.findByExtractName(extractName);
//	}
//
//	public DataExtractStatus setExtractionStatus(ExtractStatus status, final String transactionId) {
//		DataExtractStatus dataExtractStatus = getDataExtractStatus();
//		if (dataExtractStatus == null) {
//			dataExtractStatus = new DataExtractStatus(dataExtractStatus.getExtractName(), null, null, null, null, transactionId );
//		}
//		dataExtractStatus.setExtractStatus(status);
//		dataExtractStatus.setExtractTime(dataExtractTimeUtils.getCurrentTime());
//
//		dataExtractStatusRepository.save(dataExtractStatus);
//
//		return dataExtractStatus;
//	}

	public boolean isDataExtractionRunning(DataExtractStatus dataExtractStatus) {
		return dataExtractStatus != null && (STARTED == dataExtractStatus.getExtractStatus() || IN_PROGRESS == dataExtractStatus.getExtractStatus());
	}

	public boolean needNewExtract(DataExtractStatus dataExtractStatus) {
		if (dataExtractStatus == null) {
			return true;
		}

		ExtractStatus extractStatus = dataExtractStatus.getExtractStatus();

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

	public DataExtractStatus getDataExtractStatusByRequestUrl(final String extractName, final String extractUrl) {
		return dataExtractStatusRepository.findByExtractNameAndExtractUrl(extractName, extractUrl);
	}

	private boolean hasExpired(DataExtractStatus dataExtractStatus) {
		return dataExtractTimeUtils.hasExpired(dataExtractStatus.getExtractTime());
	}

//	public String getExtractName() {
//		return extractName;
//	}

	public DataExtractStatus setExtractionStatusByUrl(final ExtractStatus status, final String urlCheck, final DataExtractStatus previousDataExtractStatus, final String extractName, final String transactionId) {

		return setExtractionStatusByUrl(status, urlCheck, previousDataExtractStatus.getBlobName(), previousDataExtractStatus.getZippedBlobName(), extractName, transactionId);
	}

	public DataExtractStatus setExtractionStatusByUrl(final ExtractStatus status, final String urlCheck, final String extractName, final String transactionId) {
		final String blobName = getBlobName(getCurrentTimestampAsString(), dataextractExtension);
		final String zippedBlobName = getBlobName(getCurrentTimestampAsString(), zippedDataextractExtension);
		return setExtractionStatusByUrl(status, urlCheck, blobName, zippedBlobName, extractName, transactionId);
	}

	public DataExtractStatus setExtractionStatusByUrl(final ExtractStatus status, final String urlCheck, final String blobName, final String zippedBlobName, final String extractName, final String transactionId) {
		DataExtractStatus dataExtractStatus = getDataExtractStatusByRequestUrl(extractName, urlCheck);
		if (dataExtractStatus == null) {
			dataExtractStatus = new DataExtractStatus(extractName, null, null, urlCheck, null, transactionId);
		}
		dataExtractStatus.setExtractStatus(status);
		dataExtractStatus.setExtractTime(dataExtractTimeUtils.getCurrentTime());
		dataExtractStatus.setBlobName(blobName);
		dataExtractStatus.setZippedBlobName(zippedBlobName);
		dataExtractStatusRepository.save(dataExtractStatus);

		return dataExtractStatus;
	}

	private String getBlobName(final String timestamp, final String extension) {
		return parallelExtractName + timestamp + extension;

	}

	private String getCurrentTimestampAsString() {
		final LocalDateTime localDateTime = LocalDateTime.now();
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
		final Instant currentTime = dataExtractTimeUtils.getCurrentTime();
		final long ageInSeconds = Duration.between(time, currentTime).getSeconds();
		return ageInSeconds > processingConfig.getMaxHeartbeatAgeInSec();
	}

	public boolean isDataExtractFailed(final DataExtractStatus dataExtractStatus) {
		return isOldDataExtractHeartbeat(dataExtractStatus) && isOldDataExtractTime(dataExtractStatus);
	}

}