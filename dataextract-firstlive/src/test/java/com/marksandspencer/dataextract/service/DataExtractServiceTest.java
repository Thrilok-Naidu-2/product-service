package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.StatusEventRequest;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.helper.Constant;
import com.marksandspencer.dataextract.service.impl.DataExtractServiceImpl;
import com.marksandspencer.dataextract.testutils.TestConstant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.time.Instant;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class DataExtractServiceTest {

    @Mock
    private DataExtractStatus dataExtractStatus;

    @Mock
    private DataExtractStatus newDataExtractStatus;

    @Mock
    private DataExtractStatusHelper statusHelper;

    @Mock
    private AsyncExtractor asyncExtractor;

    @InjectMocks
    private DataExtractServiceImpl dataExtractService;

    protected static final StatusEventRequest STATUS_EVENT_REQUEST = new StatusEventRequest(Constant.PRODUCT_LIVE_STATUS, TestConstant.DATAEXTRACT_FIRSTLIVE_URL);

    @Test
    public void shouldStartNewExtractIfNeedNewExtract() throws IOException {
        when(statusHelper.getDataExtractStatusByRequestUrl(TestConstant.DATAEXTRACT_FIRSTLIVE_URL)).thenReturn(dataExtractStatus);
        when(statusHelper.needNewExtract(dataExtractStatus)).thenReturn(true);
        when(statusHelper.setExtractionStatusByUrl(STARTED, TestConstant.DATAEXTRACT_FIRSTLIVE_URL)).thenReturn(newDataExtractStatus);

        final DataExtractStatus returnedStatus = dataExtractService.extractDataByStatus(STATUS_EVENT_REQUEST);

        final InOrder inOrder = inOrder(statusHelper, asyncExtractor);
        inOrder.verify(statusHelper).setExtractionStatusByUrl(STARTED, TestConstant.DATAEXTRACT_FIRSTLIVE_URL);
        inOrder.verify(asyncExtractor).startDataExtractAsync(STATUS_EVENT_REQUEST);

        assertEquals(newDataExtractStatus, returnedStatus);
    }

    @Test
    public void shouldNotStartNewExtractIfDoesNotNeedNewExtract() throws IOException {
        final DataExtractStatus status = new DataExtractStatus("extractName", Instant.now(), COMPLETED, TestConstant.DATAEXTRACT_FIRSTLIVE_URL);
        final DataExtractStatus expectedStatus = cloneStatus(status);

        when(statusHelper.getDataExtractStatusByRequestUrl(TestConstant.DATAEXTRACT_FIRSTLIVE_URL)).thenReturn(status);
        when(statusHelper.needNewExtract(status)).thenReturn(false);
        when(statusHelper.isDataExtractionRunning(status)).thenReturn(false);

        final DataExtractStatus returnedStatus = dataExtractService.extractDataByStatus(STATUS_EVENT_REQUEST);

        assertEquals(expectedStatus, returnedStatus);

        verify(statusHelper, never()).setExtractionStatus(STARTED);
        verify(asyncExtractor, never()).startDataExtractAsync(STATUS_EVENT_REQUEST);
    }

    @Test
    public void shouldSetStatusToInProgressIfExtractAlreadyRunning() throws IOException {
        final DataExtractStatus status = new DataExtractStatus("extractName", Instant.now(), STARTED, TestConstant.DATAEXTRACT_FIRSTLIVE_URL);
        final DataExtractStatus expectedStatus = cloneStatus(status);
        expectedStatus.setExtractStatus(IN_PROGRESS);

        when(statusHelper.getDataExtractStatusByRequestUrl(TestConstant.DATAEXTRACT_FIRSTLIVE_URL)).thenReturn(status);
        when(statusHelper.needNewExtract(status)).thenReturn(false);
        when(statusHelper.isDataExtractionRunning(status)).thenReturn(true);

        final DataExtractStatus returnedStatus = dataExtractService.extractDataByStatus(STATUS_EVENT_REQUEST);

        assertEquals(expectedStatus, returnedStatus);

        verify(statusHelper, never()).setExtractionStatus(STARTED);
        verify(asyncExtractor, never()).startDataExtractAsync(STATUS_EVENT_REQUEST);

    }

    private DataExtractStatus cloneStatus(final DataExtractStatus status) {
        return new DataExtractStatus(status.getExtractName(), status.getExtractTime(), status.getExtractStatus(), status.getExtractUrl());
    }

}