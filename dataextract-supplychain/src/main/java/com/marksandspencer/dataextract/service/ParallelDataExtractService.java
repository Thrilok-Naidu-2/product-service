package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.DataExtractStatus;
import com.marksandspencer.dataextract.domain.ProductRequest;

public interface ParallelDataExtractService {

    DataExtractStatus extractData(final ProductRequest productRequest);
}
