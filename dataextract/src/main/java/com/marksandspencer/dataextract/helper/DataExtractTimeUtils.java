package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.configuration.BlobAccountConfig;
import com.marksandspencer.dataextract.configuration.CommonProcessingConfig;
import org.springframework.beans.factory.annotation.Value;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import javax.annotation.PostConstruct;

import static org.springframework.util.Assert.notNull;

public class DataExtractTimeUtils {

    @Value("${processing.productextract.maximumDays}")
    private long maximumDays;

    private static long maximumDaysForEffectiveFrom;

    @PostConstruct
    public void init() {
        maximumDaysForEffectiveFrom = maximumDays;
    }

    private final CommonProcessingConfig processingConfig;

    private BlobAccountConfig blobAccountConfig;

    public DataExtractTimeUtils(final CommonProcessingConfig processingConfig, final BlobAccountConfig blobAccountConfig) {
        this.processingConfig = processingConfig;
        this.blobAccountConfig = blobAccountConfig;
    }

    public Instant getCurrentTime() {
        return Instant.now();
    }

    public Instant getExpectedTime(Instant startedAt, String extractName) {
        if (startedAt == null) {
            return null;
        }

        return startedAt.plus(Integer.parseInt(processingConfig.getEstimatedTimeToCreateInSec(extractName)), ChronoUnit.SECONDS);

    }

    public Instant getExpiryTime(Instant createdAt, String extractName) {
        if (createdAt == null) {
            return null;
        }
        return createdAt.plus(blobAccountConfig.getAccessExpiryInHours(extractName), ChronoUnit.HOURS);
    }

    public boolean hasExpired(Instant extractTime, String extractName) {
        notNull(extractTime, "Extract time of " + extractName + " is null");

        Instant currentTime = getCurrentTime();

        return ChronoUnit.HOURS.between(extractTime, currentTime) >= blobAccountConfig.getAccessExpiryInHours(extractName);
    }
}
