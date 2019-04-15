package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.configuration.BlobAccountConfig;
import com.marksandspencer.dataextract.configuration.BlobConfig;
import com.marksandspencer.dataextract.configuration.CommonProcessingConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class DataExtractTimeUtilsTest {

    private static final int EXTRACT_INTERVAL = 5;

    public static final String TIME_TO_CREATE_SEC = "75";

    private static final String EXTRACT_NAME = "anyExtractName";

    @Mock
    CommonProcessingConfig processingConfig;

    @Mock
    BlobAccountConfig blobAccountConfig;


    BlobConfig blobConfig = new BlobConfig();

    private Map<String, BlobConfig> blobConfigMap = new HashMap<String, BlobConfig>();

    @InjectMocks
    private DataExtractTimeUtils dataExtractTimeUtils;

    @BeforeEach
    public void setup() {

        when(processingConfig.getEstimatedTimeToCreateInSec(EXTRACT_NAME)).thenReturn(TIME_TO_CREATE_SEC);
        when(blobAccountConfig.getAccessExpiryInHours(anyString())).thenReturn(EXTRACT_INTERVAL);
    }

    @Test
    public void getExpectedTime() {
        Instant startedAt = Instant.now();
        Instant expectedTime = dataExtractTimeUtils.getExpectedTime(startedAt, EXTRACT_NAME);

        assertEquals(Integer.parseInt(TIME_TO_CREATE_SEC), ChronoUnit.SECONDS.between(startedAt, expectedTime));
    }

    @Test
    public void getExpiryTime() {
        Instant createdAt = Instant.now();
        Instant expiryTime = dataExtractTimeUtils.getExpiryTime(createdAt, EXTRACT_NAME);

        assertEquals(EXTRACT_INTERVAL, ChronoUnit.HOURS.between(createdAt, expiryTime));
    }

    @Test
    public void hasExpiredIfElapsedTimeMoreThenExtractInterval() {
        Instant currentTime = Instant.now();

        Instant extractTime = currentTime.minus(EXTRACT_INTERVAL, ChronoUnit.HOURS).minus(1, ChronoUnit.SECONDS);

        boolean hasExpired = dataExtractTimeUtils.hasExpired(extractTime, EXTRACT_NAME);

        assertTrue(hasExpired);
    }

    @Test
    public void hasExpiredIfElapsedTimeEqualToExtractInterval() {
        Instant currentTime = Instant.now();

        Instant extractTime = currentTime.minus(EXTRACT_INTERVAL, ChronoUnit.HOURS);

        boolean hasExpired = dataExtractTimeUtils.hasExpired(extractTime, EXTRACT_NAME);

        assertTrue(hasExpired);
    }

    @Test
    public void hasNotExpiredIfElapsedTimeLessThenExtractInterval() {
        Instant currentTime = Instant.now();

        Instant extractTime = currentTime.minus(EXTRACT_INTERVAL, ChronoUnit.HOURS).plus(1, ChronoUnit.SECONDS);

        boolean hasExpired = dataExtractTimeUtils.hasExpired(extractTime, EXTRACT_NAME);

        assertFalse(hasExpired);
    }

}