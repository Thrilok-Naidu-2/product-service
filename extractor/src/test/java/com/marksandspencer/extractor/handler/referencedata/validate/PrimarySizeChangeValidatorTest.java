package com.marksandspencer.extractor.handler.referencedata.validate;

import com.marksandspencer.extractor.domain.referencedata.delta.DeltaWithStats;
import com.marksandspencer.extractor.exception.ReferenceDataProcessingException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static com.marksandspencer.extractor.factory.ReferenceDataDeltaFactory.getDefaultSizeDelta;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
public class PrimarySizeChangeValidatorTest {

	private int primarySizeDeltaMaxChangePercentage = 20;

	private ReferenceDataChangeValidator primarySizeChangeValidator = new PrimarySizesChangeValidator(primarySizeDeltaMaxChangePercentage);

	@Test
	public void shouldThrowExceptionWhenDeltaExceedMaxChangePercentage() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(10, 5, getDefaultSizeDelta());
		ReferenceDataProcessingException exception = assertThrows(ReferenceDataProcessingException.class, () -> primarySizeChangeValidator.validate(deltaWithStats));
		assertEquals("Reference data delta has exceeded the threshold percentage", exception.getMessage());
	}

	@Test
	public void shouldNotThrowExceptionWhenDeltaWithinMaxChangePercentage() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(40, 40, getDefaultSizeDelta());
		primarySizeChangeValidator.validate(deltaWithStats);
	}

	@Test
	public void shouldNotThrowExceptionWhenNoDeltaStats() {
		primarySizeChangeValidator.validate(null);
	}

	@Test
	public void shouldNotThrowExceptionWhenNoDelta() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(10, 10, null);
		primarySizeChangeValidator.validate(deltaWithStats);
	}

	@Test
	public void shouldNotThrowExceptionWhenNoCurrentRefData() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(0, 10, getDefaultSizeDelta());
		primarySizeChangeValidator.validate(deltaWithStats);
	}
}