package com.marksandspencer.dataextract.configuration;

import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@ConfigurationProperties(prefix = "storage.blob")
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

    @NotNull
    private HashMap<String, Map<String, String>> resourceContext;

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

    public HashMap<String, Map<String, String>> getResourceContext() {
        return resourceContext;
    }

    public void setResourceContext(HashMap<String, Map<String, String>> resourceContext) {
        this.resourceContext = resourceContext;
    }
}
