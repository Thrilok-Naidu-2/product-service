package com.marksandspencer.extractor.handler.referencedata.validate;

import com.marksandspencer.extractor.domain.referencedata.delta.ColoursDelta;
import com.marksandspencer.extractor.domain.referencedata.delta.DeltaWithStats;
import com.marksandspencer.extractor.exception.ReferenceDataValidationException;
import com.marksandspencer.extractor.repository.referencedata.bulkupdate.ProductBulkUpdateCount;
import com.marksandspencer.extractor.repository.referencedata.bulkupdate.ProductColoursBulkUpdater;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.data.util.Pair;

import java.util.List;

import static com.marksandspencer.extractor.factory.ReferenceDataDeltaFactory.getDefaultColourDelta;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
public class ColoursChangeValidatorTest {

	private static final int MAX_CHANGE_PERCENTAGE = 20;

	private static final int PRODUCT_MAX_CHANGE_PERCENTAGE = 5;

	private static final String MAX_PRODUCT_THRESHOLD_EXCEED_EXCEPTION_MESSAGE = "Reference data bulk update of product has exceeded the threshold percentage";

	private static final ColoursDelta DEFAULT_COLOURS_DELTA = getDefaultColourDelta();

	@Mock
	private ProductColoursBulkUpdater productColoursBulkUpdater;

	@Mock
	private ProductBulkUpdateCount productBulkUpdateCount;

	@Mock
	private List<Pair<Query, Update>> updateQuery;

	private ReferenceDataChangeValidator coloursChangeValidator;

	@BeforeEach
	public void setup() {
		coloursChangeValidator = new ColoursChangeValidator(MAX_CHANGE_PERCENTAGE, PRODUCT_MAX_CHANGE_PERCENTAGE, productColoursBulkUpdater, productBulkUpdateCount);
	}

	@Test
	public void shouldNotThrowExceptionWhenDeltaWithinMaxChangePercentage() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(20, 20, DEFAULT_COLOURS_DELTA);
		coloursChangeValidator.validate(deltaWithStats);
	}

	@Test
	public void shouldNotThrowExceptionWhenNoCurrentRefData() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(0, 10, DEFAULT_COLOURS_DELTA);
		coloursChangeValidator.validate(deltaWithStats);
	}

	@Test
	public void shouldThrowExceptionWhenDeltaExceedMaxChangePercentage() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(3, 4, DEFAULT_COLOURS_DELTA);
		ReferenceDataValidationException exception = assertThrows(ReferenceDataValidationException.class, () -> coloursChangeValidator.validate(deltaWithStats));
		assertEquals("Reference data delta has exceeded the threshold percentage", exception.getMessage());
	}

	@Test
	public void shouldThrowExceptionWhenNoDeltaStats() {
		ReferenceDataValidationException exception = assertThrows(ReferenceDataValidationException.class, () -> coloursChangeValidator.validate(null));
		assertEquals("No change in reference data to process", exception.getMessage());
	}

	@Test
	public void shouldThrowExceptionWhenNoDelta() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(10, 10, null);
		ReferenceDataValidationException exception = assertThrows(ReferenceDataValidationException.class, () -> coloursChangeValidator.validate(deltaWithStats));
		assertEquals("No change in reference data to process", exception.getMessage());
	}

	@Test
	public void shouldThrowExceptionWhenNoNewReferenceData() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(10, 0, null);
		ReferenceDataValidationException exception = assertThrows(ReferenceDataValidationException.class, () -> coloursChangeValidator.validate(deltaWithStats));
		assertEquals("No change in reference data to process", exception.getMessage());
	}

	@Test
	public void shouldThrowExceptionWhenProductChangeExceedsMaxProductChange() {
		coloursChangeValidator.setMaxProductChangePercentage(PRODUCT_MAX_CHANGE_PERCENTAGE - 1);
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(40, 40, DEFAULT_COLOURS_DELTA);
		when(productBulkUpdateCount.getTheCountInDB()).thenReturn(100L);
		when(productColoursBulkUpdater.createUpdateOperations(getDefaultColourDelta())).thenReturn(updateQuery);
		when(productBulkUpdateCount.calculateBulkUpdateCount(updateQuery)).thenReturn(5L);
		ReferenceDataValidationException exception = assertThrows(ReferenceDataValidationException.class, () -> coloursChangeValidator.validate(deltaWithStats), "Reference data bulk update of product has exceeded the threshold percentage");
		assertEquals(MAX_PRODUCT_THRESHOLD_EXCEED_EXCEPTION_MESSAGE, exception.getMessage());
	}

	@Test
	public void shouldNotThrowExceptionWhenProductChangeIsEqualToMaxProductChange() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(40, 40, DEFAULT_COLOURS_DELTA);
		when(productBulkUpdateCount.getTheCountInDB()).thenReturn(100L);
		when(productColoursBulkUpdater.createUpdateOperations(getDefaultColourDelta())).thenReturn(updateQuery);
		when(productBulkUpdateCount.calculateBulkUpdateCount(updateQuery)).thenReturn(5L);
		coloursChangeValidator.validate(deltaWithStats);
	}

	@Test
	public void shouldNotThrowExceptionWhenProductChangeIsLessThanMaxProductChange() {
		coloursChangeValidator.setMaxProductChangePercentage(PRODUCT_MAX_CHANGE_PERCENTAGE + 1);
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(40, 40, DEFAULT_COLOURS_DELTA);
		when(productBulkUpdateCount.getTheCountInDB()).thenReturn(100L);
		when(productColoursBulkUpdater.createUpdateOperations(getDefaultColourDelta())).thenReturn(updateQuery);
		when(productBulkUpdateCount.calculateBulkUpdateCount(updateQuery)).thenReturn(5L);
		coloursChangeValidator.validate(deltaWithStats);
	}

	@Test
	public void shouldNotThrowExceptionWhenProductCollectionIsEmpty() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(40, 40, DEFAULT_COLOURS_DELTA);
		when(productBulkUpdateCount.getTheCountInDB()).thenReturn(0L);
		coloursChangeValidator.validate(deltaWithStats);
	}

}