package com.marksandspencer.dataextract.configuration;

import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration("ProductConfig")
@ConfigurationProperties(prefix = "product")
public class ProductConfig {

    @NotNull
    private int estimatedTimeToCreateInSec;

    public int getEstimatedTimeToCreateInSec() {
        return estimatedTimeToCreateInSec;
    }

    public void setEstimatedTimeToCreateInSec(final int estimatedTimeToCreateInSec) {
        this.estimatedTimeToCreateInSec = estimatedTimeToCreateInSec;
    }
}
