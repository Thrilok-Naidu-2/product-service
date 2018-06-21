package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.configuration.Constant;
import com.marksandspencer.dataextract.domain.DataExtractStatus;
import com.marksandspencer.dataextract.helper.ExtractTimeUtils;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static com.marksandspencer.dataextract.configuration.Constant.EXTRACT_NAME;
import static com.marksandspencer.dataextract.domain.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.ExtractStatus.FAILED;
import static com.marksandspencer.dataextract.domain.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.ExtractStatus.STARTED;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.util.ReflectionTestUtils.setField;

@RunWith(MockitoJUnitRunner.class)
public class DataExtractStatusHelperTest {

    private static final int  EXTRACT_INTERVAL = 8;

    @Mock
    private DataExtractStatusRepository dataExtractStatusRepository;

    @Mock
    private ExtractTimeUtils extractTimeUtils;

    @Mock
    private DataExtractStatus dataExtractStatus;

    @InjectMocks
    private DataExtractStatusHelper dataExtractStatusHelper;

    @Before
    public void setup() {
        setField(dataExtractStatusHelper, "extractInterval", EXTRACT_INTERVAL);
    }

    @Test
    public void shouldSetStatusAndTimeForExistingStatusWhenSettingStatus() {
        when(dataExtractStatusRepository.findByExtractName(Constant.EXTRACT_NAME)).thenReturn(dataExtractStatus);

        dataExtractStatusHelper.setExtractionStatus(COMPLETED, Constant.EXTRACT_NAME);

        verify(dataExtractStatus).setExtractStatus(COMPLETED);
        verify(dataExtractStatus).setExtractTime(any(Instant.class));
        verify(dataExtractStatus, never()).setId(anyString());
        verify(dataExtractStatus, never()).setExtractName(anyString());
        verify(dataExtractStatusRepository).save(dataExtractStatus);
    }

    @Test
    public void shouldCreateNewStatusIfDoesNotExistWhenSettingStatus() throws InterruptedException {
        final Instant currentTime = Instant.now();
        when(dataExtractStatusRepository.findByExtractName(Constant.EXTRACT_NAME)).thenReturn(null);
        when(extractTimeUtils.getCurrentTime()).thenReturn(currentTime);

        final DataExtractStatus dataExtractStatus = dataExtractStatusHelper.setExtractionStatus(IN_PROGRESS, Constant.EXTRACT_NAME);

        assertEquals(IN_PROGRESS, dataExtractStatus.getExtractStatus());
        assertEquals(Constant.EXTRACT_NAME, dataExtractStatus.getExtractName());
        assertEquals(currentTime, dataExtractStatus.getExtractTime());
        verify(dataExtractStatusRepository).save(eq(new DataExtractStatus(Constant.EXTRACT_NAME, currentTime, IN_PROGRESS)));
    }

    @Test
    public void shouldFlagAsRunningWhenExtractStarted() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, getExpiredTime(), STARTED);

        final boolean isRunning = dataExtractStatusHelper.isDataExtractionRunning(dataExtractStatus);

        assertTrue(isRunning);
    }

    @Test
    public void shouldFlagAsRunningWhenExtractInProgress() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, getExpiredTime(), IN_PROGRESS);

        final boolean isRunning = dataExtractStatusHelper.isDataExtractionRunning(dataExtractStatus);

        assertTrue(isRunning);
    }

    @Test
    public void shouldNotFlagAsRunningWhenExtractCompleted() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, getExpiredTime(), COMPLETED);

        final boolean isRunning = dataExtractStatusHelper.isDataExtractionRunning(dataExtractStatus);

        assertFalse(isRunning);
    }

    @Test
    public void shouldNotFlagAsRunningWhenExtractFailed() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, getExpiredTime(), FAILED);

        final boolean isRunning = dataExtractStatusHelper.isDataExtractionRunning(dataExtractStatus);

        assertFalse(isRunning);
    }

    @Test
    public void shouldNotFlagAsRunningBeforeFirstExtract() {

        final boolean isRunning = dataExtractStatusHelper.isDataExtractionRunning(null);

        assertFalse(isRunning);
    }

    @Test
    public void shouldNeedNewExtractAtFirstTime() {

        final boolean needNewExtract = dataExtractStatusHelper.needNewExtract(null);

        assertTrue(needNewExtract);
    }

    @Test
    public void shouldNeedNewExtractWhenLastGeneratedExtractFailed() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, getNotExpiredTime(), FAILED);

        final boolean needNewExtract = dataExtractStatusHelper.needNewExtract(dataExtractStatus);

        assertTrue(needNewExtract);
    }

    @Test
    public void shouldNeedNewExtractWhenLastGeneratedExtractHasExpired() {
        when(extractTimeUtils.getCurrentTime()).thenReturn(Instant.now());
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, getExpiredTime(), COMPLETED);

        final boolean needNewExtract = dataExtractStatusHelper.needNewExtract(dataExtractStatus);

        assertTrue(needNewExtract);
    }

    @Test
    public void shouldNotNeedNewExtractWhenLastGeneratedExtractHasNotExpired() {
        when(extractTimeUtils.getCurrentTime()).thenReturn(Instant.now());
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, getNotExpiredTime(), COMPLETED);

        final boolean needNewExtract = dataExtractStatusHelper.needNewExtract(dataExtractStatus);

        assertFalse(needNewExtract);
    }

    @Test
    public void shouldNotNeedNewExtractIfJustStarted() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, getNotExpiredTime(), STARTED);

        final boolean needNewExtract = dataExtractStatusHelper.needNewExtract(dataExtractStatus);

        assertFalse(needNewExtract);
    }

    @Test
    public void shouldNotNeedNewExtractIfInProgress() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, getNotExpiredTime(), IN_PROGRESS);

        final boolean needNewExtract = dataExtractStatusHelper.needNewExtract(dataExtractStatus);

        assertFalse(needNewExtract);
    }

    private Instant getExpiredTime() {
        return Instant.now().minus(EXTRACT_INTERVAL + 1, ChronoUnit.HOURS);
    }

    private Instant getNotExpiredTime() {
        return Instant.now().minus(EXTRACT_INTERVAL - 1, ChronoUnit.HOURS);
    }


}