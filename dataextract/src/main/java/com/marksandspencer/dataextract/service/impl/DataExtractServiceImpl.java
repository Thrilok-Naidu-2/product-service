package com.marksandspencer.dataextract.service.impl;

import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.configuration.Constant;
import com.marksandspencer.dataextract.domain.DataExtractStatus;
import com.marksandspencer.dataextract.domain.Product;
import com.marksandspencer.dataextract.exception.NoExtractCreatedException;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.ProductRepository;
import com.marksandspencer.dataextract.service.CsvExtractCreationService;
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
public class DataExtractServiceImpl implements DataExtractService{

    private ProductRepository productRepository;
    private DataExtractStatusRepository dataExtractStatusRepository;
    private CsvExtractCreationService csvExtractCreationService;

    @Value("${blob.extractInterval}")
    private int extractInterval;

    private CloudBlobService cloudBlobService;

    public DataExtractServiceImpl(ProductRepository productRepository, DataExtractStatusRepository dataExtractStatusRepository,
                                  CsvExtractCreationService csvExtractCreationService,CloudBlobService cloudBlobService){
        this.productRepository = productRepository;
        this.dataExtractStatusRepository = dataExtractStatusRepository;
        this.csvExtractCreationService = csvExtractCreationService;
        this.cloudBlobService = cloudBlobService;
    }


    public List<Product> getProductListing() {
        List<Product> productList = productRepository.findAll();
        return productList;
    }

    @Async
    public Future<String> extractData() {
        try {
            setExtractionStatus(Constant.STARTED);
            List<Product> location = getProductListing();
            String csvExtractName = csvExtractCreationService.createCsv(location);
            setExtractionStatus(Constant.COMPLETED);
            cloudBlobService.uploadDataExtract(csvExtractName);

        } catch (IOException e) {
            throw new NoExtractCreatedException(e.getMessage());
        }
        return new AsyncResult<>("");
    }

    public boolean isDataExtractionRunning(){
        DataExtractStatus dataExtractStatus = getDataExtractStatus();
        if (dataExtractStatus != null && dataExtractStatus.getExtractStatus().equalsIgnoreCase("started")) {
            return true;
        }
        else {
            return false;
        }
    }

    private DataExtractStatus getDataExtractStatus(){
        return dataExtractStatusRepository.findByExtractName(Constant.EXTRACT_NAME);
    }


    private void setExtractionStatus(String status){
        if (status.equalsIgnoreCase(Constant.STARTED)) {
            DataExtractStatus dataExtractStatus = getDataExtractStatus();
            if (dataExtractStatus != null) {
                dataExtractStatus.setExtractStatus(status);
                dataExtractStatus.setExtractTime(Instant.now());
                dataExtractStatusRepository.save(dataExtractStatus);
            }
            else {
                dataExtractStatus = new DataExtractStatus(Constant.EXTRACT_NAME, Instant.now(), status);
                dataExtractStatusRepository.save(dataExtractStatus);
            }
        }
        else if (status.equalsIgnoreCase(Constant.COMPLETED)) {
            DataExtractStatus extractStatus = getDataExtractStatus();
            extractStatus.setExtractStatus(status);
            extractStatus.setExtractTime(Instant.now());
            dataExtractStatusRepository.save(extractStatus);
        }
    }

    public boolean getLatestExtract() {
        boolean status = true;
        DataExtractStatus dataExtractStatus = getDataExtractStatus();
        if (dataExtractStatus != null) {
            Instant lastExtractDateTime = dataExtractStatus.getExtractTime();
            Instant currentDate = Instant.now();

            if (ChronoUnit.HOURS.between(lastExtractDateTime, currentDate) < extractInterval)
                status = false;
        }
        return status;
    }
}
