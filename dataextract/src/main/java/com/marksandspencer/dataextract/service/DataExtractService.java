package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.Product;

import java.util.List;
import java.util.concurrent.Future;

/**
 * Created by b8569616_Sachin_Shetty on 04/05/2017.
 */
public interface DataExtractService {

    List<Product> getProductListing();

    Future<String> extractData();

    boolean isDataExtractionRunning();

    boolean getLatestExtract();
}
