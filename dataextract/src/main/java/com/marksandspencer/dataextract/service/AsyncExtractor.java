package com.marksandspencer.dataextract.service;

import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.configuration.ProductConfig;
import com.marksandspencer.dataextract.domain.ExtractStatus;
import com.marksandspencer.dataextract.domain.Product;
import com.marksandspencer.dataextract.exception.NoExtractCreatedException;
import com.marksandspencer.dataextract.exception.RuntimeExceptionWrapper;
import com.marksandspencer.dataextract.helper.ExtractUtility;
import com.marksandspencer.dataextract.repository.ProductRepository;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.time.Duration;
import java.time.Instant;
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

	private final ProductRepository productRepository;

	private final CloudBlobService cloudBlobService;

	private final ExtractUtility extractUtility;

	private final DataExtractStatusHelper statusHelper;

	private final Chunker chunker;

	private final ProductConfig productConfig;

	@Autowired
	public AsyncExtractor(
			ProductRepository productRepository,
			CloudBlobService cloudBlobService,
			ExtractUtility extractUtility,
			DataExtractStatusHelper statusHelper,
			Chunker chunker,
			ProductConfig productConfig) {
		this.productRepository = productRepository;
		this.cloudBlobService = cloudBlobService;
		this.extractUtility = extractUtility;
		this.statusHelper = statusHelper;
		this.chunker = chunker;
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

			pageRequests.forEach(pageRequest -> executor.execute(() -> extractChunk(pageRequest, chunkExtractFiles)));

			executor.shutdown();

			executor.awaitTermination(productConfig.getEstimatedTimeToCreateInSec() * 2, TimeUnit.SECONDS);

			Assert.isTrue(pageRequests.size() == chunkExtractFiles.size());

			//TODO: we may or may not want to keep the order. If we want, need to change the code
			String mergedExtractFilePath = extractUtility.mergeJsonArrayChunkFiles(chunkExtractFiles.values());
			logger.debug("Merged extract file: " + mergedExtractFilePath);

			cloudBlobService.uploadDataExtract(mergedExtractFilePath);

			statusHelper.setExtractionStatus(COMPLETED);
		} catch (Throwable throwable) {
			logger.error("Extraction failed", throwable);

			setExtractionStatusIgnoreError(FAILED);
			throw new NoExtractCreatedException(throwable.getMessage());
		}
		return new AsyncResult<>("");
	}

	private String appendFiles(final ConcurrentHashMap chunkExtractFiles) {
		return null;
	}

	private void extractChunk(Pageable pageRequest, ConcurrentHashMap chunkExtractFiles) {
		try {
			logger.info("Chunk [" + pageRequest.getPageNumber() + "] started");
			Instant startTime = Instant.now();

			Page<Product> productPage = productRepository.findAll(pageRequest);

			Instant endTime = Instant.now();

			//TODO: AOP alraedy provides info about this at debug level, just more difficult to see. (enter-exit method). This can be removed after tests.
			logger.debug("Chunk [" + pageRequest.getPageNumber() + "] duration : " + Duration.between(startTime, endTime));

			List<Product> products = productPage.getContent();

			String jsonExtractFilePath = extractUtility.createJsonFile(products);
			logger.debug("Extract file for chunk [" + pageRequest.getPageNumber() + "]: " + jsonExtractFilePath);

			chunkExtractFiles.put(pageRequest, jsonExtractFilePath);

		} catch (Throwable throwable) {
			//Need to re-throw the exception as RuntimeException because the caller cannot handle methods references with checked exceptions
			throw new RuntimeExceptionWrapper(throwable);
		}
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
			logger.warn("Failed to set extract status to `" + status);
		}
	}

}
