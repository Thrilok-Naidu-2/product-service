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

    public String getSharedAccessUrl(final String name, final String extractType) {
        final DataExtractBlobContext blobContext = getDataextractBlobContext(name, extractType);
        final BlobManager blobManager = getBlobManager(blobContext);
        return blobManager.getSharedAccessSignatureUriWithPolicy();
    }

    private DataExtractBlobContext getDataextractBlobContext(final String name, final String extractType) {
        return new DataExtractBlobContext(name, getStorageAccessPolicyName(extractType), getContainerName(extractType), processingConfig);
    }

    private BlobManager getBlobManager(final DataExtractBlobContext blobContext) {
        return new BlobManager(cloudBlobService, blobContext);
    }

    public String getStorageAccessPolicyName(final String extractType) {
        String storageAccessPolicyName = null;
        switch (extractType) {
            case SUPPLY_CHAIN: {
                String contextName = "parallel" + SUPPLY_CHAIN + "Extract";
                storageAccessPolicyName = blobAccountConfig.getResourceContext().get(contextName).get("storageAccessPolicyName");
                return  storageAccessPolicyName;
            }

            case DELIVERY_DATA: {
                String contextName = "parallel" + DELIVERY_DATA + "Extract";
                storageAccessPolicyName = blobAccountConfig.getResourceContext().get("parallelDeliveryDataExtract").get("storageAccessPolicyName");
                return  storageAccessPolicyName;
            }

            default: {
                throw new IllegalArgumentException("Unexpected extractType: " + extractType);
            }
        }
    }

    public String getContainerName(final String extractType) {
        String containerName = null;
        switch (extractType) {
            case SUPPLY_CHAIN: {
                String contextName = "parallel" + SUPPLY_CHAIN + "Extract";
                containerName = blobAccountConfig.getResourceContext().get(contextName).get("storageAccessPolicyName");
                return  containerName;
            }

            case DELIVERY_DATA: {
                String contextName = "parallel" + SUPPLY_CHAIN + "Extract";
                containerName = blobAccountConfig.getResourceContext().get(contextName).get("storageAccessPolicyName");
                return  containerName;
            }

            default: {
                throw new IllegalArgumentException("Unexpected extractType: " + extractType);
            }
        }

    }
}
