package com.marksandspencer.dataextract.controller;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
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
