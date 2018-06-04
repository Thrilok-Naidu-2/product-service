package com.marksandspencer.product.service;

import com.marksandspencer.product.domain.ProductIntegrityData;
import com.marksandspencer.product.domain.response.ProductCountResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.text.ParseException;
import java.util.List;

public interface ProductMetaService {

	ProductCountResponse getProductsCount();

	ProductIntegrityData reconcileProductData(String fromdate, String todate, MultipartFile file) throws IOException, ParseException;

	List<ProductIntegrityData> getProductIntegrityDataListForDateRange(String fromdate, String todate);
}
