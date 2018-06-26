package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.DataExtractStatus;

public interface DataExtractService {

    DataExtractStatus extractData();

    DataExtractStatus extractDeliveryData();
}
