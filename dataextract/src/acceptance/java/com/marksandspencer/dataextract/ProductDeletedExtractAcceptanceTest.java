package com.marksandspencer.dataextract;

import com.marksandspencer.dataextract.configuration.CommonProcessingConfig;

import com.marksandspencer.dataextract.configuration.ProcessingConfig;
import org.springframework.beans.factory.annotation.Autowired;


public class ProductDeletedExtractAcceptanceTest extends AbstractProductDeletedExtractAcceptanceTest {

    private static final String EXTRACT_NAME = "deletedproducts";

    private static final String DATA_EXTRACT_PATH = "/api/products/v1/dataextract/deletedProducts";

    @Autowired
    private CommonProcessingConfig processingConfig;

    @Override
    protected String getExtractName() {
        return EXTRACT_NAME;
    }

    @Override
    protected String getRequestPath() {
        return DATA_EXTRACT_PATH;
    }

    @Override
    protected ProcessingConfig getProcessingConfig() {
        return null;
    }

}
