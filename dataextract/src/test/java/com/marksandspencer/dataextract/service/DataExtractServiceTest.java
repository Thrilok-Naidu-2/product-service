package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.ProductRequest;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.service.impl.DataExtractServiceImpl;
import com.marksandspencer.utils.serverless.domain.DataExtractVariables;
import com.marksandspencer.utils.serverless.service.KubernetesPodService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;
import static org.junit.Assert.assertEquals;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class DataExtractServiceTest {

    @Mock
    private DataExtractStatus dataExtractStatus;

    @Mock
    private DataExtractStatus dataExtractStatus1;

    @Mock
    private DataExtractStatus newDataExtractStatus;

    @Mock
    private DataExtractStatusHelper statusHelper;

    @InjectMocks
    private DataExtractServiceImpl dataExtractService;

    @Mock
    private ProductRequest productRequest;

    @Mock
    private  DataExtractHelper dataExtractHelper;

    @Mock
    private KubernetesPodService kubernetesPodService;

    private static final String EXTRACT_NAME = "bomproducts";

    private static final String statusId = "1000";

    private static  Instant START_TIMESTAMP = null;

    private String transactionId = "aee92398485323e43o";

    @Before
    public void setUp() {
        START_TIMESTAMP = Instant.now().minus(1, ChronoUnit.DAYS);
        productRequest = new ProductRequest();
        dataExtractStatus = new DataExtractStatus(EXTRACT_NAME , START_TIMESTAMP, null , null, START_TIMESTAMP, transactionId);
    }

    @Test
    public void shouldStartNewExtractIfNeedNewExtract() throws IOException {
        when(statusHelper.getDataExtractStatusByRequestUrl(anyString(), anyString())).thenReturn(dataExtractStatus);
        final DataExtractStatus status = new DataExtractStatus("extractName", Instant.now(), COMPLETED, null, null, null);
        when(statusHelper.needNewExtract(dataExtractStatus)).thenReturn(true);
        when(dataExtractHelper.populateDataExtractVariables(productRequest , dataExtractStatus.getId())).thenReturn(new DataExtractVariables());
        dataExtractStatus.setId(statusId);
        when(dataExtractHelper.populateDataExtractVariables(productRequest , dataExtractStatus.getId())).thenReturn(new DataExtractVariables());
        when(statusHelper.setExtractionStatusByUrl(any() , any(), any(), any())).thenReturn(status);
        when(statusHelper.setExtractionStatusByUrl(any() , any(), any(), any(), any())).thenReturn(status);
        when(statusHelper.needNewExtract(dataExtractStatus)).thenReturn(true);
        final DataExtractStatus returnedStatus = dataExtractService.extractData(productRequest);

        verify(statusHelper , times(1) ).setExtractionStatusByUrl(any() , any(), any(), any());
        verify(kubernetesPodService , times(1)).createKubernetesPod( any() , any());
    }

    @Test
    public void shouldNotStartNewExtractIfDoesNotNeedNewExtract() throws IOException {
        final DataExtractStatus status = new DataExtractStatus("extractName", Instant.now(), COMPLETED, null, null, null);
        final DataExtractStatus expectedStatus = cloneStatus(status);
        when(statusHelper.needNewExtract(status)).thenReturn(false);
        when(statusHelper.isDataExtractionRunning(status)).thenReturn(false);
        when(dataExtractHelper.populateDataExtractVariables(productRequest , dataExtractStatus.getId())).thenReturn(new DataExtractVariables());
        dataExtractStatus.setId(statusId);
        when(statusHelper.isDataExtractFailed(dataExtractStatus)).thenReturn(false);
        when(statusHelper.getDataExtractStatusByRequestUrl(anyString(), anyString())).thenReturn(expectedStatus);

        final DataExtractStatus returnedStatus = dataExtractService.extractData(productRequest);

        assertEquals(expectedStatus, returnedStatus);

    }

    @Test
    public void shouldSetStatusToInProgressIfExtractAlreadyRunning() throws IOException {
        final DataExtractStatus status = new DataExtractStatus("extractName", START_TIMESTAMP, STARTED, null, null, null);
        final DataExtractStatus expectedStatus = cloneStatus(status);
        expectedStatus.setExtractStatus(IN_PROGRESS);
        when(statusHelper.isDataExtractFailed(dataExtractStatus)).thenReturn(false);

        when(statusHelper.needNewExtract(status)).thenReturn(false);
        when(statusHelper.isDataExtractionRunning(status)).thenReturn(true);
        mockCommonBehaviour();
        final DataExtractStatus returnedStatus = dataExtractService.extractData(productRequest);

        assertEquals(expectedStatus, returnedStatus);


    }

    private DataExtractStatus cloneStatus(final DataExtractStatus status) {
        return new DataExtractStatus(status.getExtractName(), status.getExtractTime(), status.getExtractStatus(), null,  null, null);
    }

    private void mockCommonBehaviour() {
        final DataExtractStatus status = new DataExtractStatus("extractName", START_TIMESTAMP, IN_PROGRESS, null, null, null);
        when(statusHelper.getDataExtractStatusByRequestUrl(anyString(), anyString())).thenReturn(cloneStatus(status));
        when(statusHelper.setExtractionStatusByUrl(any(), any(), any(), any())).thenReturn(cloneStatus(status));
        when(statusHelper.setExtractionStatusByUrl(any() , any(), any(), any(), any())).thenReturn(cloneStatus(status));
        dataExtractStatus.setId(statusId);
        when(dataExtractHelper.populateDataExtractVariables(productRequest , dataExtractStatus.getId())).thenReturn(new DataExtractVariables());
    }

}