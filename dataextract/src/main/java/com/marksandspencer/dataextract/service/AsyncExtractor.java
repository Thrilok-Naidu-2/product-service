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

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

import static com.marksandspencer.dataextract.domain.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.ExtractStatus.FAILED;
import static java.util.concurrent.Executors.newFixedThreadPool;
import static java.util.concurrent.TimeUnit.SECONDS;
import static java.util.stream.Collectors.toList;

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
			final List<Pageable> chunkRequests = chunker.getChunkRequests();

			final ConcurrentHashMap<Pageable, String> chunksWithExtractFiles = new ConcurrentHashMap<>(chunkRequests.size());

			ExecutorService executor = newFixedThreadPool(productConfig.getQueryThreadNo());

			chunkRequests.forEach(chunkRequest -> executor.execute(() -> extractChunkRetryIfFails(chunkRequest, chunksWithExtractFiles)));

			executor.shutdown();

			executor.awaitTermination(productConfig.getEstimatedTimeToCreateInSec() * 2, SECONDS);

			verifyAllChunksSucceeded(chunkRequests, chunksWithExtractFiles);

			List<String> chunkExtractFilesInOrder = getChunkExtractFilesInOrder(chunksWithExtractFiles);

			String mergedExtractFile = extractUtility.mergeJsonArrayChunkFiles(chunkExtractFilesInOrder);

			logger.debug("Uploading merged extract: " + mergedExtractFile);
			cloudBlobService.uploadDataExtract(mergedExtractFile);

			setExtractStatusRetryIfFails(COMPLETED);

			deleteTempFiles(chunkExtractFilesInOrder, mergedExtractFile);

		} catch (Throwable throwable) {
			logger.error("Data extract failed", throwable);

			setExtractionStatusIgnoreError(FAILED);
			throw new NoExtractCreatedException(throwable.getMessage());
		}
		return new AsyncResult<>("");
	}

	private void verifyAllChunksSucceeded(List<Pageable> chunkRequests, Map<Pageable, String> chunksWithExtractFiles) {
		if (chunkRequests.size() != chunksWithExtractFiles.size()) {
			List<Pageable> failedChunks = getFailedChunks(chunkRequests, chunksWithExtractFiles);
			List<Integer> failedChunkIds = failedChunks.stream().map(Pageable::getPageNumber).sorted().collect(toList());
			throw new ChunkExtractException("The following chunk(s) failed: " + failedChunkIds);
		}
	}

	private List<Pageable> getFailedChunks(List<Pageable> chunkRequests, Map<Pageable, String> chunksWithExtractFiles) {
		Set<Pageable> processedChunks = chunksWithExtractFiles.keySet();
		return chunkRequests.stream().filter(pr -> !processedChunks.contains(pr)).collect(toList());
	}

	private List<String> getChunkExtractFilesInOrder(Map<Pageable, String> chunksWithExtractFiles) {
		List<Pageable> chunksInOrder = getChunksInOrder(chunksWithExtractFiles);
		return chunksInOrder.stream().map(chunksWithExtractFiles::get).collect(toList());
	}

	private List<Pageable> getChunksInOrder(Map<Pageable, String> chunksWithExtractFiles) {
		return chunksWithExtractFiles.keySet().stream().sorted(Comparator.comparing(Pageable::getPageNumber)).collect(toList());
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

	private void setExtractStatusRetryIfFails(ExtractStatus status) {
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

	private void extractChunkRetryIfFails(Pageable chunkRequest, ConcurrentHashMap<Pageable, String> chunksWithExtractFiles) {
		int maxAttempts = productConfig.getMaxAttempts();

		for (int attempt = 1; attempt <= maxAttempts; attempt++) {
			try {
				chunkExtractor.extractChunk(chunkRequest, chunksWithExtractFiles);
				break;
			} catch (Throwable throwable) {
				if (attempt < maxAttempts) {
					logger.warn("Extract failed for chunk [" + chunkRequest.getPageNumber() + "]. Attempt: " + attempt, throwable);
					waitBetweenAttempts();
				} else {
					logger.error("Extract failed for chunk [" + chunkRequest.getPageNumber() + "]. Max attempts reached: " + maxAttempts, throwable);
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

	private void deleteTempFiles(List<String> chunkExtractFiles, String mergedExtractFile) {
		if (productConfig.isDeleteTempFiles()) {
			List<String> filesToDelete = new ArrayList<>(chunkExtractFiles);
			filesToDelete.add(mergedExtractFile);
			extractUtility.deleteFiles(filesToDelete);
		}
	}

}
