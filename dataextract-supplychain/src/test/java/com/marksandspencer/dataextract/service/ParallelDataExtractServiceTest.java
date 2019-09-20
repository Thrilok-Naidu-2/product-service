package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.DataExtractStatus;
import com.marksandspencer.dataextract.domain.ExtractStatus;
import com.marksandspencer.dataextract.domain.ProductRequest;
import com.marksandspencer.dataextract.service.impl.ParallelDataExtractServiceImpl;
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

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.Executor;

import static com.marksandspencer.dataextract.domain.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.ExtractStatus.RESTARTED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class ParallelDataExtractServiceTest {

	@Mock
	private DataExtractStatusHelper statusHelper;

	@Mock
	private DataExtractHelper dataExtractHelper;

	@Mock
	private KubernetesPodService kubernetesPodService;

	@Mock
	private KubernetesParameters kubernetesParameters;

	@Mock
	private Executor executor;

	@InjectMocks
	private ParallelDataExtractServiceImpl parallelDataExtractService;

	private static final String URL = "api/products/v1/context/dataextract/supplyChainMethod";

	private static final String EXTRACT_TYPE = "SupplyChain";

	private static final String EXTRACT_NAME = "parallelProductSupplyChainList";

	private static final String statusId = "1000";

	private static final Instant START_TIMESTAMP = Instant.now().minus(1, ChronoUnit.DAYS);

	ProductRequest productRequest;

	DataExtractStatus dataExtractStatus;

	@BeforeEach
	public void setUp() {
		productRequest = new ProductRequest();
		//productRequest.setExtractName(EXTRACT_NAME);
		dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, START_TIMESTAMP, null, null, START_TIMESTAMP);
	}

	@Test
	public void shouldStartNewExtractIfNeedNewExtract() {

		givenProductRequest();

		mockCommonBehaviour();

		mockNeedNewExtractTrue();

		whenExtractData();

		thenAssertNewExtractIsStartedAndContainerIsInvoked();
	}


	@Test
	public void shouldNotStartNewExtractIfDoesNotNeedNewExtract() {

		givenProductRequest();

		mockCommonBehaviour();

		mockNeedNewExtractFalse();

		mockFailedExtract(false);

		whenExtractData();

		thenAssertContainerIsNotInvoked();

	}

	@Test
	public void shouldSetStatusAsInProgressIfExtractIsRunning() {

		givenProductRequest();

		mockCommonBehaviour();

		mockNeedNewExtractFalse();

		mockFailedExtract(false);

		whenExtractData();

		thenAssertExtractIsInProgress();
	}

	@Test
	public void shouldSetStatusAsRestartedIfExtractHasFailed() {

		givenProductRequest();

		mockCommonBehaviour();

		mockNeedNewExtractFalse();

		mockFailedExtract(true);

		whenExtractData();

		thenAssertExtractIsRestarted();
	}

	private void givenProductRequest() {
		productRequest.setUrl(URL);
	}

	private void mockCommonBehaviour() {
		when(statusHelper.getDataExtractStatusByRequestUrl(any())).thenReturn(dataExtractStatus);
		when(statusHelper.setExtractionStatusByUrl(any(), any())).thenReturn(dataExtractStatus);
		when(statusHelper.setExtractionStatusByUrl(any(), any(), any(), any())).thenReturn(dataExtractStatus);
		when(statusHelper.setExtractionStatusByUrl(any(), any(), any())).thenReturn(dataExtractStatus);
		dataExtractStatus.setId(statusId);
	}

	private void mockNeedNewExtractTrue() {
		when(statusHelper.needNewExtract(any(), any())).thenReturn(true);
	}

	private void mockNeedNewExtractFalse() {
		when(statusHelper.needNewExtract(any(), any())).thenReturn(false);
		when(statusHelper.isDataExtractionRunning(dataExtractStatus)).thenReturn(true);
	}

	private void mockFailedExtract(final boolean hasFailed) {
		when(statusHelper.isDataExtractFailed(any(), any())).thenReturn(hasFailed);

	}

	private void whenExtractData() {
		parallelDataExtractService.extractData(productRequest);
	}

	private void thenAssertNewExtractIsStartedAndContainerIsInvoked() {
		verify(statusHelper, times(1)).setExtractionStatusByUrl(ExtractStatus.STARTED, productRequest.getUrl());
		verify(kubernetesPodService, times(1)).createKubernetesPod(any(), any());
	}

	private void thenAssertContainerIsNotInvoked() {
		verify(statusHelper, never()).setExtractionStatusByUrl(ExtractStatus.STARTED, productRequest.getUrl());
		verify(kubernetesPodService, never()).createKubernetesPod(any(), any());
		assertEquals(dataExtractStatus.getExtractStatus(), IN_PROGRESS);
	}

	private void thenAssertExtractIsInProgress() {
		verify(statusHelper, never()).setExtractionStatusByUrl(ExtractStatus.STARTED, productRequest.getUrl());
		verify(kubernetesPodService, never()).createKubernetesPod(any(), any());
		assertEquals(dataExtractStatus.getExtractStatus(), IN_PROGRESS);
	}

	private void thenAssertExtractIsRestarted() {
		verify(statusHelper, times(1)).setExtractionStatusByUrl(ExtractStatus.STARTED, productRequest.getUrl(), dataExtractStatus);
		verify(kubernetesPodService, times(1)).createKubernetesPod(any(), any());
		assertEquals(dataExtractStatus.getExtractStatus(), RESTARTED);
	}

}
