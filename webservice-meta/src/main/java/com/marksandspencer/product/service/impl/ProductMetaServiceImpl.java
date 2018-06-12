package com.marksandspencer.product.service.impl;

import com.marksandspencer.product.domain.ProductIntegrityData;
import com.marksandspencer.product.domain.response.ProductCountResponse;
import com.marksandspencer.product.domain.wrappers.response.SourceTransactionIds;
import com.marksandspencer.product.helper.DataReconciliationHelper;
import com.marksandspencer.product.repository.ProductIntegrityDataRepository;
import com.marksandspencer.product.repository.ProductRepository;
import com.marksandspencer.product.service.ProductMetaService;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;

import static java.util.concurrent.Executors.newFixedThreadPool;

@Service
public class ProductMetaServiceImpl implements ProductMetaService {

	public static final String COMPLETED = "Completed";

	public static final String STARTED = "Started";

	private final ProductRepository productRepository;

	private final ProductIntegrityDataRepository productIntegrityDataRepository;

	private final Log logger = LogFactory.getLog(getClass());

	public ProductMetaServiceImpl(final ProductRepository productRepository, final ProductIntegrityDataRepository productIntegrityDataRepository) {
		this.productRepository = productRepository;
		this.productIntegrityDataRepository = productIntegrityDataRepository;
	}

	@Override
	public ProductCountResponse getProductsCount() {
		return new ProductCountResponse(productRepository.count());
	}

	/*
	* This method will read the IDoc Numbers from CSV , compare the same with list retrieved data.
	* Then save the comparison results to separate collection
	* */
	@Override
	public ProductIntegrityData reconcileProductData(final String fromDate, final String toDate, final MultipartFile multipartFile) throws ParseException, IOException {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
		LocalDate dateFrom = LocalDate.parse(fromDate, formatter);
		LocalDate dateTo = LocalDate.parse(toDate, formatter);
		logger.debug("reconcileProductData for " + dateFrom + " - " + dateTo);
		ProductIntegrityData productIntegrityData = productIntegrityDataRepository.findByFromDateAndToDate(dateFrom, dateTo);
		if (productIntegrityData != null) {
			logger.debug("productIntegrityData already present in product admin document for " + dateFrom + " - " + dateTo);
			return productIntegrityData;
		}
		productIntegrityData = new ProductIntegrityData(dateFrom, dateTo, null, null, STARTED);
		productIntegrityDataRepository.save(productIntegrityData);
		startDataIntegrityCheckAsync(productIntegrityData, multipartFile);
		return productIntegrityData;
	}

	@Override
	public ProductIntegrityData getProductIntegrityDataForDateRange(final String fromDate, final String toDate) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
		LocalDate dateFrom = LocalDate.parse(fromDate, formatter);
		LocalDate dateTo = LocalDate.parse(toDate, formatter);
		return productIntegrityDataRepository.findByFromDateAndToDate(dateFrom, dateTo);
	}

	@Async
	@Override
	public AsyncResult<ProductIntegrityData> startDataIntegrityCheckAsync(ProductIntegrityData productIntegrityData, final MultipartFile multipartFile) {
		try {
			List<String> sourceTransactionIds = new ArrayList<String>();
			List<String> presentInCsvNotInDb = new ArrayList<String>();
			List<String> presentInDbNotInCsv = new ArrayList<String>();

			final ExecutorService executor = newFixedThreadPool(10);
			executor.execute(() -> {
				try {
					compareData(productIntegrityData, multipartFile, sourceTransactionIds, presentInCsvNotInDb, presentInDbNotInCsv);
				} catch (IOException e) {
					logger.error("exception occured while running comparison " + e.getMessage());
					productIntegrityData.setStatus(e.getMessage());
				}
			});

		} catch (Throwable throwable) {
			productIntegrityDataRepository.delete(productIntegrityData);
			productIntegrityData.setStatus(throwable.getMessage());
			logger.error("exception occured while executing threads " + throwable.getMessage());
		}
		return new AsyncResult<ProductIntegrityData>(productIntegrityData);
	}

	private void compareData(final ProductIntegrityData productIntegrityData, final MultipartFile multipartFile, final List<String> sourceTransactionIds, final List<String> presentInCsvNotInDb, final List<String> presentInDbNotInCsv) throws IOException {
		List<String> iDocNumberList = DataReconciliationHelper.getCSVContents(multipartFile);
		iDocNumberList.sort(null);
		List<SourceTransactionIds> productsList = productRepository.findSourceTransactionIdsBetweenDates(productIntegrityData.getFromDate(), productIntegrityData.getToDate());
		productsList.forEach(product -> {
			sourceTransactionIds.add(product.getSourceTransactionId());
		});
		logger.debug(" db contents size " + sourceTransactionIds.size());
		logger.debug(" csv contents size " + sourceTransactionIds.size());
		DataReconciliationHelper.compareSortedLists(
				iDocNumberList, sourceTransactionIds,
				presentInCsvNotInDb, presentInDbNotInCsv);

		productIntegrityData.setAdditionalIDocsInCSV(presentInCsvNotInDb);
		productIntegrityData.setAdditionalIDocsInDB(presentInDbNotInCsv);

		logger.debug(" presentInCsvNotInDb contents size " + presentInCsvNotInDb.size());
		logger.debug(" presentInDbNotInCsv contents size " + presentInDbNotInCsv.size());

		productIntegrityData.setStatus(COMPLETED);
		productIntegrityDataRepository.save(productIntegrityData);
	}
}

