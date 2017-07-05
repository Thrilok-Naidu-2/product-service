package com.marksandspencer.dataextract.service;

import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.domain.ExtractStatus;
import com.marksandspencer.dataextract.domain.Product;
import com.marksandspencer.dataextract.exception.NoExtractCreatedException;
import com.marksandspencer.dataextract.helper.ExtractUtility;
import com.marksandspencer.dataextract.repository.ProductRepository;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.Future;

import static com.marksandspencer.dataextract.domain.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.ExtractStatus.FAILED;

@Service
public class AsyncExtractor {

    private final Log logger = LogFactory.getLog(getClass());

    private final ProductRepository productRepository;

    private final CloudBlobService cloudBlobService;

    private final ExtractUtility extractUtility;

    private final DataExtractStatusHelper statusHelper;

    @Autowired
    public AsyncExtractor(
            final ProductRepository productRepository,
            final CloudBlobService cloudBlobService,
            final ExtractUtility extractUtility,
            final DataExtractStatusHelper statusHelper) {
        this.productRepository = productRepository;
        this.cloudBlobService = cloudBlobService;
        this.extractUtility = extractUtility;
        this.statusHelper = statusHelper;
    }

    @Async
    public Future<String> startDataExtractAsync() {
        //Please note that the STARTED status need to be set by the client before calling this method.
        //The reason is to be able to return the right status and timing information in the response to the client
        //that would not be easily achievable if the status is set in this method.
        try {
            logger.debug("Getting all documents for extract");
            final List<Product> products = productRepository.findAll();

            logger.debug("Creating JSON file for extract");
            final String jsonExtract = extractUtility.createJsonFile(products);

            logger.debug("Uploading JSON file to blob store");
            cloudBlobService.uploadDataExtract(jsonExtract);

            logger.debug("Setting extract status to " + COMPLETED);
            statusHelper.setExtractionStatus(COMPLETED);
        } catch (Throwable throwable) {
            logger.error("Extraction failed", throwable);

            logger.debug("Setting extract status to " + FAILED);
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
    private void setExtractionStatusIgnoreError(final ExtractStatus status) {
        try {
            logger.debug("Setting extract status to " + status);
            statusHelper.setExtractionStatus(status);
        } catch (Throwable throwable) {
            logger.warn("Failed to set extract status to `" + status);
        }
    }

}
