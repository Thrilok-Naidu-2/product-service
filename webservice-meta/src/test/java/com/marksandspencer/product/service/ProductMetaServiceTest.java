package com.marksandspencer.product.service;

import com.marksandspencer.product.domain.ProductIntegrityData;
import com.marksandspencer.product.domain.response.ProductCountResponse;
import com.marksandspencer.product.domain.wrappers.response.SourceTransactionIds;
import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.repository.ProductIntegrityDataRepository;
import com.marksandspencer.product.repository.ProductRepository;
import com.marksandspencer.product.service.impl.ProductMetaServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.io.IOException;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;

import static java.util.concurrent.Executors.newFixedThreadPool;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(SpringExtension.class)
@ActiveProfiles("test")
public class ProductMetaServiceTest {

	public static final String COMPLETED = "Completed";

	public static final String DATA = "data";

	public static final String FILENAME_TXT = "filename.txt";

	public static final String TEXT_PLAIN = "text/plain";

	public static final String STARTED = "Started";


	private final List<SourceTransactionIds> defaultSourceTransactionIDs = ProductFactory.getSourceTransactionIds();

	private ProductMetaService productMetaService;

	private final ProductRepository productRepository = mock(ProductRepository.class);

	private final ProductIntegrityDataRepository productIntegrityDataRepository = mock(ProductIntegrityDataRepository.class);

	private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

	private final String fromDateStr = "28-05-2018";

	private final String toDateStr = "29-05-2018";

	private final LocalDate dateFrom = LocalDate.parse(fromDateStr, formatter);

	private final LocalDate dateTo = LocalDate.parse(toDateStr, formatter);

	private final ProductIntegrityData defaultProductIntegrityData = ProductFactory.getProductIntegrityData();

	@BeforeEach
	public void setup() {
		productMetaService = new ProductMetaServiceImpl(productRepository, productIntegrityDataRepository);
	}

	@Test
	public void shouldGetProductsCount() {
		when(productRepository.count()).thenReturn(100L);
		final ProductCountResponse response = productMetaService.getProductsCount();
		assertThat(response.getCount(), is(100L));
	}

	@Test
	public void shouldReturnCompletedIfCheckAlreadyCompleted() throws IOException, ParseException {
		when(productIntegrityDataRepository.findByFromDateAndToDate(dateFrom, dateTo)).thenReturn(defaultProductIntegrityData);
		MockMultipartFile firstFile = new MockMultipartFile(DATA, FILENAME_TXT, TEXT_PLAIN, "0000001643171231".getBytes());

		final ProductIntegrityData result = productMetaService.reconcileProductData(fromDateStr, toDateStr, firstFile);
		verify(productIntegrityDataRepository, times(1)).findByFromDateAndToDate(dateFrom, dateTo);
		assertEquals(result.getStatus(), COMPLETED);
		assertEquals(result.getAdditionalIDocsInCSV().contains("0000001641373308"), true);
		assertEquals(result.getAdditionalIDocsInDB().contains("0000001643171231"), true);

	}

	@Test
	public void shouldReturnStartedIfCheckAlreadyStarted() throws IOException, ParseException {
		when(productIntegrityDataRepository.findByFromDateAndToDate(dateFrom, dateTo)).thenReturn(ProductFactory.getProductIntegrityDataStarted());
		when(productRepository.findSourceTransactionIdsBetweenDates(dateFrom, dateTo)).thenReturn(defaultSourceTransactionIDs);
		MockMultipartFile firstFile = new MockMultipartFile(DATA, FILENAME_TXT, TEXT_PLAIN, "0000001643171231".getBytes());

		final ProductIntegrityData result = productMetaService.reconcileProductData(fromDateStr, toDateStr, firstFile);
		verify(productIntegrityDataRepository, times(1)).findByFromDateAndToDate(dateFrom, dateTo);
		assertEquals(result.getStatus(), STARTED);
		assertEquals(result.getAdditionalIDocsInCSV().isEmpty(), true);
		assertEquals(result.getAdditionalIDocsInDB().isEmpty(), true);
	}

	@Test
	public void shouldReturnStartedForNew() throws IOException, ParseException {
		when(productIntegrityDataRepository.findByFromDateAndToDate(dateFrom, dateTo)).thenReturn(null);
		when(productRepository.findSourceTransactionIdsBetweenDates(dateFrom, dateTo)).thenReturn(defaultSourceTransactionIDs);
		MockMultipartFile firstFile = new MockMultipartFile(DATA, FILENAME_TXT, TEXT_PLAIN, "0000001643171231".getBytes());

		final ProductIntegrityData result = productMetaService.reconcileProductData(fromDateStr, toDateStr, firstFile);
		verify(productIntegrityDataRepository, times(1)).findByFromDateAndToDate(dateFrom, dateTo);
		assertEquals(result.getStatus(), STARTED);
		assertNull(result.getAdditionalIDocsInCSV());
		assertNull(result.getAdditionalIDocsInDB());
	}


