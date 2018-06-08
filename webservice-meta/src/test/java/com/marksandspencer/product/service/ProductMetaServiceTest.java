package com.marksandspencer.product.service;

import com.marksandspencer.product.domain.ProductIntegrityData;
import com.marksandspencer.product.domain.response.ProductCountResponse;
import com.marksandspencer.product.domain.wrappers.response.SourceTransactionIds;
import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.repository.ProductIntegrityDataRepository;
import com.marksandspencer.product.repository.ProductRepository;
import com.marksandspencer.product.service.impl.ProductMetaServiceImpl;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class ProductMetaServiceTest {

	public static final String COMPLETED = "Completed";

	public static final String DATA = "data";

	public static final String FILENAME_TXT = "filename.txt";

	public static final String TEXT_PLAIN = "text/plain";

	@Rule
	public ExpectedException thrown = ExpectedException.none();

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

	@Before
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
		assertEquals(result.getStatus(), "Started");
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
		assertEquals(result.getStatus(), COMPLETED);
		assertEquals(result.getAdditionalIDocsInCSV().isEmpty(), true);
		assertEquals(result.getAdditionalIDocsInDB().contains("0000001641373308"), true);
	}


	@Test
	public void shouldReturnAdditionalRecordsDataFromCSV() throws IOException, ParseException {
		when(productIntegrityDataRepository.findByFromDateAndToDate(dateFrom, dateTo)).thenReturn(null);
		when(productRepository.findSourceTransactionIdsBetweenDates(dateFrom, dateTo)).thenReturn(defaultSourceTransactionIDs);
		MockMultipartFile firstFile = new MockMultipartFile(DATA, FILENAME_TXT, TEXT_PLAIN, "0000001643171231\n0000001641373308\n0000001597522208".getBytes());

		final ProductIntegrityData result = productMetaService.reconcileProductData(fromDateStr, toDateStr, firstFile);
		verify(productIntegrityDataRepository, times(1)).findByFromDateAndToDate(dateFrom, dateTo);
		verify(productRepository, times(1)).findSourceTransactionIdsBetweenDates(dateFrom, dateTo);
		assertEquals(result.getStatus(), COMPLETED);
		assertEquals(result.getAdditionalIDocsInDB().isEmpty(), true);
		assertEquals(result.getAdditionalIDocsInCSV().contains("0000001597522208"), true);
	}

	@Test
	public void shouldReturnAdditionalRecordsDataFromDBAndCSV() throws IOException, ParseException {
		when(productIntegrityDataRepository.findByFromDateAndToDate(dateFrom, dateTo)).thenReturn(null);
		when(productRepository.findSourceTransactionIdsBetweenDates(dateFrom, dateTo)).thenReturn(defaultSourceTransactionIDs);
		MockMultipartFile firstFile = new MockMultipartFile(DATA, FILENAME_TXT, TEXT_PLAIN, "0000001643171231\n0000001597522208".getBytes());

		final ProductIntegrityData result = productMetaService.reconcileProductData(fromDateStr, toDateStr, firstFile);
		verify(productRepository, times(1)).findSourceTransactionIdsBetweenDates(dateFrom, dateTo);
		verify(productIntegrityDataRepository, times(1)).findByFromDateAndToDate(dateFrom, dateTo);
		assertEquals(result.getStatus(), COMPLETED);
		assertEquals(result.getAdditionalIDocsInDB().contains("0000001641373308"), true);
		assertEquals(result.getAdditionalIDocsInCSV().contains("0000001597522208"), true);
	}

	@Test
	public void shouldReturnNoAdditionalRecordsData() throws IOException, ParseException {
		when(productIntegrityDataRepository.findByFromDateAndToDate(dateFrom, dateTo)).thenReturn(null);
		when(productRepository.findSourceTransactionIdsBetweenDates(dateFrom, dateTo)).thenReturn(defaultSourceTransactionIDs);
		MockMultipartFile firstFile = new MockMultipartFile(DATA, FILENAME_TXT, TEXT_PLAIN, "0000001643171231\n0000001641373308".getBytes());

		final ProductIntegrityData result = productMetaService.reconcileProductData(fromDateStr, toDateStr, firstFile);
		verify(productRepository, times(1)).findSourceTransactionIdsBetweenDates(dateFrom, dateTo);
		assertEquals(result.getStatus(), COMPLETED);
		assertEquals(result.getAdditionalIDocsInDB().isEmpty(), true);
		assertEquals(result.getAdditionalIDocsInCSV().isEmpty(), true);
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
