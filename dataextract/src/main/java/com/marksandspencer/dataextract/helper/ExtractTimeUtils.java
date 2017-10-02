package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.configuration.ProductConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Component
public class ExtractTimeUtils {

    @Value("${storage.blob.resourceContext.fullExtract.extractInterval}")
    private int extractInterval;

    private final ProductConfig productConfig;

    @Autowired
    public ExtractTimeUtils(final ProductConfig productConfig) {
        this.productConfig = productConfig;
    }

    public Instant getCurrentTime() {
        return Instant.now();
    }

    public Instant getExpectedTime(final Instant startedAt) {
        if (startedAt == null) {
            return null;
        }

        return startedAt.plus(productConfig.getEstimatedTimeToCreateInSec(), ChronoUnit.SECONDS);
    }

    public Instant getExpiryTime(final Instant createdAt) {
        if (createdAt == null) {
            return null;
        }

        return createdAt.plus(extractInterval, ChronoUnit.HOURS);
    }

}
