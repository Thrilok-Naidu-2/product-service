package com.marksandspencer.dataextract;

import com.marksandspencer.dataextract.configuration.DataExtractBlobContext;
import com.marksandspencer.dataextract.configuration.FullExtractConfig;
import com.marksandspencer.dataextract.configuration.FullExtractProcessingConfig;
import com.marksandspencer.dataextract.configuration.ProcessingConfig;
import com.marksandspencer.dataextract.domain.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import java.util.Collection;

public class FullExtractAcceptanceTest extends AbstractProductExtractAcceptanceTest {

    private static final String EXTRACT_NAME = FullExtractConfig.EXTRACT_STATUS_RECORD_NAME;

    private static final String DATA_EXTRACT_PATH = "/api/products/v1/dataextract";

    @Autowired
    @Qualifier("fullExtractBlobContext")
    private DataExtractBlobContext blobContext;

    @Autowired
    @Qualifier("fullExtractZippedBlobContext")
    private DataExtractBlobContext zippedBlobContext;

    @Autowired
    private FullExtractProcessingConfig processingConfig;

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

    @Override
    protected Collection<Product> getExpectedProducts() {
        return allElementsOf(foodProducts, candhProducts, outletProducts);
    }
}
