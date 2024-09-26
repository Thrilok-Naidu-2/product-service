package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.ProductRequest;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.service.impl.DataExtractServiceImpl;
import com.marksandspencer.utils.serverless.domain.DynamicPodAppProperties;
import com.marksandspencer.utils.serverless.domain.KubernetesParameters;
import com.marksandspencer.utils.serverless.service.KubernetesPodService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.Executor;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.WARN)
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

    @Mock
    private KubernetesParameters kubernetesParameters;

    @Mock
    private Executor executor;

    private static final String EXTRACT_NAME = "bomproducts";

    private static final String statusId = "1000";

    private static  Instant START_TIMESTAMP = null;

    private String transactionId = "aee92398485323e43o";

    @BeforeEach
    public void setUp() {
        START_TIMESTAMP = Instant.now().minus(1, ChronoUnit.DAYS);
        productRequest = new ProductRequest();
        productRequest.setUrl("http://dummyurl.com");
        dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, START_TIMESTAMP, null, null, START_TIMESTAMP, transactionId);
    }

    @Test
    public void shouldStartNewExtractIfNeedNewExtract() throws IOException {
        when(statusHelper.getDataExtractStatusByRequestUrl(any(), any())).thenReturn(dataExtractStatus);
        final DataExtractStatus status = new DataExtractStatus("extractName", Instant.now(), COMPLETED, null, null, null);
        when(statusHelper.needNewExtract(dataExtractStatus)).thenReturn(true);
        when(dataExtractHelper.populateDataExtractVariables(productRequest, dataExtractStatus.getId(), "x-transaction-id", null)).thenReturn(new DynamicPodAppProperties());
        dataExtractStatus.setId(statusId);
        when(statusHelper.setExtractionStatusByUrl(any(), any(), any(), any())).thenReturn(status);

        final DataExtractStatus returnedStatus = dataExtractService.extractData(productRequest);

        verify(statusHelper, times(1)).setExtractionStatusByUrl(any(), any(), any(), any());
        verify(kubernetesPodService, times(1)).createKubernetesPod(any(), any(), any(), any());
    }

    @Test
    public void shouldNotStartNewExtractIfDoesNotNeedNewExtract() throws IOException {
        final DataExtractStatus status = new DataExtractStatus("extractName", Instant.now(), COMPLETED, null, null, null);
        final DataExtractStatus expectedStatus = cloneStatus(status);
        when(statusHelper.needNewExtract(any())).thenReturn(false);
        when(statusHelper.isDataExtractionRunning(any())).thenReturn(false);
        when(statusHelper.getDataExtractStatusByRequestUrl(any(), any())).thenReturn(expectedStatus);

        final DataExtractStatus returnedStatus = dataExtractService.extractData(productRequest);
        assertEquals(expectedStatus, returnedStatus);

    }

    @Test
    public void shouldSetStatusToInProgressIfExtractAlreadyRunning() throws IOException {
        final DataExtractStatus status = new DataExtractStatus("extractName", START_TIMESTAMP, STARTED, null, null, null);
        final DataExtractStatus expectedStatus = new DataExtractStatus("extractName", START_TIMESTAMP, IN_PROGRESS, null, null, null);

        when(statusHelper.needNewExtract(any())).thenReturn(false);
        when(statusHelper.isDataExtractionRunning(any())).thenReturn(true);
        when(statusHelper.isDataExtractFailed(any())).thenReturn(false);
        when(statusHelper.getDataExtractStatusByRequestUrl(any(), any())).thenReturn(status);

        final DataExtractStatus returnedStatus = dataExtractService.extractData(productRequest);
        assertEquals(expectedStatus, returnedStatus);

    }

    private DataExtractStatus cloneStatus(final DataExtractStatus status) {
        return new DataExtractStatus(status.getExtractName(), status.getExtractTime(), status.getExtractStatus(), null,  null, null);
    }

}