	@Test
	@Disabled
	public void shouldReturnAdditionalRecordsDataFromCSV() throws IOException, ParseException, ExecutionException, InterruptedException {
		when(productIntegrityDataRepository.findByFromDateAndToDate(dateFrom, dateTo)).thenReturn(null);
		when(productRepository.findSourceTransactionIdsBetweenDates(dateFrom, dateTo)).thenReturn(defaultSourceTransactionIDs);
		MockMultipartFile firstFile = new MockMultipartFile(DATA, FILENAME_TXT, TEXT_PLAIN, "0000001643171231\n0000001641373308\n0000001597522208".getBytes());

		CompletableFuture<AsyncResult<ProductIntegrityData>> future = new CompletableFuture<>();
		final ExecutorService executorService = newFixedThreadPool(1);
		executorService.submit(new Runnable() {
			@Override
			public void run() {
				future.complete(productMetaService.startDataIntegrityCheckAsync(defaultProductIntegrityData, firstFile));
			}
		});
		final AsyncResult<ProductIntegrityData> result = future.get();
		assertTrue(result.isDone());

		assertEquals(result.get().getStatus(), COMPLETED);
		assertEquals(result.get().getAdditionalIDocsInDB().isEmpty(), true);
		assertEquals(result.get().getAdditionalIDocsInCSV().contains("0000001597522208"), true);
	}

	@Test
	@Disabled
	public void shouldReturnAdditionalRecordsDataFromDBAndCSV() throws IOException, ParseException, ExecutionException, InterruptedException {
		when(productIntegrityDataRepository.findByFromDateAndToDate(dateFrom, dateTo)).thenReturn(null);
		when(productRepository.findSourceTransactionIdsBetweenDates(dateFrom, dateTo)).thenReturn(defaultSourceTransactionIDs);
		MockMultipartFile firstFile = new MockMultipartFile(DATA, FILENAME_TXT, TEXT_PLAIN, "0000001643171231\n0000001597522208".getBytes());

		CompletableFuture<AsyncResult<ProductIntegrityData>> future = new CompletableFuture<>();
		final ExecutorService executorService = newFixedThreadPool(1);
		executorService.submit(new Runnable() {
			@Override
			public void run() {
				future.complete(productMetaService.startDataIntegrityCheckAsync(defaultProductIntegrityData, firstFile));
			}
		});
		final AsyncResult<ProductIntegrityData> result = future.get();
		assertTrue(result.isDone());
		assertEquals(result.get().getStatus(), COMPLETED);
		assertEquals(result.get().getAdditionalIDocsInDB().contains("0000001641373308"), true);
		assertEquals(result.get().getAdditionalIDocsInCSV().contains("0000001597522208"), true);
	}

	@Test
	@Disabled
	public void shouldReturnNoAdditionalRecordsData() throws IOException, ParseException, ExecutionException, InterruptedException {
		when(productIntegrityDataRepository.findByFromDateAndToDate(dateFrom, dateTo)).thenReturn(null);
		when(productRepository.findSourceTransactionIdsBetweenDates(dateFrom, dateTo)).thenReturn(defaultSourceTransactionIDs);
		MockMultipartFile firstFile = new MockMultipartFile(DATA, FILENAME_TXT, TEXT_PLAIN, "0000001643171231\n0000001641373308".getBytes());

		CompletableFuture<AsyncResult<ProductIntegrityData>> future = new CompletableFuture<>();
		final ExecutorService executorService = newFixedThreadPool(1);
		executorService.submit(new Runnable() {
			@Override
			public void run() {
				future.complete(productMetaService.startDataIntegrityCheckAsync(defaultProductIntegrityData, firstFile));
			}
		});
		final AsyncResult<ProductIntegrityData> result = future.get();
		assertTrue(result.isDone());
		assertEquals(result.get().getStatus(), COMPLETED);
		assertEquals(result.get().getAdditionalIDocsInDB().isEmpty(), true);
		assertEquals(result.get().getAdditionalIDocsInCSV().isEmpty(), true);
	}

	@Test
	public void shouldReturnProductIntegrityDataForDateRange() throws IOException, ParseException {
		when(productIntegrityDataRepository.findByFromDateAndToDate(dateFrom, dateTo)).thenReturn(null);
		when(productIntegrityDataRepository.findByFromDateAndToDate(dateFrom, dateTo)).thenReturn(defaultProductIntegrityData);

		final ProductIntegrityData result = productMetaService.getProductIntegrityDataForDateRange(fromDateStr, toDateStr);
		verify(productIntegrityDataRepository, times(1)).findByFromDateAndToDate(dateFrom, dateTo);
		assertEquals(result.getAdditionalIDocsInCSV(), defaultProductIntegrityData.getAdditionalIDocsInCSV());
		assertEquals(result.getAdditionalIDocsInDB(), defaultProductIntegrityData.getAdditionalIDocsInDB());
		assertEquals(result.getStatus(), defaultProductIntegrityData.getStatus());

	}
}
