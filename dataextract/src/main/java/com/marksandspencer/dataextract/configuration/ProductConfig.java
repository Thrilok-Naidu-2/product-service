package com.marksandspencer.dataextract.configuration;

import org.hibernate.validator.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import javax.validation.constraints.NotNull;
import java.net.URI;

@Configuration("ProductConfig")
@ConfigurationProperties(prefix = "product")
public class ProductConfig {
    @NotNull
    private String endpoint;

    @NotBlank
    private String apiKey;

    @NotNull
    private int estimatedTimeToCreateInSec;

    @NotNull
    private int chunkSize;

    @NotNull
    private int queryThreadNo;

    @NotNull
    private int maxAttempts;

    @NotNull
    private int waitBetweenAttemptsMs;

    private boolean testMode = false;

    private int firstPage = 0;

    private int maxNumOfPages = Integer.MAX_VALUE;

    public void setEndpoint(final String endpoint) {
        this.endpoint = endpoint;
    }

    public URI getEndpoint() {
        return URI.create(endpoint);
    }

    public void setApiKey(final String key) {
        this.apiKey = key;
    }

    public String getApiKey() {
        return apiKey;
    }


    public int getEstimatedTimeToCreateInSec() {
        return estimatedTimeToCreateInSec;
    }

    public void setEstimatedTimeToCreateInSec(final int estimatedTimeToCreateInSec) {
        this.estimatedTimeToCreateInSec = estimatedTimeToCreateInSec;
    }

    public int getChunkSize() {
        return chunkSize;
    }

    public void setChunkSize(final int chunkSize) {
        this.chunkSize = chunkSize;
    }

    public int getQueryThreadNo() {
        return queryThreadNo;
    }

    public void setQueryThreadNo(final int queryThreadNo) {
        this.queryThreadNo = queryThreadNo;
    }

    public boolean isTestMode() {
        return testMode;
    }

    public void setTestMode(final boolean testMode) {
        this.testMode = testMode;
    }

    public int getFirstPage() {
        return firstPage;
    }

    public void setFirstPage(final int firstPage) {
        this.firstPage = firstPage;
    }

    public int getMaxNumOfPages() {
        return maxNumOfPages;
    }

    public void setMaxNumOfPages(final int maxNumOfPages) {
        this.maxNumOfPages = maxNumOfPages;
    }

    public int getMaxAttempts() {
        return maxAttempts;
    }

    public void setMaxAttempts(final int maxAttempts) {
        this.maxAttempts = maxAttempts;
    }

    public int getWaitBetweenAttemptsMs() {
        return waitBetweenAttemptsMs;
    }

    public void setWaitBetweenAttemptsMs(final int waitBetweenAttemptsMs) {
        this.waitBetweenAttemptsMs = waitBetweenAttemptsMs;
    }
}
