package com.marksandspencer.dataextract;

import com.marksandspencer.dataextract.configuration.BomExtractConfig;
import com.marksandspencer.dataextract.configuration.BomExtractProcessingConfig;
import com.marksandspencer.dataextract.configuration.CandhExtractConfig;
import com.marksandspencer.dataextract.configuration.CandhExtractProcessingConfig;
import com.marksandspencer.dataextract.configuration.DataExtractBlobContext;
import com.marksandspencer.dataextract.configuration.ProcessingConfig;
import com.marksandspencer.dataextract.domain.Product;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.parsing.Parser;
import io.restassured.response.ValidatableResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import java.io.IOException;
import java.util.Collection;

import static io.restassured.RestAssured.when;
import static java.util.Arrays.asList;
import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;

public class BomExtractAcceptanceTest extends AbstractProductBomExtractAcceptanceTest {

    private static final String EXTRACT_NAME = BomExtractConfig.EXTRACT_STATUS_RECORD_NAME;

    private static final String DATA_EXTRACT_PATH = "/api/products/v1/dataextract/bom";

    @Autowired
    @Qualifier("bomExtractBlobContext")
    private DataExtractBlobContext blobContext;

    @Autowired
    @Qualifier("bomExtractZippedBlobContext")
    private DataExtractBlobContext zippedBlobContext;

    @Autowired
    private BomExtractProcessingConfig processingConfig;

    @Override
    protected String getExtractName() {
        return EXTRACT_NAME;
    }

    @Override
    protected String getRequestPath() {
        return DATA_EXTRACT_PATH;
    }

    @Override
    protected DataExtractBlobContext getBlobContext() {
        return blobContext;
    }

    @Override
    protected DataExtractBlobContext getZippedBlobContext() {
        return zippedBlobContext;
    }

    @Override
    protected ProcessingConfig getProcessingConfig() {
        return processingConfig;
    }

}
