package com.marksandspencer.extractor.handler.referencedata.validate;

import com.marksandspencer.extractor.domain.referencedata.delta.DeltaWithStats;
import com.marksandspencer.extractor.exception.ReferenceDataValidationException;
import com.marksandspencer.extractor.repository.referencedata.bulkupdate.ProductBulkUpdateCount;
import com.marksandspencer.extractor.repository.referencedata.bulkupdate.ProductPrimarySizesBulkUpdater;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.data.util.Pair;

import java.util.ArrayList;
import java.util.List;

import static com.marksandspencer.extractor.factory.ReferenceDataDeltaFactory.getDefaultSizeDelta;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
public class PrimarySizeChangeValidatorTest {

	private int productMaxChangePercentage = 10;

	private static final String MAX_PRODUCT_THRESHOLD_EXCEED_EXCEPTION_MESSAGE = "Reference data bulk update of product has exceeded the threshold percentage";

	@Mock
	private ProductPrimarySizesBulkUpdater productPrimarySizesBulkUpdater;

	@Mock
	private ProductBulkUpdateCount productBulkUpdateCount;

	private ReferenceDataChangeValidator primarySizeChangeValidator;

	private int maxChangePercentage = 20;

	@BeforeEach
	public void setUp() {
		primarySizeChangeValidator = new PrimarySizesChangeValidator(maxChangePercentage, productMaxChangePercentage, productPrimarySizesBulkUpdater, productBulkUpdateCount);
	}

	@Test
	public void shouldNotThrowExceptionWhenDeltaWithinMaxChangePercentage() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(40, 40, getDefaultSizeDelta());
		primarySizeChangeValidator.validate(deltaWithStats);
	}

	@Test
	public void shouldNotThrowExceptionWhenNoCurrentRefData() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(0, 10, getDefaultSizeDelta());
		primarySizeChangeValidator.validate(deltaWithStats);
	}

	@Test
	public void shouldThrowExceptionWhenDeltaExceedMaxChangePercentage() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(10, 5, getDefaultSizeDelta());
		ReferenceDataValidationException exception = assertThrows(ReferenceDataValidationException.class, () -> primarySizeChangeValidator.validate(deltaWithStats));
		assertEquals("Reference data delta has exceeded the threshold percentage", exception.getMessage());
	}

	@Test
	public void shouldThrowExceptionWhenNoDeltaStats() {
		ReferenceDataValidationException exception = assertThrows(ReferenceDataValidationException.class, () -> primarySizeChangeValidator.validate(null));
		assertEquals("No change in reference data to process", exception.getMessage());
	}

	@Test
	public void shouldThrowExceptionWhenNoDelta() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(10, 10, null);
		ReferenceDataValidationException exception = assertThrows(ReferenceDataValidationException.class, () -> primarySizeChangeValidator.validate(deltaWithStats));
		assertEquals("No change in reference data to process", exception.getMessage());
	}

	@Test
	public void shouldThrowExceptionWhenNoNewReferenceData() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(10, 10, null);
		ReferenceDataValidationException exception = assertThrows(ReferenceDataValidationException.class, () -> primarySizeChangeValidator.validate(deltaWithStats));
		assertEquals("No change in reference data to process", exception.getMessage());
	}

	@Test
	public void shouldThrowExceptionWhenProductChangeExceedsMaxProductChange() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(40, 40, getDefaultSizeDelta());
		when(productBulkUpdateCount.getTheCountInDB()).thenReturn(5L);
		when(productPrimarySizesBulkUpdater.createUpdateOperations(getDefaultSizeDelta())).thenReturn(createQuery());
		when(productBulkUpdateCount.calculateBulkUpdateCount(createQuery())).thenReturn(10L);
		ReferenceDataValidationException exception = assertThrows(ReferenceDataValidationException.class, () -> primarySizeChangeValidator.validate(deltaWithStats));
		assertEquals(MAX_PRODUCT_THRESHOLD_EXCEED_EXCEPTION_MESSAGE, exception.getMessage());
	}

	@Test
	public void shouldNotThrowExceptionWhenProductChangeIsLessThanMaxProductChange() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(50, 2, getDefaultSizeDelta());
		when(productBulkUpdateCount.getTheCountInDB()).thenReturn(50L);
		doReturn(createQuery()).when(productPrimarySizesBulkUpdater).createUpdateOperations(getDefaultSizeDelta());
		when(productBulkUpdateCount.calculateBulkUpdateCount(createQuery())).thenReturn(2L);
		assertDoesNotThrow(() -> primarySizeChangeValidator.validate(deltaWithStats), MAX_PRODUCT_THRESHOLD_EXCEED_EXCEPTION_MESSAGE);
	}

	@Test
	public void shouldNotTrowExceptionWhenProductCollectionIsEmpty() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(40, 40, getDefaultSizeDelta());
		when(productBulkUpdateCount.getTheCountInDB()).thenReturn(0L);
		assertDoesNotThrow(() -> primarySizeChangeValidator.validate(deltaWithStats), MAX_PRODUCT_THRESHOLD_EXCEED_EXCEPTION_MESSAGE);
	}

	@Test
	public void shouldNotThrowExceptionWhenProductChangeIsEqualToMaxProductChange() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(40, 40, getDefaultSizeDelta());
		when(productBulkUpdateCount.getTheCountInDB()).thenReturn(10L);
		when(productPrimarySizesBulkUpdater.createUpdateOperations(getDefaultSizeDelta())).thenReturn(createQuery());
		when(productBulkUpdateCount.calculateBulkUpdateCount(createQuery())).thenReturn(1L);
		assertDoesNotThrow(() -> primarySizeChangeValidator.validate(deltaWithStats), MAX_PRODUCT_THRESHOLD_EXCEED_EXCEPTION_MESSAGE);

	}

	private List<Pair<Query, Update>> createQuery() {
		List<Pair<Query, Update>> list = new ArrayList<>();
		list.add(createSizeSettingOperation());
		return list;
	}

	private Pair<Query, Update> createSizeSettingOperation() {
		Criteria criteria = new Criteria("sizeRangePath").is("SMALL").and("sizeIndexPath").is("01");
		Query query = new Query().addCriteria(criteria);
		return Pair.of(query, new Update());
	}
}