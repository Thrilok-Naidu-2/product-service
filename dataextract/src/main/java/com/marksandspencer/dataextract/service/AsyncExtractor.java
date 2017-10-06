package com.marksandspencer.dataextract.service;

import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.dataextract.configuration.DataExtractBlobContext;
import com.marksandspencer.dataextract.configuration.ChunkedProcessingConfig;
import com.marksandspencer.dataextract.exception.NoExtractCreatedException;
import com.marksandspencer.dataextract.helper.DataExtractUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.FAILED;
import static java.util.concurrent.Executors.newFixedThreadPool;
import static java.util.concurrent.TimeUnit.SECONDS;

@Service
public class AsyncExtractor {

	private final Log logger = LogFactory.getLog(getClass());

	private final BlobManager blobManager;

	private final DataExtractBlobContext blobContext;

	private final FailSafeDataExtractStatusHelper statusHelper;

	private final DataExtractUtils dataExtractUtils;

	private final Chunker chunker;

	private final FailSafeChunkExtractor chunkExtractor;

	private final ChunkedProcessingConfig processingConfig;

	@Autowired
	public AsyncExtractor(
			BlobManager blobManager,
			DataExtractBlobContext blobContext,
			FailSafeDataExtractStatusHelper statusHelper,
			DataExtractUtils dataExtractUtils,
			Chunker chunker,
			FailSafeChunkExtractor chunkExtractor,
			ChunkedProcessingConfig processingConfig) {
		this.blobManager = blobManager;
		this.blobContext = blobContext;
		this.statusHelper = statusHelper;
		this.dataExtractUtils = dataExtractUtils;
		this.chunker = chunker;
		this.chunkExtractor = chunkExtractor;
		this.processingConfig = processingConfig;
	}

	@Async
	public Future<String> startDataExtractAsync() {
		//Please note that the STARTED status need to be set by the client before calling this method.
		//The reason is to be able to return the right status and timing information in the response to the client
		//that would not be easily achievable if the status is set in this method.
		try {
			final List<Pageable> chunkRequests = chunker.getChunkRequests();

			final ConcurrentHashMap<Pageable, String> chunksWithExtractFiles = new ConcurrentHashMap<>(chunkRequests.size());

			ExecutorService executor = newFixedThreadPool(processingConfig.getQueryThreadNo());

			chunkRequests.forEach(chunkRequest -> executor.execute(() -> chunkExtractor.extractChunkRetryIfFails(chunkRequest, chunksWithExtractFiles)));

			executor.shutdown();

			executor.awaitTermination(blobContext.getEstimatedTimeToCreateInSec() * 2, SECONDS);

			chunker.verifyAllChunksSucceeded(chunkRequests, chunksWithExtractFiles);

			List<String> chunkExtractFilesInOrder = chunker.getChunkExtractFilesInOrder(chunksWithExtractFiles);

			String mergedExtractFile = dataExtractUtils.mergeJsonArrayChunkFiles(chunkExtractFilesInOrder);

			logger.debug("Uploading merged extract: " + mergedExtractFile);
			blobManager.uploadFile(mergedExtractFile);

			statusHelper.setExtractStatusRetryIfFails(COMPLETED);

			deleteTempFiles(chunkExtractFilesInOrder, mergedExtractFile);

		} catch (Throwable throwable) {
			logger.error("Data extract failed", throwable);

			statusHelper.setExtractionStatusIgnoreError(FAILED);
			throw new NoExtractCreatedException(throwable.getMessage());
		}
		return new AsyncResult<>("");
	}

	private void deleteTempFiles(Collection<String> chunkExtractFiles, String mergedExtractFile) {
		if (processingConfig.isDeleteTempFiles()) {
			Set<String> filesToDelete = new HashSet<>(chunkExtractFiles);
			filesToDelete.add(mergedExtractFile);
			dataExtractUtils.deleteFilesIgnoreError(filesToDelete);
		}
	}

}
