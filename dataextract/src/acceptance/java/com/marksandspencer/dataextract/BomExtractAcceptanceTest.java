package com.marksandspencer.dataextract;


import com.marksandspencer.dataextract.configuration.CommonProcessingConfig;

import org.springframework.beans.factory.annotation.Autowired;




public class BomExtractAcceptanceTest extends AbstractProductBomExtractAcceptanceTest {

    private static final String EXTRACT_NAME = "bomproduct";

    private static final String DATA_EXTRACT_PATH = "/api/products/v1/dataextract/bom";

    @Autowired
    private CommonProcessingConfig processingConfig;

    @Override
    protected String getDataExtractPath() {
        return DATA_EXTRACT_PATH;
    }

    @Override
    protected String getExtractName() {
        return EXTRACT_NAME;
    }

    @Override
    protected String getRequestPath() {
        return DATA_EXTRACT_PATH;
    }


}
