package com.marksandspencer.dataextract.controller;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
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
