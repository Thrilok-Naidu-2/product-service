package com.marksandspencer.dataextract;

import com.marksandspencer.dataextract.configuration.DataExtractBlobContext;
import com.marksandspencer.dataextract.configuration.ProcessingConfig;
import com.marksandspencer.dataextract.configuration.StatusEventExtractProcessingConfig;
import com.marksandspencer.dataextract.domain.ProductStatusEvent;
import com.marksandspencer.dataextract.helper.Constant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import java.util.Collection;

public class StatusEventExtractAcceptanceTest extends AbstractStatusEventExtractAcceptanceTest {

    private static final String DATA_EXTRACT_PATH = "/api/products/v1/dataextract/firstlive";

    @Autowired
    @Qualifier("statusEventExtractBlobContext")
    private DataExtractBlobContext blobContext;

    @Autowired
    @Qualifier("statusEventExtractZippedBlobContext")
    private DataExtractBlobContext zippedBlobContext;

    @Autowired
    private StatusEventExtractProcessingConfig processingConfig;

    @Override
    protected String getExtractName() {
        return Constant.EXTRACT_STATUS_RECORD_NAME;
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
    protected Collection<ProductStatusEvent> getExpectedProducts() {
        return allElementsOf(productStatusEvents);
    }
}
