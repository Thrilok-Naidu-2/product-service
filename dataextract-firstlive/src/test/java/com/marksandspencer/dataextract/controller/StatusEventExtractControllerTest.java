package com.marksandspencer.dataextract.controller;

import com.marksandspencer.dataextract.testutils.TestConstant;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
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
