package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.configuration.CommonProcessingConfig;
import org.springframework.beans.factory.annotation.Value;

import javax.annotation.PostConstruct;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.springframework.util.Assert.notNull;

public class DataExtractTimeUtils {

    @Value("${processing.fullProductExtract.maximumDays}")
    private long maximumDays;

    private static long maximumDaysForEffectiveFrom;

    @PostConstruct
    public void init() {
        maximumDaysForEffectiveFrom = maximumDays;
    }

    private final CommonProcessingConfig processingConfig;

    public DataExtractTimeUtils(final CommonProcessingConfig processingConfig) {
        this.processingConfig = processingConfig;
    }

    public Instant getCurrentTime() {
        return Instant.now();
    }

    public Instant getExpectedTime(Instant startedAt) {
        if (startedAt == null) {
            return null;
        }

        return startedAt.plus(processingConfig.getEstimatedTimeToCreateInSec(), ChronoUnit.SECONDS);
    }

    public Instant getExpiryTime(Instant createdAt) {
        if (createdAt == null) {
            return null;
        }

        return createdAt.plus(processingConfig.getExtractInterval(), ChronoUnit.HOURS);
    }

    public boolean hasExpired(Instant extractTime) {
        notNull(extractTime);

        Instant currentTime = getCurrentTime();

        return ChronoUnit.HOURS.between(extractTime, currentTime) >= processingConfig.getExtractInterval();
    }
}
