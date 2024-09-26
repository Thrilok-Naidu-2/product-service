package com.marksandspencer.dataextract.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Map;


@ConfigurationProperties(prefix = "storage.blob.resourcecontext")
@Configuration
public class BlobAccountConfig {

    @Value("${storage.blob.account.defaultEndPointProtocol}")
    private String defaultEndPoint;

    @Value("${storage.blob.account.accountName}")
    private String accountName;

    @Value("${storage.blob.account.accountKey}")
    private String accountKey;

    @Value("${storage.blob.account.endPointSuffix}")
    private String endPointSuffix;


    private Map<String, BlobConfig> blobAccountConfigMap;

    public String getDefaultEndPoint() {
        return defaultEndPoint;
    }

    public String getAccountName() {
        return accountName;
    }

    public String getAccountKey() {
        return accountKey;
    }

    public String getEndPointSuffix() {
        return endPointSuffix;
    }

    public String getContainerName(String extractName) {
        return blobAccountConfigMap.get(extractName).getContainerName();
    }

    public String getStorageAccessPolicyName(String extractName) {

        return blobAccountConfigMap.get(extractName).getStorageAccessPolicyName();
    }

    public int getAccessExpiryInHours(String extractName) {
        return blobAccountConfigMap.get(extractName).getExtractInterval();
    }


    public Map<String, BlobConfig> getBlobAccountConfigMap() {
        return blobAccountConfigMap;
    }

    public BlobConfig getBlobConfig(String extractName) {
        return blobAccountConfigMap.get(extractName);
    }

    public void setBlobAccountConfigMap(final Map<String, BlobConfig> blobAccountConfigMap) {
        this.blobAccountConfigMap = blobAccountConfigMap;
    }

    public void setDefaultEndPoint(final String defaultEndPoint) {
        this.defaultEndPoint = defaultEndPoint;
    }
}
