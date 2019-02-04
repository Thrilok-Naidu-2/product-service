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
        int estimatedTimeToCreateInSec;
        switch (extractType) {
            case SUPPLY_CHAIN: {
                String processingContextName = PARALLEL + SUPPLY_CHAIN + EXTRACT;
                estimatedTimeToCreateInSec = processingConfig.getParallelExtract().get(processingContextName).get("estimatedTimeToCreateInSec");
                return  estimatedTimeToCreateInSec;
            }

            case DELIVERY_DATA: {
                String processingContextName = PARALLEL + DELIVERY_DATA + EXTRACT;
                estimatedTimeToCreateInSec = processingConfig.getParallelExtract().get(processingContextName).get("estimatedTimeToCreateInSec");
                return  estimatedTimeToCreateInSec;
            }

            default: {
                throw new IllegalArgumentException(EXCEPTION_MESSAGE + extractType);
            }
        }
    }

    public int getExtractInterval(final String extractType) {
        int extractInterval;
        switch (extractType) {
            case SUPPLY_CHAIN: {
                String processingContextName = PARALLEL + SUPPLY_CHAIN + EXTRACT;
                extractInterval = processingConfig.getParallelExtract().get(processingContextName).get("extractInterval");
                return  extractInterval;
            }

            case DELIVERY_DATA: {
                String processingContextName = PARALLEL + DELIVERY_DATA + EXTRACT;
                extractInterval = processingConfig.getParallelExtract().get(processingContextName).get("extractInterval");
                return  extractInterval;
            }

            default: {
                throw new IllegalArgumentException(EXCEPTION_MESSAGE + extractType);
            }
        }
    }

    public int getMaxHeartbeatAgeInSec(final String extractType) {
        int maxHeartbeatAgeInSec;
        switch (extractType) {
            case SUPPLY_CHAIN: {
                String processingContextName = PARALLEL + SUPPLY_CHAIN + EXTRACT;
                maxHeartbeatAgeInSec = processingConfig.getParallelExtract().get(processingContextName).get("maxHeartbeatAgeInSec");
                return  maxHeartbeatAgeInSec;
            }

            case DELIVERY_DATA: {
                String processingContextName = PARALLEL + DELIVERY_DATA + EXTRACT;
                maxHeartbeatAgeInSec = processingConfig.getParallelExtract().get(processingContextName).get("maxHeartbeatAgeInSec");
                return  maxHeartbeatAgeInSec;
            }

            default: {
                throw new IllegalArgumentException(EXCEPTION_MESSAGE + extractType);
            }
        }
    }

    public String getContainerName(final String extractType) {
        String containerName = null;
        switch (extractType) {
            case SUPPLY_CHAIN: {
                String contextName = PARALLEL + SUPPLY_CHAIN + EXTRACT;
                containerName = blobAccountConfig.getResourceContext().get(contextName).get("containerName");
                return  containerName;
            }

            case DELIVERY_DATA: {
                String contextName = PARALLEL + DELIVERY_DATA + EXTRACT;
                containerName = blobAccountConfig.getResourceContext().get(contextName).get("containerName");
                return  containerName;
            }

            default: {
                throw new IllegalArgumentException(EXCEPTION_MESSAGE + extractType);
            }
        }

    }

    public String getStorageAccessPolicyName(final String extractType) {
        String storageAccessPolicyName = null;
        switch (extractType) {
            case SUPPLY_CHAIN: {
                String contextName = PARALLEL + SUPPLY_CHAIN + EXTRACT;
                storageAccessPolicyName = blobAccountConfig.getResourceContext().get(contextName).get("storageAccessPolicyName");
                return  storageAccessPolicyName;
            }

            case DELIVERY_DATA: {
                String contextName = PARALLEL + DELIVERY_DATA + EXTRACT;
                storageAccessPolicyName = blobAccountConfig.getResourceContext().get(contextName).get("storageAccessPolicyName");
                return  storageAccessPolicyName;
            }

            default: {
                throw new IllegalArgumentException(EXCEPTION_MESSAGE + extractType);
            }
        }
    }
}
