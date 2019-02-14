package com.marksandspencer.dataextract.controller;

import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.runners.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class BomExtractControllerTest extends AbstractExtractControllerTest {

    private static final String BOM_PRODUCTS_DATAEXTRACT_PATH = "/api/products/v1/dataextract/bom";

    @InjectMocks
    private ProductExtractController bomExtractController;

    @Override
    protected AbstractExtractController getController() {
        return bomExtractController;
    }

    @Override
    protected String getPath() {
        return BOM_PRODUCTS_DATAEXTRACT_PATH;
    }
}
