package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.ProductRequest;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;

public interface DataExtractService {

    DataExtractStatus extractData(ProductRequest productRequest);
}
