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
}
