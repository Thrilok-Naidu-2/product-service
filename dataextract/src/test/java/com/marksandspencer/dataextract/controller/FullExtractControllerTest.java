package com.marksandspencer.dataextract.controller;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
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
