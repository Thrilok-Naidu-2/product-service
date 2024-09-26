package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.StatusEventRequest;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;

public interface DataExtractService {

    DataExtractStatus extractDataByStatus(final StatusEventRequest statusEventRequest);
}
