package com.marksandspencer.dataextract.service.impl;

import com.marksandspencer.dataextract.configuration.Constant;
import com.marksandspencer.dataextract.domain.DataExtractStatus;
import com.marksandspencer.dataextract.service.ProductAsyncExtractor;
import com.marksandspencer.dataextract.service.DeliveryAsyncExtractorData;
import com.marksandspencer.dataextract.service.DataExtractService;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static com.marksandspencer.dataextract.domain.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.ExtractStatus.STARTED;

@Service
public class DataExtractServiceImpl implements DataExtractService {

    private final DataExtractStatusHelper statusHelper;

    private final ProductAsyncExtractor asyncExtractor;

    private final DeliveryAsyncExtractorData asyncExtractorDeliveryData;

    @Autowired
    public DataExtractServiceImpl(
            final DataExtractStatusHelper statusHelper,
            final ProductAsyncExtractor asyncExtractor,
            final DeliveryAsyncExtractorData asyncExtractorDeliveryData) {
        this.statusHelper = statusHelper;
        this.asyncExtractor = asyncExtractor;
        this.asyncExtractorDeliveryData = asyncExtractorDeliveryData;
    }

    @Override
    public DataExtractStatus extractData() {

        DataExtractStatus dataExtractStatus = statusHelper.getDataExtractStatus(Constant.EXTRACT_NAME);

        if (statusHelper.needNewExtract(dataExtractStatus)) {
            dataExtractStatus = startDataExtractProduct(Constant.EXTRACT_NAME);
        } else {
            if (statusHelper.isDataExtractionRunning(dataExtractStatus)) {
                //We dont set IN_PROGRESS status in the db but want to indicate it to the client
                //therefore translating the state in this case
                dataExtractStatus.setExtractStatus(IN_PROGRESS);
            }
        }

        return dataExtractStatus;
    }

    @Override
    public DataExtractStatus extractDeliveryData() {

        DataExtractStatus dataExtractStatus = statusHelper.getDataExtractStatus(Constant.EXTRACT_NAME_DELIVERY_DATA);

        if (statusHelper.needNewExtract(dataExtractStatus)) {
            dataExtractStatus = startDataExtractDelivery(Constant.EXTRACT_NAME_DELIVERY_DATA);
        } else {
            if (statusHelper.isDataExtractionRunning(dataExtractStatus)) {
                //We dont set IN_PROGRESS status in the db but want to indicate it to the client
                //therefore translating the state in this case
                dataExtractStatus.setExtractStatus(IN_PROGRESS);
            }
        }

        return dataExtractStatus;
    }


    private DataExtractStatus startDataExtractProduct(String extractorName) {
        final DataExtractStatus dataExtractStatus = statusHelper.setExtractionStatus(STARTED, extractorName);

        asyncExtractor.startDataExtractAsync();

        return dataExtractStatus;
    }

    private DataExtractStatus startDataExtractDelivery(String extractorName) {
        final DataExtractStatus dataExtractStatus = statusHelper.setExtractionStatus(STARTED, extractorName);

        asyncExtractorDeliveryData.startDataExtractAsync();

        return dataExtractStatus;
    }

}
