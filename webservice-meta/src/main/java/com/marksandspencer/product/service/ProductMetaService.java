package com.marksandspencer.product.service;

import com.marksandspencer.product.domain.ProductIntegrityData;
import com.marksandspencer.product.domain.response.ProductCountResponse;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.text.ParseException;

public interface ProductMetaService {

	ProductCountResponse getProductsCount();

	ProductIntegrityData reconcileProductData(String fromdate, String todate, MultipartFile file) throws IOException, ParseException;

	ProductIntegrityData getProductIntegrityDataForDateRange(String fromdate, String todate);

	@Async
	AsyncResult<ProductIntegrityData> startDataIntegrityCheckAsync(ProductIntegrityData productIntegrityData, MultipartFile multipartFile);
}
