package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.configuration.BlobAccountConfig;
import com.marksandspencer.dataextract.configuration.BlobConfig;
import com.marksandspencer.dataextract.configuration.CommonProcessingConfig;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class DataExtractTimeUtilsTest {

    private static final int EXTRACT_INTERVAL = 5;

    public static final int TIME_TO_CREATE_SEC = 75;

    private static final String EXTRACT_NAME = "anyExtractName";

    @Mock
    CommonProcessingConfig processingConfig;

    @Mock
    BlobAccountConfig blobAccountConfig;


    BlobConfig blobConfig = new BlobConfig();

    private Map<String, BlobConfig> blobConfigMap = new HashMap<String, BlobConfig>();

    @InjectMocks
    private DataExtractTimeUtils dataExtractTimeUtils;

    @Before
    public void setup() {
        when(processingConfig.getExtractInterval()).thenReturn(EXTRACT_INTERVAL);
        when(processingConfig.getEstimatedTimeToCreateInSec()).thenReturn(TIME_TO_CREATE_SEC);
        when(blobAccountConfig.getAccessExpiryInHours(anyString())).thenReturn(EXTRACT_INTERVAL);
    }

    @Test
    public void getExpectedTime() {
        Instant startedAt = Instant.now();
        Instant expectedTime = dataExtractTimeUtils.getExpectedTime(startedAt);

        assertEquals(TIME_TO_CREATE_SEC, ChronoUnit.SECONDS.between(startedAt, expectedTime));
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