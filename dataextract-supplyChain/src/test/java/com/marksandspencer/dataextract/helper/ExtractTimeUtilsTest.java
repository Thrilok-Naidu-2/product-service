package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.configuration.ProductConfig;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;
import static org.springframework.test.util.ReflectionTestUtils.setField;

@RunWith(MockitoJUnitRunner.class)
public class ExtractTimeUtilsTest {

    private static final int EXTRACT_INTERVAL = 5;

    public static final int TIME_TO_CREATE_SEC = 75;

    @Mock
    private ProductConfig productConfig;

    @InjectMocks
    private ExtractTimeUtils extractTimeUtils;

    @Before
    public void setup() {
        setField(extractTimeUtils, "extractInterval", EXTRACT_INTERVAL);
    }

    @Test
    public void getExpectedTime() {
        when(productConfig.getEstimatedTimeToCreateInSec()).thenReturn(TIME_TO_CREATE_SEC);

        final Instant startedAt = Instant.now();
        final Instant expectedTime = extractTimeUtils.getExpectedTime(startedAt);

        assertEquals(TIME_TO_CREATE_SEC, ChronoUnit.SECONDS.between(startedAt, expectedTime));
    }

    @Test
    public void getExpiryTime() {
        final Instant createdAt = Instant.now();
        final Instant expiryTime = extractTimeUtils.getExpiryTime(createdAt);

        assertEquals(EXTRACT_INTERVAL, ChronoUnit.HOURS.between(createdAt, expiryTime));
    }

}