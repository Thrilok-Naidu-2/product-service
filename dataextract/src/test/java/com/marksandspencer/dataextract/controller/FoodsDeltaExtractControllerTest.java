package com.marksandspencer.dataextract.controller;

import com.marksandspencer.dataextract.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpStatus;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class FoodsDeltaExtractControllerTest extends AbstractExtractControllerTest {

    private static final String FOOD_DELTA_PRODUCTS_DATAEXTRACT_PATH = "/api/products/v1/dataextract/foods/delta";

    private static final String VALID_PARAM = "?updatedSince=2019-08-04T12:00:00.00Z&applicationName=test";

    @InjectMocks
    private ProductExtractController foodsDeltaExtractController;

    @Override
    protected AbstractExtractController getController() {
        return foodsDeltaExtractController;
    }

    @Override
    protected String getPath() {
        return FOOD_DELTA_PRODUCTS_DATAEXTRACT_PATH + VALID_PARAM;
    }

    @Test
    public void shouldReturnBadRequestForInvalidDateTime() throws Exception {

        doThrow(ValidationException.class).when(productRequestValidator).validateDate(anyString());
        mockMvc
                .perform(get(FOOD_DELTA_PRODUCTS_DATAEXTRACT_PATH).param("updatedSince", "2019-08-04").param("applicationName", "test"))
                .andExpect(status().is(HttpStatus.BAD_REQUEST.value()));

    }

    @Test
    public void shouldReturnBadRequestForApplicationNameMissing() throws Exception {

        doThrow(ValidationException.class).when(productRequestValidator).validateDate(anyString());
        mockMvc
                .perform(get(FOOD_DELTA_PRODUCTS_DATAEXTRACT_PATH).param("updatedSince", "2019-08-04T12:00:00.00Z"))
                .andExpect(status().is(HttpStatus.BAD_REQUEST.value()));

    }

    @Test
    public void shouldReturnStatusOkForApplicationNamePresent() throws Exception {

        doThrow(ValidationException.class).when(productRequestValidator).validateDate(anyString());
        mockMvc
                .perform(get(FOOD_DELTA_PRODUCTS_DATAEXTRACT_PATH).param("updatedSince", "2019-08-04T12:00:00.00Z").param("applicationName", "test"))
                .andExpect(status().is(HttpStatus.OK.value()));

    }




}
