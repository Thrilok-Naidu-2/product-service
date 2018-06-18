
package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.blob.account.StorageAccountManager;
import com.marksandspencer.blob.config.StorageAccountConfig;
import com.marksandspencer.blob.model.BlobContext;
import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.controller.ResponseBuilder;
import com.marksandspencer.dataextract.helper.ExtractTimeUtils;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DeliveryBlobStorageConfig {

    @Bean
    public StorageAccountConfig storageAccountConfig(@Value("${blob.account.defaultEndPointProtocol}") final String defaultEndPoint,
                                                     @Value("${blob.account.accountName}") final String accountName,
                                                     @Value("${blob.accountKey}") final String accountKey,
                                                     @Value("${blob.account.endPointSuffix}") final String endPointSuffix) {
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

    @Bean("deliveryBlobContextJson")
    public BlobContext deliveryBlobContextJson(@Value("${blob.deliveryExtract.blobName}") final String blobName,
                                               @Value("${blob.deliveryExtract.storageAccessPolicyName}") final String storageAccessPolicyName,
                                               @Value("${blob.deliveryExtract.containerName}") final String containerName,
                                               @Value("${blob.account.extractInterval}") final int extractInterval) {
        return new BlobContext(blobName, storageAccessPolicyName, containerName, getAccessPolicyDuration(extractInterval));
    }

    @Bean("deliveryBlobContextZipped")
    public BlobContext deliveryBlobContextZipped(@Value("${blob.deliveryExtract.blobNameZipped}") final String blobName,
                                                 @Value("${blob.deliveryExtract.storageAccessPolicyName}") final String storageAccessPolicyName,
                                                 @Value("${blob.deliveryExtract.containerName}") final String containerName,
                                                 @Value("${blob.account.extractInterval}") final int extractInterval) {
        return new BlobContext(blobName, storageAccessPolicyName, containerName, getAccessPolicyDuration(extractInterval));
    }

    @Bean
    public ResponseBuilder deliveryExtractResponseBuilder(ExtractTimeUtils deliveryExtractTimeUtils,
                                                     @Qualifier("deliveryBlobManagerJson") BlobManager deliveryBlobManagerJson,
                                                     @Qualifier("deliveryBlobManagerZipped") BlobManager deliveryBlobManagerZipped) {
        return new ResponseBuilder(deliveryExtractTimeUtils, deliveryBlobManagerJson, deliveryBlobManagerZipped);
    }

    @Bean("deliveryBlobManagerJson")
    public BlobManager deliveryBlobManagerJson(CloudBlobService cloudBlobService, @Qualifier(value = "deliveryBlobContextJson") BlobContext blobContext) {
        return new BlobManager(cloudBlobService, blobContext);
    }

    @Bean("deliveryBlobManagerZipped")
    public BlobManager deliveryBlobManagerZipped(CloudBlobService cloudBlobService, @Qualifier(value = "deliveryBlobContextZipped") BlobContext blobContext) {
        return new BlobManager(cloudBlobService, blobContext);
    }

    private int getAccessPolicyDuration(int extractInterval) {
        //We keep access policy valid longer than the extract interval to avoid access problems due to system time differences
        return extractInterval + 1;
    }


}

