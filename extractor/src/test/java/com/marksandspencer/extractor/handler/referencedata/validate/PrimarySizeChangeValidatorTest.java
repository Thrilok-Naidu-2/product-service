package com.marksandspencer.extractor.handler.referencedata.validate;

import com.marksandspencer.extractor.domain.referencedata.delta.DeltaWithStats;
import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import com.marksandspencer.extractor.exception.ReferenceDataProcessingException;
import org.junit.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
public class PrimarySizeChangeValidatorTest {

	private int primarySizeDeltaMaxChangePercentage = 5;

	private ReferenceDataChangeValidator primarySizeChangeValidator = new PrimarySizesChangeValidator(primarySizeDeltaMaxChangePercentage);

	@Test
	public void shouldThrowExceptionWhenDeltaExceedMaxChangePercentage() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(10, 15, 20, new SizesDelta());
		ReferenceDataProcessingException exception = assertThrows(ReferenceDataProcessingException.class, () -> primarySizeChangeValidator.validate(deltaWithStats));
		assertEquals("Reference data delta has exceeded the threshold percentage", exception.getMessage());
	}

	@Test
	public void shouldNotThrowExceptionWhenDeltaWithinMaxChangePercentage() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(10, 10, 4, new SizesDelta());
		primarySizeChangeValidator.validate(deltaWithStats);
	}
}