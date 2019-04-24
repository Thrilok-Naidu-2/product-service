package com.marksandspencer.dataextract.controller;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class FoodsExtractControllerTest extends AbstractExtractControllerTest {

    private static final String FOOD_PRODUCTS_DATAEXTRACT_PATH = "/api/products/v1/dataextract/foods";

    @InjectMocks
    private ProductExtractController foodsExtractController;

    @Override
    protected AbstractExtractController getController() {
        return foodsExtractController;
    }

    @Override
    protected String getPath() {
        return FOOD_PRODUCTS_DATAEXTRACT_PATH;
    }
}
