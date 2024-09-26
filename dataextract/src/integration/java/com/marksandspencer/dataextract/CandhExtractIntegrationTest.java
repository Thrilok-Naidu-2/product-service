package com.marksandspencer.dataextract;


import com.fasterxml.jackson.databind.JsonNode;
import com.marksandspencer.dataextract.domain.Product;

import java.util.Collection;

import static com.marksandspencer.utils.files.FileUtils.getJsonFromFile;

public class CandhExtractIntegrationTest extends AbstractProductExtractIntegrationTest {

    private static final String EXTRACT_NAME = "candhproduct";

    private static final String DATA_EXTRACT_PATH = "/api/products/v1/dataextract/candh";

    @Override
    protected String getExtractName() {
        return EXTRACT_NAME;
    }

    @Override
    protected String getRequestPath() {
        return DATA_EXTRACT_PATH;
    }

    @Override
    protected JsonNode getExpectedExtractContent() {
        return getJsonFromFile("candh_product_extract.json");
    }

    @Override
    protected Collection<Product> getExpectedProducts() {
        return allElementsOf(candhProducts, outletProducts);
    }

}
