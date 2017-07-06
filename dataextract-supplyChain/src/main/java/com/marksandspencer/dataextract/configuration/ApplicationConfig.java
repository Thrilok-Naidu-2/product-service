package com.marksandspencer.dataextract.configuration;


import com.marksandspencer.blob.service.CloudBlobService;
import com.mongodb.MongoClientOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationConfig {

    @Bean
    public CloudBlobService cloudBlobService(@Value("${blob.defaultEndPoint}") final String defaultEndPoint,
                                             @Value("${blob.accountName}") final String accountName,
                                             @Value("${blob.accountKey}") final String accountKey,
                                             @Value("${blob.endPointSuffix}") final String endPointSuffix,
                                             @Value("${blob.blobName}") final String blobName,
                                             @Value("${blob.storageAccessPolicyName}") final String storageAccessPolicyName,
                                             @Value("${blob.containerName}") final String containerName) {

        return new CloudBlobService(defaultEndPoint, accountName, accountKey, endPointSuffix, blobName, storageAccessPolicyName, containerName);

    }

    @Bean
    public MongoClientOptions mongoClientOptions(final SecurityConfig securityConfig) {
        if (securityConfig.getAzureConn()) {
            return MongoClientOptions.builder().sslEnabled(true).build();
        } else {
            return MongoClientOptions.builder().sslEnabled(false).build();
        }
    }

}
