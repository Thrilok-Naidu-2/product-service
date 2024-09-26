package com.marksandspencer.extractor.handler.referencedata.validate;

import com.marksandspencer.extractor.domain.referencedata.delta.DeltaWithStats;
import com.marksandspencer.extractor.exception.ReferenceDataValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
public class FlexibleAttributesChangeValidatorTest {

    private ReferenceDataChangeValidator flexibleAttributesChangeValidator = new FlexibleAttributesChangeValidator();

    @Test
    public void shouldNotThrowExceptionWhenNoDelta() {
        DeltaWithStats deltaWithStats = new DeltaWithStats<>(10, 10, null);
        flexibleAttributesChangeValidator.validate(deltaWithStats);
    }

    @Test
    public void shouldThrowExceptionWhenNoDeltaStats() {
        ReferenceDataValidationException exception = assertThrows(ReferenceDataValidationException.class, () -> flexibleAttributesChangeValidator.validate(null));
        assertEquals("No reference data to process", exception.getMessage());
    }

    @Test
    public void shouldThrowExceptionWhenNoNewReferenceData() {
        DeltaWithStats deltaWithStats = new DeltaWithStats<>(10, 0, null);
        ReferenceDataValidationException exception = assertThrows(ReferenceDataValidationException.class, () -> flexibleAttributesChangeValidator.validate(deltaWithStats));
        assertEquals("No reference data to process", exception.getMessage());
    }
}