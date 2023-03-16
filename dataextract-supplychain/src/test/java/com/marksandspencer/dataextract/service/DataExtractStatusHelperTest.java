package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.DataExtractStatus;
import com.marksandspencer.dataextract.helper.ParallelDataExtractUtils;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.UUID;

import static com.marksandspencer.dataextract.domain.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.ExtractStatus.FAILED;
import static com.marksandspencer.dataextract.domain.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.ExtractStatus.STARTED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class DataExtractStatusHelperTest {

    private static final Instant EXTRACT_TIME = Instant.now();

    private static final String EXTRACT_NAME = "extractName1";

    private static final String EXTRACT_TYPE = "SupplyChain";

    private static final String EXTRACT_URL = "api/products/v1/context/dataextract/supplyChainMethod";

    private static final String TRANSACTION_ID = UUID.randomUUID().toString().toLowerCase(Locale.ROOT);

    @Mock
    private DataExtractStatusRepository dataExtractStatusRepository;

    @Mock
    private DataExtractStatus dataExtractStatus;

    @Mock
    private ParallelDataExtractUtils parallelDataExtractUtils;


    private DataExtractStatusHelper dataExtractStatusHelper;

    @BeforeEach
    public void setup() {
        dataExtractStatusHelper = new DataExtractStatusHelper(dataExtractStatusRepository, EXTRACT_NAME, parallelDataExtractUtils);
    }

    @Test
    public void shouldSetStatusAndTimeForExistingStatusWhenSettingStatus() {
        when(dataExtractStatusRepository.findByExtractName(EXTRACT_NAME)).thenReturn(dataExtractStatus);
        dataExtractStatusHelper.setExtractionStatus(COMPLETED);

        verify(dataExtractStatus).setExtractStatus(COMPLETED);
        verify(dataExtractStatus).setExtractTime(any());
        verify(dataExtractStatus, never()).setId(anyString());
        verify(dataExtractStatus, never()).setExtractName(anyString());
        verify(dataExtractStatusRepository).save(dataExtractStatus);
    }

    @Test
    public void shouldCreateNewStatusIfDoesNotExistWhenSettingStatus() throws InterruptedException {
        when(dataExtractStatusRepository.findByExtractName(EXTRACT_NAME)).thenReturn(null);

        DataExtractStatus dataExtractStatus = dataExtractStatusHelper.setExtractionStatus(IN_PROGRESS);

        assertEquals(IN_PROGRESS, dataExtractStatus.getExtractStatus());
        assertEquals(EXTRACT_NAME, dataExtractStatus.getExtractName());
        verify(dataExtractStatusRepository).save(dataExtractStatus);
    }

    @Test
    public void shouldCreateNewStatusIfDoesNotExistWhenSettingStatusByUrl() throws InterruptedException {
        when(dataExtractStatusRepository.findByExtractNameAndExtractUrl(EXTRACT_NAME, EXTRACT_URL)).thenReturn(null);

        DataExtractStatus dataExtractStatus = dataExtractStatusHelper.setExtractionStatusByUrl(IN_PROGRESS, EXTRACT_URL, TRANSACTION_ID);

        assertEquals(IN_PROGRESS, dataExtractStatus.getExtractStatus());
        assertEquals(EXTRACT_NAME, dataExtractStatus.getExtractName());
        assertEquals(TRANSACTION_ID, dataExtractStatus.getTransactionId());
        verify(dataExtractStatusRepository).save(dataExtractStatus);
    }

    @Test
    public void shouldSetStatusAndTimeForExistingStatusWhenSettingStatusByUrl() {
        when(dataExtractStatusRepository.findByExtractNameAndExtractUrl(EXTRACT_NAME, EXTRACT_URL)).thenReturn(dataExtractStatus);

        dataExtractStatusHelper.setExtractionStatusByUrl(COMPLETED, EXTRACT_URL, TRANSACTION_ID);

        verify(dataExtractStatus).setExtractStatus(COMPLETED);
        verify(dataExtractStatus, never()).setId(anyString());
        verify(dataExtractStatus, never()).setExtractName(anyString());
        verify(dataExtractStatus).setTransactionId(TRANSACTION_ID);
        verify(dataExtractStatusRepository).save(dataExtractStatus);
    }

    @Test
    public void shouldFlagAsRunningWhenExtractStarted() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, STARTED, EXTRACT_URL, EXTRACT_TIME, null);

        final boolean isRunning = dataExtractStatusHelper.isDataExtractionRunning(dataExtractStatus);

        assertTrue(isRunning);
    }

    @Test
    public void shouldFlagAsRunningWhenExtractInProgress() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, IN_PROGRESS, EXTRACT_URL, EXTRACT_TIME, null);

        final boolean isRunning = dataExtractStatusHelper.isDataExtractionRunning(dataExtractStatus);

        assertTrue(isRunning);
    }

    @Test
    public void shouldNotFlagAsRunningWhenExtractCompleted() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, COMPLETED, EXTRACT_URL, EXTRACT_TIME, null);

        final boolean isRunning = dataExtractStatusHelper.isDataExtractionRunning(dataExtractStatus);

        assertFalse(isRunning);
    }

    @Test
    public void shouldNotFlagAsRunningWhenExtractFailed() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, FAILED, EXTRACT_URL, EXTRACT_TIME, null);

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

        final boolean needNewExtract = dataExtractStatusHelper.needNewExtract(null, null);

        assertTrue(needNewExtract);
    }

    @Test
    public void shouldNeedNewExtractWhenLastGeneratedExtractFailed() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, FAILED, EXTRACT_URL, EXTRACT_TIME, null);

        final boolean needNewExtract = dataExtractStatusHelper.needNewExtract(dataExtractStatus, EXTRACT_TYPE);

        assertTrue(needNewExtract);
    }

    @Test
    public void shouldNeedNewExtractWhenLastGeneratedExtractHasExpired() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, COMPLETED, EXTRACT_URL, EXTRACT_TIME, null);
        when(parallelDataExtractUtils.getExtractInterval(EXTRACT_TYPE)).thenReturn(-1);

        final boolean needNewExtract = dataExtractStatusHelper.needNewExtract(dataExtractStatus, EXTRACT_TYPE);

        assertTrue(needNewExtract);
    }

    @Test
    public void shouldNotNeedNewExtractWhenLastGeneratedExtractHasNotExpired() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, COMPLETED, EXTRACT_URL, EXTRACT_TIME, null);
        when(parallelDataExtractUtils.getExtractInterval(EXTRACT_TYPE)).thenReturn(300);

        final boolean needNewExtract = dataExtractStatusHelper.needNewExtract(dataExtractStatus, EXTRACT_TYPE);

        assertFalse(needNewExtract);
    }

    @Test
    public void shouldNotNeedNewExtractIfJustStarted() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, STARTED, EXTRACT_URL, EXTRACT_TIME, null);

        final boolean needNewExtract = dataExtractStatusHelper.needNewExtract(dataExtractStatus, EXTRACT_TYPE);

        assertFalse(needNewExtract);
    }

    @Test
    public void shouldNotNeedNewExtractIfInProgress() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, IN_PROGRESS, EXTRACT_URL, EXTRACT_TIME, null);

        final boolean needNewExtract = dataExtractStatusHelper.needNewExtract(dataExtractStatus, EXTRACT_TYPE);

        assertFalse(needNewExtract);
    }

    @Test
    public void shouldFailExtractWithOldHeartbeat() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, IN_PROGRESS, EXTRACT_URL, EXTRACT_TIME, null);
        when(parallelDataExtractUtils.getMaxHeartbeatAgeInSec(EXTRACT_TYPE)).thenReturn(-1);

        final boolean hasFailed = dataExtractStatusHelper.isDataExtractFailed(dataExtractStatus, EXTRACT_TYPE);

        assertTrue(hasFailed);
    }

    @Test
    public void shouldNotFailExtractWithRecentHeartbeat() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, IN_PROGRESS, EXTRACT_URL, EXTRACT_TIME, null);
        final Instant futureTime = EXTRACT_TIME.plus(parallelDataExtractUtils.getMaxHeartbeatAgeInSec(EXTRACT_TYPE) - 1, ChronoUnit.SECONDS);

        final boolean hasFailed = dataExtractStatusHelper.isDataExtractFailed(dataExtractStatus, EXTRACT_TYPE);

        assertFalse(hasFailed);
    }

    @Test
    public void shouldFailExtractWithoutHeartbeatAfterInterval() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, IN_PROGRESS, EXTRACT_URL, null, null);
        when(parallelDataExtractUtils.getMaxHeartbeatAgeInSec(EXTRACT_TYPE)).thenReturn(-1);
        final boolean hasFailed = dataExtractStatusHelper.isDataExtractFailed(dataExtractStatus, EXTRACT_TYPE);

        assertTrue(hasFailed);
    }

    @Test
    public void shouldNotFailExtractImmediatelyAfterStarting() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, IN_PROGRESS, EXTRACT_URL, null, null);
        when(parallelDataExtractUtils.getMaxHeartbeatAgeInSec(EXTRACT_TYPE)).thenReturn(100);

        final boolean hasFailed = dataExtractStatusHelper.isDataExtractFailed(dataExtractStatus, EXTRACT_TYPE);

        assertFalse(hasFailed);
    }

}