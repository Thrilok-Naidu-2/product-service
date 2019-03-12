package com.marksandspencer.dataextract;



public class BomExtractIntegrationTest extends AbstractProductBomExtractIntegrationTest {

    private static final String EXTRACT_NAME = "bomproduct";

    private static final String DATA_EXTRACT_PATH = "/api/products/v1/dataextract/bom";

    protected static final String EXPECTED_JSON = "bom_product_extract.json";

    @Override
    protected String getDataExtractPath() {
        return DATA_EXTRACT_PATH;
    }

    @Override
    protected String getExpectedJsonPath() {
        return EXPECTED_JSON;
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
