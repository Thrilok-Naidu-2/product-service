package com.marksandspencer.dataextract.service;

import com.marksandspencer.blob.exception.ExtractUploadConfirmationException;
import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.dataextract.configuration.Constant;
import com.marksandspencer.dataextract.domain.Product;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.exception.NoExtractCreatedException;
import com.marksandspencer.dataextract.helper.ExtractUtility;
import com.marksandspencer.dataextract.repository.ProductStatusEventRepository;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.Future;

import static com.marksandspencer.dataextract.domain.status.DataExtractStatus.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.status.DataExtractStatus.ExtractStatus.FAILED;

@Service
public class ProductStatusAsyncExtractor {

    private final Log logger = LogFactory.getLog(getClass());

    private final ProductStatusEventRepository productStatusEventRepository;

    private final BlobManager productBlobManagerJson;

    private final BlobManager productBlobManagerZipped;

    private final ExtractUtility extractUtility;

    private final DataExtractStatusHelper statusHelper;

    private static final int WAITING_TIME_MS = 300000; //5 MIN

    private static final int SLEEPING_TIME_MS = 5000; // 5 Seconds

    @Autowired
    public ProductStatusAsyncExtractor(
            final ProductStatusEventRepository productStatusEventRepository,
            @Qualifier(value = "productBlobManagerJson") final BlobManager productBlobManagerJson,
            @Qualifier(value = "productBlobManagerZipped") final BlobManager productBlobManagerZipped,
            final ExtractUtility extractUtility,
            final DataExtractStatusHelper statusHelper) {
        this.productStatusEventRepository = productStatusEventRepository;
        this.productBlobManagerJson = productBlobManagerJson;
        this.productBlobManagerZipped = productBlobManagerZipped;
        this.extractUtility = extractUtility;
        this.statusHelper = statusHelper;
    }

    @Async
    public Future<String> startDataExtractAsync() {
        try {
            // TODO: Externalize status
            final List<Product> productStatusEvents = productStatusEventRepository.findByStatus("05");
            final String jsonExtract = extractUtility.createJsonFile(productStatusEvents);
            try {
                logger.debug("Uploading json extract: " + jsonExtract);
                productBlobManagerJson.uploadFileAndWaitForCompletion(jsonExtract , WAITING_TIME_MS , SLEEPING_TIME_MS);
            } catch (ExtractUploadConfirmationException exception) {
                logger.error("Json extract upload confirmation timedout " + exception.getMessage() , exception);
            }

            final String zippedExtractFile = extractUtility.compress(jsonExtract);

            try {
                // this is the zip file ... need to make zip the same extract
                logger.debug("Uploading zipped extract: " + zippedExtractFile);
                productBlobManagerZipped.uploadFileAndWaitForCompletion(zippedExtractFile , WAITING_TIME_MS , SLEEPING_TIME_MS);
            } catch (ExtractUploadConfirmationException exception) {
                logger.error("Zipped extract upload confirmation timedout " + exception.getMessage() , exception);
            }

            statusHelper.setExtractionStatus(COMPLETED, Constant.EXTRACT_NAME);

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
    private void setExtractionStatusIgnoreError(final DataExtractStatus.ExtractStatus status) {
        try {
            statusHelper.setExtractionStatus(status, Constant.EXTRACT_NAME);
        } catch (Throwable throwable) {
            //TODO: logging could be useful (once we agree on a logging policy), but exception should not bubble up from this method
        }
    }

}
