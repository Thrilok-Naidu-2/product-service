package com.marksandspencer.dataextract;



import com.marksandspencer.dataextract.configuration.CommonProcessingConfig;
import com.marksandspencer.dataextract.configuration.ProcessingConfig;
import com.marksandspencer.dataextract.domain.Product;
import org.springframework.beans.factory.annotation.Autowired;


import java.util.Collection;

public class CandhExtractAcceptanceTest extends AbstractProductExtractAcceptanceTest {

    private static final String EXTRACT_NAME = "candhproduct";

    private static final String DATA_EXTRACT_PATH = "/api/products/v1/dataextract/candh";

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
    protected Collection<Product> getExpectedProducts() {
        return allElementsOf(candhProducts, outletProducts);
    }

}
