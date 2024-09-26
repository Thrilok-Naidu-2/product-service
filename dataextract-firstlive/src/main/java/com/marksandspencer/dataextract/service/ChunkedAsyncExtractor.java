package com.marksandspencer.dataextract.service;

import com.marksandspencer.blob.exception.ExtractUploadConfirmationException;
import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.dataextract.configuration.ChunkedProcessingConfig;
import com.marksandspencer.dataextract.domain.StatusEventRequest;
import com.marksandspencer.dataextract.exception.NoExtractCreatedException;
import com.marksandspencer.dataextract.helper.DataExtractUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.FAILED;
import static java.util.concurrent.Executors.newFixedThreadPool;
import static java.util.concurrent.TimeUnit.SECONDS;

public class ChunkedAsyncExtractor<T> implements AsyncExtractor {

    private final Log logger = LogFactory.getLog(getClass());

    private final BlobManager jsonBlobManager;

    private final BlobManager zippedBlobManager;

    private final FailSafeDataExtractStatusHelper statusHelper;

    private final DataExtractUtils dataExtractUtils;

    private final Chunker<T> chunker;

    private final FailSafeChunkExtractor<T> chunkExtractor;

    private final ChunkedProcessingConfig chunkedProcessingConfig;

    private static final int WAITING_TIME_MS = 600000; //5 MIN

    private static final int SLEEPING_TIME_MS = 10000; // 5 Seconds

    public ChunkedAsyncExtractor(
            final BlobManager blobManager,
            final BlobManager zippedBlobManager,
            final FailSafeDataExtractStatusHelper statusHelper,
            final DataExtractUtils dataExtractUtils,
            final Chunker<T> chunker,
            final FailSafeChunkExtractor<T> chunkExtractor,
            final ChunkedProcessingConfig chunkedProcessingConfig) {
        this.jsonBlobManager = blobManager;
        this.zippedBlobManager = zippedBlobManager;
        this.statusHelper = statusHelper;
        this.dataExtractUtils = dataExtractUtils;
        this.chunker = chunker;
        this.chunkExtractor = chunkExtractor;
        this.chunkedProcessingConfig = chunkedProcessingConfig;
    }


    @Async
    @Override
    public Future<String> startDataExtractAsync(final StatusEventRequest statusEventRequest) {
        try {
            final List<Pageable> chunkRequests = chunker.getChunkRequests(statusEventRequest.getStatus());
            final ConcurrentHashMap<Pageable, String> chunksWithExtractFiles = new ConcurrentHashMap<>(chunkRequests.size());
            final ExecutorService executor = newFixedThreadPool(chunkedProcessingConfig.getQueryThreadNo());
            chunkRequests.forEach(chunkRequest -> executor.execute(() -> chunkExtractor.extractChunkRetryIfFails(chunkRequest, chunksWithExtractFiles, statusEventRequest.getStatus())));
            executor.shutdown();
            executor.awaitTermination(chunkedProcessingConfig.getEstimatedTimeToCreateInSec() * 2L, SECONDS);
            chunker.verifyAllChunksSucceeded(chunkRequests, chunksWithExtractFiles);
            final List<String> chunkExtractFilesInOrder = chunker.getChunkExtractFilesInOrder(chunksWithExtractFiles);
            final String mergedExtractFile = dataExtractUtils.mergeJsonArrayChunkFiles(chunkExtractFilesInOrder);
            try {
                logger.debug("Uploading merged extract: " + mergedExtractFile);
                jsonBlobManager.uploadFileAndWaitForCompletion(mergedExtractFile, WAITING_TIME_MS, SLEEPING_TIME_MS);
            } catch (ExtractUploadConfirmationException exception) {
                logger.error("Merged extract upload confirmation timedout " + exception.getMessage(), exception);
            }
            final String zippedExtractFile = dataExtractUtils.compress(mergedExtractFile);
            try {
                logger.debug("Uploading zipped extract: " + zippedExtractFile);
                zippedBlobManager.uploadFileAndWaitForCompletion(zippedExtractFile, WAITING_TIME_MS, SLEEPING_TIME_MS);
            } catch (ExtractUploadConfirmationException exception) {
                logger.error("Zipped extract upload confirmation timedout " + exception.getMessage(), exception);
            }
            statusHelper.setExtractStatusRetryIfFails(COMPLETED, statusEventRequest.getUrl());
            deleteTempFiles(chunkExtractFilesInOrder, mergedExtractFile, zippedExtractFile);
        } catch (Exception e) {
            logger.error("Data extract failed", e);
            statusHelper.setExtractionStatusIgnoreError(FAILED, statusEventRequest.getUrl());
            throw new NoExtractCreatedException(e.getMessage());
        }
        return new CompletableFuture<>();
    }

    private void deleteTempFiles(final Collection<String> chunkExtractFiles, final String mergedExtractFile, final String zippedExtractFile) {
        if (chunkedProcessingConfig.isDeleteTempFiles()) {
            final Set<String> filesToDelete = new HashSet<>(chunkExtractFiles);
            filesToDelete.add(mergedExtractFile);
            dataExtractUtils.deleteFilesIgnoreError(filesToDelete);
        }
    }

}
