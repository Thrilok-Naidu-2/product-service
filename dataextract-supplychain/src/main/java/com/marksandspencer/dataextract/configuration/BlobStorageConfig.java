package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.blob.account.StorageAccountManager;
import com.marksandspencer.blob.config.StorageAccountConfig;
import com.marksandspencer.blob.model.BlobContext;
import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.blob.service.CloudBlobService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BlobStorageConfig {

    @Bean
    public StorageAccountConfig storageAccountConfig(@Value("${blob.defaultEndPointProtocol}") final String defaultEndPoint,
                                               @Value("${blob.accountName}") final String accountName,
                                               @Value("${blob.accountKey}") final String accountKey,
                                               @Value("${blob.endPointSuffix}") final String endPointSuffix) {
        return new StorageAccountConfig(defaultEndPoint, accountName, accountKey, endPointSuffix);
    }

    @Bean
    public StorageAccountManager storageAccountManager(StorageAccountConfig storageAccountConfig) {
        return new StorageAccountManager(storageAccountConfig);
    }

    @Bean
    public CloudBlobService cloudBlobService(StorageAccountManager storageAccountManager) {
        return new CloudBlobService(storageAccountManager);
    }

    @Bean
    public BlobContext blobContext(@Value("${blob.blobName}") final String blobName,
                                                   @Value("${blob.storageAccessPolicyName}") final String storageAccessPolicyName,
                                                   @Value("${blob.containerName}") final String containerName,
                                                   @Value("${blob.extractInterval}") final int extractInterval) {
        return new BlobContext(blobName, storageAccessPolicyName, containerName, getAccessPolicyDuration(extractInterval));
    }

    @Bean
    public BlobManager blobManager(CloudBlobService cloudBlobService, BlobContext blobContext) {
        return new BlobManager(cloudBlobService, blobContext);
    }

    private int getAccessPolicyDuration(int extractInterval) {
        //We keep access policy valid longer than the extract interval to avoid access problems due to system time differences
        return extractInterval + 1;
    }


}
