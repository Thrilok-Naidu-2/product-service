package com.marksandspencer.dataextract.controller;

import com.marksandspencer.dataextract.testutils.TestConstant;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.runners.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class StatusEventExtractControllerTest extends AbstractExtractControllerTest {

    @InjectMocks
    private StatusEventExtractController statusEventExtractController;

    @Override
    protected AbstractExtractController getController() {
        return statusEventExtractController;
    }

    @Override
    protected String getPath() {
        return TestConstant.DATAEXTRACT_FIRSTLIVE_URL;
    }
}
