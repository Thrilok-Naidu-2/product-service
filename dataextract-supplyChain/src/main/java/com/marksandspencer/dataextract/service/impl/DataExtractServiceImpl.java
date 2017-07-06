package com.marksandspencer.dataextract.service.impl;

import com.marksandspencer.dataextract.domain.DataExtractStatus;
import com.marksandspencer.dataextract.service.AsyncExtractor;
import com.marksandspencer.dataextract.service.DataExtractService;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static com.marksandspencer.dataextract.domain.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.ExtractStatus.STARTED;

@Service
public class DataExtractServiceImpl implements DataExtractService {

    private final DataExtractStatusHelper statusHelper;

    private final AsyncExtractor asyncExtractor;

    @Autowired
    public DataExtractServiceImpl(
            final DataExtractStatusHelper statusHelper,
            final AsyncExtractor asyncExtractor) {
        this.statusHelper = statusHelper;
        this.asyncExtractor = asyncExtractor;
    }

    @Override
    public DataExtractStatus extractData() {

        DataExtractStatus dataExtractStatus = statusHelper.getDataExtractStatus();

        if (statusHelper.needNewExtract(dataExtractStatus)) {
            dataExtractStatus = startDataExtract();
        } else {
            if (statusHelper.isDataExtractionRunning(dataExtractStatus)) {
                //We dont set IN_PROGRESS status in the db but want to indicate it to the client
                //therefore translating the state in this case
                dataExtractStatus.setExtractStatus(IN_PROGRESS);
            }
        }

        return dataExtractStatus;
    }

    private DataExtractStatus startDataExtract() {
        final DataExtractStatus dataExtractStatus = statusHelper.setExtractionStatus(STARTED);

        asyncExtractor.startDataExtractAsync();

        return dataExtractStatus;
    }

}
