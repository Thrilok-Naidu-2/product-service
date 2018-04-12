package com.marksandspencer.dataextract;

import com.marksandspencer.dataextract.configuration.CandhExtractConfig;
import com.marksandspencer.dataextract.configuration.CandhExtractProcessingConfig;
import com.marksandspencer.dataextract.configuration.DataExtractBlobContext;
import com.marksandspencer.dataextract.configuration.ProcessingConfig;
import com.marksandspencer.dataextract.domain.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import java.util.Collection;

public class CandhExtractAcceptanceTest extends AbstractProductExtractAcceptanceTest {

    private static final String EXTRACT_NAME = CandhExtractConfig.EXTRACT_STATUS_RECORD_NAME;

    private static final String DATA_EXTRACT_PATH = "/api/products/v1/dataextract/candh";

    @Autowired
    @Qualifier("candhExtractBlobContext")
    private DataExtractBlobContext blobContext;

    @Autowired
    @Qualifier("candhExtractZippedBlobContext")
    private DataExtractBlobContext zippedBlobContext;

    @Autowired
    private CandhExtractProcessingConfig processingConfig;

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
        return allElementsOf(candhProducts, outletProducts);
    }

}
