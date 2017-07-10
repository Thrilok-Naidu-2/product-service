package com.marksandspencer.dataextract.service;

import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.configuration.ProductConfig;
import com.marksandspencer.dataextract.domain.ExtractStatus;
import com.marksandspencer.dataextract.exception.ChunkExtractException;
import com.marksandspencer.dataextract.exception.NoExtractCreatedException;
import com.marksandspencer.dataextract.helper.ExtractUtility;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static com.marksandspencer.dataextract.domain.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.ExtractStatus.FAILED;

@Service
public class AsyncExtractor {

	private final Log logger = LogFactory.getLog(getClass());

	private final CloudBlobService cloudBlobService;

	private final DataExtractStatusHelper statusHelper;

	private final ExtractUtility extractUtility;

	private final Chunker chunker;

	private final ChunkExtractor chunkExtractor;

	private final ProductConfig productConfig;

	@Autowired
	public AsyncExtractor(
			CloudBlobService cloudBlobService,
			DataExtractStatusHelper statusHelper,
			ExtractUtility extractUtility,
			Chunker chunker,
			ChunkExtractor chunkExtractor,
			ProductConfig productConfig) {
		this.cloudBlobService = cloudBlobService;
		this.statusHelper = statusHelper;
		this.extractUtility = extractUtility;
		this.chunker = chunker;
		this.chunkExtractor = chunkExtractor;
		this.productConfig = productConfig;
	}

	@Async
	public Future<String> startDataExtractAsync() {
		//Please note that the STARTED status need to be set by the client before calling this method.
		//The reason is to be able to return the right status and timing information in the response to the client
		//that would not be easily achievable if the status is set in this method.
		try {
			final List<Pageable> pageRequests = chunker.getPageRequests();

			final ConcurrentHashMap chunkExtractFiles = new ConcurrentHashMap(pageRequests.size());

			ExecutorService executor = Executors.newFixedThreadPool(productConfig.getQueryThreadNo());

			pageRequests.forEach(pageRequest -> executor.execute(() -> extractChunkWithRetry(pageRequest, chunkExtractFiles)));

			executor.shutdown();

			executor.awaitTermination(productConfig.getEstimatedTimeToCreateInSec() * 2, TimeUnit.SECONDS);

			if (pageRequests.size() != chunkExtractFiles.size()) {
				//TODO: provide the failed chunks number instead of just an overall number
				throw new ChunkExtractException("Some chunks failed. Successful: " + chunkExtractFiles.size() + " out of: " + pageRequests.size());
			}

			logger.debug("Processed chunks: No: " + chunkExtractFiles.size() + "; Details: " + chunkExtractFiles);

			//TODO: provide the chunk files in order to be more future proof (atm not a req, but easily can be)
			String mergedExtractFilePath = extractUtility.mergeJsonArrayChunkFiles(chunkExtractFiles.values());

			logger.debug("Uploading merged extract: " + mergedExtractFilePath);
			cloudBlobService.uploadDataExtract(mergedExtractFilePath);

			setExtractStatusWithRetry(COMPLETED);

			//TODO: cleaning up files? (could be based on env config)
		} catch (Throwable throwable) {
			logger.error("Data extract failed", throwable);

			setExtractionStatusIgnoreError(FAILED);
			throw new NoExtractCreatedException(throwable.getMessage());
		}
		return new AsyncResult<>("");
	}

	/**
	 * Attempts to save the status but ignores any kind of exception in case of failure.
	 * Should be used only when trying to save the state for a previous error
	 * and therefore enough to report the original error.
	 */
	private void setExtractionStatusIgnoreError(ExtractStatus status) {
		try {
			statusHelper.setExtractionStatus(status);
		} catch (Throwable throwable) {
			logger.warn("Failed to set extract status to `" + status, throwable);
		}
	}

	private void setExtractStatusWithRetry(ExtractStatus status) {
		int maxAttempts = productConfig.getMaxAttempts();

		for (int attempt = 1; attempt <= maxAttempts; attempt++) {
			try {
				statusHelper.setExtractionStatus(status);
				break;
			} catch (Throwable throwable) {
				if (attempt < maxAttempts) {
					logger.warn("Failed to set extract status to '" + status + "'. Attempt: " + attempt, throwable);
					waitBetweenAttempts();
				} else {
					logger.error("Failed to set extract status to '" + status + "'. Max attempts reached: " + maxAttempts, throwable);
					throw throwable;
				}
			}
		}
	}

	private void extractChunkWithRetry(Pageable pageRequest, ConcurrentHashMap chunkExtractFiles) {
		int maxAttempts = productConfig.getMaxAttempts();

		for (int attempt = 1; attempt <= maxAttempts; attempt++) {
			try {
				chunkExtractor.extractChunk(pageRequest, chunkExtractFiles);
				break;
			} catch (Throwable throwable) {
				if (attempt < maxAttempts) {
					logger.warn("Extract failed for chunk [" + pageRequest.getPageNumber() + "]. Attempt: " + attempt, throwable);
					waitBetweenAttempts();
				} else {
					logger.error("Extract failed for chunk [" + pageRequest.getPageNumber() + "]. Max attempts reached: " + maxAttempts, throwable);
					throw throwable;

				}
			}
		}
	}

	private void waitBetweenAttempts() {
		try {
			Thread.sleep(productConfig.getWaitBetweenAttemptsMs());
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
	}

}
