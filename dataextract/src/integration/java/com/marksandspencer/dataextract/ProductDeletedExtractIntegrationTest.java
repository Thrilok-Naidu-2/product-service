package com.marksandspencer.dataextract;


public class ProductDeletedExtractIntegrationTest extends AbstractProductDeletedExtractIntegrationTest {

    private static final String EXTRACT_NAME = "deletedproducts";

    private static final String DATA_EXTRACT_PATH = "/api/products/v1/dataextract/deletedProducts";

    protected static final String EXPECTED_JSON = "product_deleted_extract.json";

    @Override
    protected String getExtractName() {
        return EXTRACT_NAME;
    }

    @Override
    protected String getRequestPath() {
        return DATA_EXTRACT_PATH;
    }

    @Override
    protected String getExpectedJsonPath() {
        return EXPECTED_JSON;
    }


}
