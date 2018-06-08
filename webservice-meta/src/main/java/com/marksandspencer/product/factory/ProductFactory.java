package com.marksandspencer.product.factory;


import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductIntegrityData;
import com.marksandspencer.product.domain.wrappers.response.SourceTransactionIds;

import java.time.Instant;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;


public class ProductFactory {

	private static final String DEFAULT_PRODUCT_ID = "1234";

	/**
	 * Default Product.
	 *
	 * @return default mock product object
	 */
	public static Product getProduct() {
		return getProduct(DEFAULT_PRODUCT_ID);
	}

	/**
	 * The fields of Product with mock data added in.
	 *
	 * @return mocked product object
	 */

	private static Product getProduct(final String productId) {
		final Product product = new Product();
		product.setProductId(productId);
		product.setParentProductId("1-2-1");
		product.setStatus("01");
		product.setLastUpdatedSource(getFormattedTimestamp());
		product.setSuspendedDate(LocalDate.of(2016, Month.SEPTEMBER, 27));
		return product;
	}

	private static Instant getFormattedTimestamp() {
		return Instant.now();
	}


	public static List<SourceTransactionIds> getSourceTransactionIds() {
		final List<SourceTransactionIds> transactionIdsList = new ArrayList<>();
		final SourceTransactionIds sourceTransactionIds1 = new SourceTransactionIds();
		final SourceTransactionIds sourceTransactionIds2 = new SourceTransactionIds();
		sourceTransactionIds1.setSourceTransactionId("0000001641373308");
		sourceTransactionIds1.setTotal(32L);
		sourceTransactionIds2.setSourceTransactionId("0000001643171231");
		sourceTransactionIds2.setTotal(25L);
		transactionIdsList.add(sourceTransactionIds1);
		transactionIdsList.add(sourceTransactionIds2);
		return transactionIdsList;
	}

	public static ProductIntegrityData getProductIntegrityData() {
		final String fromDateStr = "28-05-2018";
		final String toDateStr = "29-05-2018";
		final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
		final LocalDate dateFrom = LocalDate.parse(fromDateStr, formatter);
		final LocalDate dateTo = LocalDate.parse(toDateStr, formatter);
		List<String> presentInCSVnotInDB = new ArrayList<String>();
		presentInCSVnotInDB.add("0000001643171231");
		List<String> presentInDBnotInCSV = new ArrayList<String>();
		presentInDBnotInCSV.add("0000001641373308");
		return new ProductIntegrityData(dateFrom, dateTo, presentInDBnotInCSV, presentInCSVnotInDB, "Completed");

	}

	public static ProductIntegrityData getProductIntegrityDataStarted() {
		final String fromDateStr = "28-05-2018";
		final String toDateStr = "29-05-2018";
		final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
		final LocalDate dateFrom = LocalDate.parse(fromDateStr, formatter);
		final LocalDate dateTo = LocalDate.parse(toDateStr, formatter);
		List<String> presentInCSVnotInDB = new ArrayList<String>();
		List<String> presentInDBnotInCSV = new ArrayList<String>();
		return new ProductIntegrityData(dateFrom, dateTo, presentInDBnotInCSV, presentInCSVnotInDB, "Started");

	}



	public static List<ProductIntegrityData> getProductIntegrityDataList() {
		List<ProductIntegrityData> list = new ArrayList<>();
		list.add(getProductIntegrityData());
		return list;
	}
}
