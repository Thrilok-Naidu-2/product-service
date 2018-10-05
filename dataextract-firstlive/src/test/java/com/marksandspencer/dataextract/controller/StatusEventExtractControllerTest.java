package com.marksandspencer.dataextract.controller;

import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.runners.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class StatusEventExtractControllerTest extends AbstractExtractControllerTest {

    private static final String STATUS_EVENT_DATAEXTRACT_PATH = "/api/products/v1/dataextract/status/05";

    @InjectMocks
    private StatusEventExtractController statusEventExtractController;

    @Override
    protected AbstractExtractController getController() {
        return statusEventExtractController;
    }

    @Override
    protected String getPath() {
        return STATUS_EVENT_DATAEXTRACT_PATH;
    }
}
