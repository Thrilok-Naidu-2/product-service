package com.marksandspencer.dataextract.controller;

import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.exception.NoExtractCreatedException;
import com.marksandspencer.dataextract.service.DataExtractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;

@RestController
@RequestMapping(value = "/api/products/v1")
public class StatusEventExtractController extends AbstractExtractController {

    public static final String[] VALID_STATUSES = new String[] {"01", "02", "03", "04", "05", "06", "07", "08", "ND"};

    public boolean isValidStatus(final String status) {
        return Arrays.asList(VALID_STATUSES).contains(status);
    }

    @Autowired
    public StatusEventExtractController(
            @Qualifier("statusEventExtractDataExtractService") DataExtractService dataExtractService,
            @Qualifier("statusEventExtractResponseBuilder") ResponseBuilder responseBuilder) {
        super(dataExtractService, responseBuilder);
    }

    @RequestMapping(value = "/dataextract/status/{status}", method = RequestMethod.GET)
    public ResponseEntity<DataExtractResponse> getDataExtract(@PathVariable final String status) {
        if (!isValidStatus(status)) {
            throw new NoExtractCreatedException("Invalid Product Status provided.");
        }
        return super.getDataExtract(status);
    }

}
