package com.marksandspencer.dataextract.controller;

import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.runners.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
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
