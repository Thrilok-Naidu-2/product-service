package com.marksandspencer.dataextract.controller;

import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.domain.response.MessageResponse;
import com.marksandspencer.dataextract.helper.StatusEventRequestValidator;
import com.marksandspencer.dataextract.service.DataExtractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping(value = "/api/products/v1")
public class StatusEventExtractController extends AbstractExtractController {

    @Autowired
    public StatusEventExtractController(
            @Qualifier("statusEventExtractDataExtractService") DataExtractService dataExtractService,
            @Qualifier("statusEventExtractResponseBuilder") ResponseBuilder responseBuilder) {
        super(dataExtractService, responseBuilder);
    }

    @RequestMapping(value = "/dataextract/status/{status}", method = RequestMethod.GET)
    public ResponseEntity<DataExtractResponse> getDataExtract(@PathVariable final String status, final HttpServletRequest request) {
        if (!StatusEventRequestValidator.isValidProductStatus(status)) {
            return new ResponseEntity(new MessageResponse("Invalid Product Status provided."), HttpStatus.BAD_REQUEST);
        }
        return super.getDataExtract(status, request);
    }

}
