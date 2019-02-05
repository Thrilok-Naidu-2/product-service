package com.marksandspencer.dataextract.helper;

import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.configuration.BlobAccountConfig;
import com.marksandspencer.dataextract.configuration.DataExtractBlobContext;
import com.marksandspencer.dataextract.configuration.ParallelExtractProcessingConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import static com.marksandspencer.dataextract.domain.ProductConstant.DELIVERY_DATA;
import static com.marksandspencer.dataextract.domain.ProductConstant.SUPPLY_CHAIN;

@Component
public class ParallelDataExtractUtils {

    @Autowired
    public ParallelExtractProcessingConfig processingConfig;

    @Autowired
    public CloudBlobService cloudBlobService;

    @Autowired
    public BlobAccountConfig blobAccountConfig;

    private static final String PARALLEL = "parallel";

    private static final String EXTRACT = "Extract";

    private static final String EXCEPTION_MESSAGE = "Unexpected extractType: ";

    public String getSharedAccessUrl(final String name, final String extractType) {
        final DataExtractBlobContext blobContext = getDataextractBlobContext(name, extractType);
        final BlobManager blobManager = getBlobManager(blobContext);
        return blobManager.getSharedAccessSignatureUriWithPolicy();
    }

    private DataExtractBlobContext getDataextractBlobContext(final String name, final String extractType) {
        return new DataExtractBlobContext(name, getStorageAccessPolicyName(extractType), getContainerName(extractType), getExtractInterval(extractType));
    }

    private BlobManager getBlobManager(final DataExtractBlobContext blobContext) {
        return new BlobManager(cloudBlobService, blobContext);
    }

    public int getEstimatedTimeToCreateInSec(final String extractType) {
        return getProcessingConfigValue(extractType, "estimatedTimeToCreateInSec");
    }

    public int getExtractInterval(final String extractType) {
        return getProcessingConfigValue(extractType, "extractInterval");
    }

    public int getMaxHeartbeatAgeInSec(final String extractType) {
        return getProcessingConfigValue(extractType, "maxHeartbeatAgeInSec");
    }

    public int getProcessingConfigValue(final String extractType, final String processingConfigName) {
        int processingConfigValue;
        switch (extractType) {
            case SUPPLY_CHAIN: {
                String processingContextName = PARALLEL + SUPPLY_CHAIN + EXTRACT;
                processingConfigValue = processingConfig.getParallelExtract().get(processingContextName).get(processingConfigName);
                return processingConfigValue;
            }

            case DELIVERY_DATA: {
                String processingContextName = PARALLEL + DELIVERY_DATA + EXTRACT;
                processingConfigValue = processingConfig.getParallelExtract().get(processingContextName).get(processingConfigName);
                return processingConfigValue;
            }

            default: {
                throw new IllegalArgumentException(EXCEPTION_MESSAGE + extractType);
            }
        }
    }

    public String getContainerName(final String extractType) {
        return getStorageConfigValue(extractType, "containerName");
    }

    public String getStorageAccessPolicyName(final String extractType) {
        return getStorageConfigValue(extractType, "storageAccessPolicyName");

    }

    public String getStorageConfigValue(final String extractType, final String storageConfigName) {
        String storageConfigValue = null;
        switch (extractType) {
            case SUPPLY_CHAIN: {
                String contextName = PARALLEL + SUPPLY_CHAIN + EXTRACT;
                storageConfigValue = blobAccountConfig.getResourceContext().get(contextName).get(storageConfigName);
                return storageConfigValue;
            }

            case DELIVERY_DATA: {
                String contextName = PARALLEL + DELIVERY_DATA + EXTRACT;
                storageConfigValue = blobAccountConfig.getResourceContext().get(contextName).get(storageConfigName);
                return storageConfigValue;
            }

            default: {
                throw new IllegalArgumentException(EXCEPTION_MESSAGE + extractType);
            }
        }

    }

}
