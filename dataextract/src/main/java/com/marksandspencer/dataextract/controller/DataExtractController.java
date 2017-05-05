package com.marksandspencer.dataextract.controller;

import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.configuration.Constant;
import com.marksandspencer.dataextract.service.DataExtractService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

/**
 * Created by b8569616_Sachin_Shetty on 04/05/2017.
 */
@RestController
public class DataExtractController {

    private final DataExtractService dataExtractService;
    private final CloudBlobService cloudBlobService;

    public DataExtractController(final DataExtractService dataExtractService,CloudBlobService cloudBlobService) {
        this.dataExtractService = dataExtractService;
        this.cloudBlobService = cloudBlobService;
    }

    @RequestMapping(value="/api/product/v1/extractdata", method= RequestMethod.GET)
    public ResponseEntity<String> extractData()  {
        String message = Constant.DATA_EXTRACTION_HAS_STARTED_MESSAGE;

        if (!dataExtractService.isDataExtractionRunning()) {
            if (dataExtractService.getLatestExtract()) {
                dataExtractService.extractData();
            }
            else {
                String sasUri = cloudBlobService.getSharedAccessSignatureUriWithPolicy();
                message = sasUri;
            }
        }
        else {
            message = Constant.DATA_EXTRACTION_NOT_COMPLETED_MESSAGE;
        }
        return new ResponseEntity<>(message, HttpStatus.CREATED);
    }
}
