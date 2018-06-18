package com.marksandspencer.dataextract.service;

import com.marksandspencer.blob.exception.ExtractUploadConfirmationException;
import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.dataextract.configuration.Constant;
import com.marksandspencer.dataextract.domain.ExtractStatus;
import com.marksandspencer.dataextract.domain.Product;
import com.marksandspencer.dataextract.domain.ProductWithDeliveryData;
import com.marksandspencer.dataextract.exception.NoExtractCreatedException;
import com.marksandspencer.dataextract.helper.ExtractUtility;
import com.marksandspencer.dataextract.repository.ProductRepository;
import com.marksandspencer.dataextract.repository.SupplyChainRepository;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.Future;

import static com.marksandspencer.dataextract.domain.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.ExtractStatus.FAILED;

@Service
public class DeliveryAsyncExtractorData {

    private final Log logger = LogFactory.getLog(getClass());

    private final SupplyChainRepository supplyChainRepository;

    private final BlobManager deliveryBlobManagerJson;

    private final BlobManager deliveryBlobManagerZipped;

    private final ExtractUtility extractUtility;

    private final DataExtractStatusHelper statusHelper;

    private static final int WAITING_TIME_MS = 300000; //5 MIN

    private static final int SLEEPING_TIME_MS = 5000; // 5 Seconds



    @Autowired
    public DeliveryAsyncExtractorData(
            final SupplyChainRepository supplyChainRepository,
            @Qualifier(value = "deliveryBlobManagerJson") final BlobManager deliveryBlobManagerJson,
            @Qualifier(value = "deliveryBlobManagerZipped") final BlobManager deliveryBlobContextZipped,
            final ExtractUtility extractUtility,
            final DataExtractStatusHelper statusHelper) {
        this.supplyChainRepository = supplyChainRepository;
        this.deliveryBlobManagerJson = deliveryBlobManagerJson;
        this.deliveryBlobManagerZipped = deliveryBlobContextZipped;
        this.extractUtility = extractUtility;
        this.statusHelper = statusHelper;
    }

    @Async
    public Future<String> startDataExtractAsync() {
        try {
            final List<ProductWithDeliveryData>  deliveryData = supplyChainRepository.findByDeliveryDataNotNull();
            final String jsonExtract = extractUtility.createDeliveryJsonFile(deliveryData);
            try {
                logger.debug("Uploading json extract: " + jsonExtract);
                deliveryBlobManagerJson.uploadFileAndWaitForCompletion(jsonExtract , WAITING_TIME_MS , SLEEPING_TIME_MS);
            } catch (ExtractUploadConfirmationException exception) {
                logger.error("Json extract upload confirmation timedout " + exception.getMessage() , exception);
            }

            final String zippedExtractFile = extractUtility.compress(jsonExtract);

            try {
                // this is the zip file ... need to make zip the same extract
                logger.debug("Uploading zipped extract: " + zippedExtractFile);
                deliveryBlobManagerZipped.uploadFileAndWaitForCompletion(zippedExtractFile , WAITING_TIME_MS , SLEEPING_TIME_MS);
            } catch (ExtractUploadConfirmationException exception) {
                logger.error("Zipped extract upload confirmation timedout " + exception.getMessage() , exception);
            }

            statusHelper.setExtractionStatus(COMPLETED, Constant.EXTRACT_NAME_DELIVERY_DATA);

        } catch (Throwable throwable) {
            logger.error("Data extract failed", throwable);

            setExtractionDeliveryDataStatusIgnoreError(FAILED);
            throw new NoExtractCreatedException(throwable.getMessage());
        }
        return new AsyncResult<>("");
    }

    /**
     * Attempts to save the status but ignores any kind of exception in case of failure.
     * Should be used only when trying to save the state for a previous error
     * and therefore enough to report the original error.
     */
    private void setExtractionDeliveryDataStatusIgnoreError(final ExtractStatus status) {
        try {
            statusHelper.setExtractionStatus(status,Constant.EXTRACT_NAME_DELIVERY_DATA);
        } catch (Throwable throwable) {
            //TODO: logging could be useful (once we agree on a logging policy), but exception should not bubble up from this method
        }
    }

}
