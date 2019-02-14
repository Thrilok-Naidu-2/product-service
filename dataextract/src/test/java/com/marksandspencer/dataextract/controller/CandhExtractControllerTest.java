package com.marksandspencer.dataextract.controller;

import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.runners.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class CandhExtractControllerTest extends AbstractExtractControllerTest {

    private static final String CANDH_PRODUCTS_DATAEXTRACT_PATH = "/api/products/v1/dataextract/candh";

    @InjectMocks
    private ProductExtractController candhExtractController;

    @Override
    protected AbstractExtractController getController() {
        return candhExtractController;
    }

    @Override
    protected String getPath() {
        return CANDH_PRODUCTS_DATAEXTRACT_PATH;
    }
}
