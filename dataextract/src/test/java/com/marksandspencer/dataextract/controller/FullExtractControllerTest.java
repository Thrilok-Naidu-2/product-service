package com.marksandspencer.dataextract.controller;

import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.runners.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class FullExtractControllerTest extends AbstractExtractControllerTest {

    private static final String ALL_PRODUCTS_DATAEXTRACT_PATH = "/api/products/v1/dataextract";

    @InjectMocks
    private ProductExtractController fullExtractController;

    @Override
    protected AbstractExtractController getController() {
        return fullExtractController;
    }

    @Override
    protected String getPath() {
        return ALL_PRODUCTS_DATAEXTRACT_PATH;
    }
}
