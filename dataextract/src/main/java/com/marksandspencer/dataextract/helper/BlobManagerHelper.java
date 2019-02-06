package com.marksandspencer.dataextract.helper;

import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.configuration.BlobAccountConfig;
import com.marksandspencer.dataextract.configuration.CommonProcessingConfig;
import com.marksandspencer.dataextract.configuration.DataExtractBlobContext;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

public class BlobManagerHelper {

    @Autowired
    public CloudBlobService cloudBlobService;

    @Value("${storage.blob.resourceContext.productExtract.containerName}")
    public  String containerName;

    private final CommonProcessingConfig processingConfig;

    @Autowired
    private BlobAccountConfig blobAccountConfig;

    public BlobManagerHelper(final CommonProcessingConfig processingConfig) {
        this.processingConfig = processingConfig;

    }

    public String getSharedAccessBlobUrl(final DataExtractStatus dataExtractStatus) {
        return getBlobManager(getDataExtractBlobContext(dataExtractStatus)).getSharedAccessSignatureUriWithPolicy();

    }

    public String getZippedSharedAccessBlobUrl(final DataExtractStatus dataExtractStatus) {

        return getBlobManager(getZippedDataExtractBlobContext(dataExtractStatus)).getSharedAccessSignatureUriWithPolicy();

    }

    private BlobManager getBlobManager(final DataExtractBlobContext blobContext) {
        return new BlobManager(cloudBlobService, blobContext);
    }

    private DataExtractBlobContext getDataExtractBlobContext(final DataExtractStatus dataExtractStatus) {
        return new DataExtractBlobContext(dataExtractStatus.getBlobName() , blobAccountConfig.getStorageAccessPolicyName(dataExtractStatus.getExtractName()), blobAccountConfig.getContainerName(dataExtractStatus.getExtractName()), blobAccountConfig, dataExtractStatus.getExtractName());
    }

    public DataExtractBlobContext getZippedDataExtractBlobContext(final DataExtractStatus dataExtractStatus) {
        return new DataExtractBlobContext(dataExtractStatus.getZippedBlobName() , blobAccountConfig.getStorageAccessPolicyName(dataExtractStatus.getExtractName()), blobAccountConfig.getContainerName(dataExtractStatus.getExtractName()), blobAccountConfig, dataExtractStatus.getExtractName());
    }

}
