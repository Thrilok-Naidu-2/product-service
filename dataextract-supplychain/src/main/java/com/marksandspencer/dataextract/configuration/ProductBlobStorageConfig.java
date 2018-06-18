package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.blob.account.StorageAccountManager;
import com.marksandspencer.blob.config.StorageAccountConfig;
import com.marksandspencer.blob.model.BlobContext;
import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.controller.ResponseBuilder;
import com.marksandspencer.dataextract.helper.ExtractTimeUtils;
import com.marksandspencer.dataextract.service.DataExtractService;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import com.marksandspencer.dataextract.service.DeliveryAsyncExtractorData;
import com.marksandspencer.dataextract.service.impl.DataExtractServiceImpl;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class ProductBlobStorageConfig {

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

    @Bean("productBlobContextJson")
    public BlobContext productBlobContextJson(@Value("${blob.productExtract.blobName}") final String blobName,
                                              @Value("${blob.productExtract.storageAccessPolicyName}") final String storageAccessPolicyName,
                                              @Value("${blob.productExtract.containerName}") final String containerName,
                                              @Value("${blob.account.extractInterval}") final int extractInterval) {
        return new BlobContext(blobName, storageAccessPolicyName, containerName, getAccessPolicyDuration(extractInterval));
    }

    @Bean("productBlobContextZipped")
    public BlobContext productBlobContextZipped(@Value("${blob.productExtract.blobNameZipped}") final String blobName,
                                                @Value("${blob.productExtract.storageAccessPolicyName}") final String storageAccessPolicyName,
                                                @Value("${blob.productExtract.containerName}") final String containerName,
                                                @Value("${blob.account.extractInterval}") final int extractInterval) {
        return new BlobContext(blobName, storageAccessPolicyName, containerName, getAccessPolicyDuration(extractInterval));
    }


    @Bean("productBlobManagerJson")
    public BlobManager productBlobManagerJson(CloudBlobService cloudBlobService, @Qualifier(value = "productBlobContextJson") BlobContext blobContext) {
        return new BlobManager(cloudBlobService, blobContext);
    }

    /*public DataExtractService deliveryDataExtractService(DataExtractStatusHelper statusHelper, DeliveryAsyncExtractorData) {
        return new DataExtractServiceImpl(statusHelper, asyncExtractor, asyncExtractorDeliveryData);
    }*/

    @Primary
    @Bean("productBlobManagerZipped")
    public BlobManager productBlobManagerZipped(CloudBlobService cloudBlobService, @Qualifier(value = "productBlobContextZipped") BlobContext blobContext) {
        return new BlobManager(cloudBlobService, blobContext);
    }

    @Bean
    public ResponseBuilder productExtractResponseBuilder(ExtractTimeUtils productExtractTimeUtils,
                                                     @Qualifier("productBlobManagerJson") BlobManager productExtractBlobManager,
                                                     @Qualifier("productBlobManagerZipped") BlobManager productExtractZippedBlobManager) {
        return new ResponseBuilder(productExtractTimeUtils, productExtractBlobManager, productExtractZippedBlobManager);
    }

    private int getAccessPolicyDuration(int extractInterval) {
        //We keep access policy valid longer than the extract interval to avoid access problems due to system time differences
        return extractInterval + 1;
    }


}
