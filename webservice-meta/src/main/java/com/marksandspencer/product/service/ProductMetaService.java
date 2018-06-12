package com.marksandspencer.product.service;

import com.marksandspencer.product.domain.ProductIntegrityData;
import com.marksandspencer.product.domain.response.ProductCountResponse;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.text.ParseException;

public interface ProductMetaService {

	ProductCountResponse getProductsCount();

	/**
	 * This method will return ProductIntegrityData after running reconciliation.
	 * @param fromdate accepts date in dd-mm-yyyy, throws ParseException
	 * @param todate accepts date in dd-mm-yyyy, throws ParseException
	 * @param file multipart file, throws IOException
	 * */
	ProductIntegrityData reconcileProductData(String fromdate, String todate, MultipartFile file) throws IOException, ParseException;

	/**
	 * This method will return ProductIntegrityData by searching with criteria.
	 * @param fromdate accepts date in dd-mm-yyyy, throws ParseException
	 * @param todate accepts date in dd-mm-yyyy, throws ParseException
	 * */
	ProductIntegrityData getProductIntegrityDataForDateRange(String fromdate, String todate);

	/**
	 * This method will run the reconciliation process asynchronously using ExecutorService.
	 * @param productIntegrityData with fromDate and toDate
	 * @param multipartFile multipart file
	 * */
	AsyncResult<ProductIntegrityData> startDataIntegrityCheckAsync(ProductIntegrityData productIntegrityData, MultipartFile multipartFile);
}
