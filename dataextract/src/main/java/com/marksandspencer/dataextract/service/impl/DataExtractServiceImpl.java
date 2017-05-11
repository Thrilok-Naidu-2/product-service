package com.marksandspencer.dataextract.service.impl;

import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.configuration.Constant;
import com.marksandspencer.dataextract.domain.DataExtractStatus;
import com.marksandspencer.dataextract.domain.Product;
import com.marksandspencer.dataextract.exception.NoExtractCreatedException;
import com.marksandspencer.dataextract.helper.CsvExtractUtility;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.ProductRepository;
import com.marksandspencer.dataextract.service.DataExtractService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.concurrent.Future;

/**
 * Created by b8569616_Sachin_Shetty on 04/05/2017.
 */
@Service
public class DataExtractServiceImpl implements DataExtractService {

    private ProductRepository productRepository;

    private DataExtractStatusRepository dataExtractStatusRepository;

    @Value("${blob.extractInterval}")
    private int extractInterval;

    private CloudBlobService cloudBlobService;

    public DataExtractServiceImpl(final ProductRepository productRepository, final DataExtractStatusRepository dataExtractStatusRepository,
                                  final CloudBlobService cloudBlobService) {
        this.productRepository = productRepository;
        this.dataExtractStatusRepository = dataExtractStatusRepository;
        this.cloudBlobService = cloudBlobService;
    }


    public List<Product> getProductListing() {
        final List<Product> productList = productRepository.findAll();
        return productList;
    }

    @Async
    public Future<String> extractData() {
        try {
            setExtractionStatus(Constant.STARTED);
            final List<Product> productList = getProductListing();
            final String csvExtractName = CsvExtractUtility.createCsv(productList);
            setExtractionStatus(Constant.COMPLETED);
            cloudBlobService.uploadDataExtract(csvExtractName);

        } catch (IOException e) {
            throw new NoExtractCreatedException(e.getMessage());
        }
        return new AsyncResult<>("");
    }

    public boolean isDataExtractionRunning() {
        final DataExtractStatus dataExtractStatus = getDataExtractStatus();
        if (dataExtractStatus != null && dataExtractStatus.getExtractStatus().equalsIgnoreCase(Constant.STARTED)) {
            return true;
        } else {
            return false;
        }
    }

    private DataExtractStatus getDataExtractStatus() {
        return dataExtractStatusRepository.findByExtractName(Constant.EXTRACT_NAME);
    }


    private void setExtractionStatus(final String status) {
        if (status.equalsIgnoreCase(Constant.STARTED)) {
            DataExtractStatus dataExtractStatus = getDataExtractStatus();
            if (dataExtractStatus != null) {
                dataExtractStatus.setExtractStatus(status);
                dataExtractStatus.setExtractTime(Instant.now());
                dataExtractStatusRepository.save(dataExtractStatus);
            } else {
                dataExtractStatus = new DataExtractStatus(Constant.EXTRACT_NAME, Instant.now(), status);
                dataExtractStatusRepository.save(dataExtractStatus);
            }
        } else if (status.equalsIgnoreCase(Constant.COMPLETED)) {
            final DataExtractStatus extractStatus = getDataExtractStatus();
            extractStatus.setExtractStatus(status);
            extractStatus.setExtractTime(Instant.now());
            dataExtractStatusRepository.save(extractStatus);
        }
    }

    public boolean getLatestExtract() {
        boolean status = true;
        final DataExtractStatus dataExtractStatus = getDataExtractStatus();
        if (dataExtractStatus != null) {
            final Instant lastExtractDateTime = dataExtractStatus.getExtractTime();
            final Instant currentDate = Instant.now();

            if (ChronoUnit.HOURS.between(lastExtractDateTime, currentDate) < 8) {
                status = false;
            }
        }
        return status;
    }
}
