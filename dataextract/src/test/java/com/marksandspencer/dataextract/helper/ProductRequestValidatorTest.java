package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
public class ProductRequestValidatorTest {

    private ProductRequestValidator productRequestValidator;

    private static final String INVALID_DATETIME = "2019-08-04";

    private static final String VALID_DATETIME = "2019-08-04T12:00:00Z";


    @BeforeEach
    public void setup() {
        productRequestValidator = new ProductRequestValidator();
    }

    @Test
    public void shouldThrowExceptionForInvalidDateFormat() {
        assertThrows(ValidationException.class, () -> productRequestValidator.validateDate(INVALID_DATETIME));
    }

    @Test
    public void shouldThrowExceptionForFutureDateFormat() {
        String futureDate = DateTimeFormatter.ISO_INSTANT.format(Instant.now().plus(1, ChronoUnit.DAYS).truncatedTo(ChronoUnit.MILLIS));

        assertThrows(ValidationException.class,
                () -> productRequestValidator.validateDate(futureDate));
    }

    @Test
    public void shouldValidateSuccessfully() {
        productRequestValidator.validateDate(VALID_DATETIME);
    }

}