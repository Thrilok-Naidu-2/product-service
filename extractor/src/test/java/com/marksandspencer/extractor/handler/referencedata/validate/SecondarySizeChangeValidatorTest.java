package com.marksandspencer.extractor.handler.referencedata.validate;

import com.marksandspencer.extractor.domain.referencedata.delta.DeltaWithStats;
import com.marksandspencer.extractor.exception.ReferenceDataProcessingException;
import com.marksandspencer.extractor.repository.referencedata.bulkupdate.ProductBulkUpdateCount;
import com.marksandspencer.extractor.repository.referencedata.bulkupdate.ProductSecondarySizesBulkUpdater;
import org.junit.jupiter.api.BeforeAll;
import com.marksandspencer.extractor.exception.ReferenceDataValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.MongoTemplate;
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
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class SecondarySizeChangeValidatorTest {

	private int productMaxChangePercentage = 10;

	private int maxChangePercentage = 20;

	@Mock
	private MongoTemplate mongoTemplate;

	@Mock
	private ProductSecondarySizesBulkUpdater productSecondarySizesBulkUpdater;

	@Mock
	private ProductBulkUpdateCount productBulkUpdateCount;

	@InjectMocks
	private ReferenceDataChangeValidator secondarySizeChangeValidator;

	@BeforeAll
	public void init() {
		secondarySizeChangeValidator = new SecondarySizesChangeValidator(maxChangePercentage, productMaxChangePercentage, mongoTemplate, productSecondarySizesBulkUpdater, productBulkUpdateCount);
		MockitoAnnotations.initMocks(this);
	}

	@Test
	public void shouldNotThrowExceptionWhenDeltaWithinMaxChangePercentage() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(40, 40, getDefaultSizeDelta());
		secondarySizeChangeValidator.validate(deltaWithStats);
	}

	@Test
	public void shouldNotThrowExceptionWhenNoCurrentRefData() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(0, 10, getDefaultSizeDelta());
		secondarySizeChangeValidator.validate(deltaWithStats);
	}

	@Test
	public void shouldThrowExceptionWhenDeltaExceedMaxChangePercentage() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(2, 4, getDefaultSizeDelta());
		ReferenceDataValidationException exception = assertThrows(ReferenceDataValidationException.class, () -> secondarySizeChangeValidator.validate(deltaWithStats));
		assertEquals("Reference data delta has exceeded the threshold percentage", exception.getMessage());
	}

	@Test
	public void shouldThrowExceptionWhenNoDeltaStats() {
		ReferenceDataValidationException exception = assertThrows(ReferenceDataValidationException.class, () -> secondarySizeChangeValidator.validate(null));
		assertEquals("No change in reference data to process", exception.getMessage());
	}

	@Test
	public void shouldThrowExceptionWhenNoDelta() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(10, 10, null);
		ReferenceDataValidationException exception = assertThrows(ReferenceDataValidationException.class, () -> secondarySizeChangeValidator.validate(deltaWithStats));
		assertEquals("No change in reference data to process", exception.getMessage());
	}

	@Test
	public void shouldThrowExceptionWhenNoNewReferenceData() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(10, 0, null);
		ReferenceDataValidationException exception = assertThrows(ReferenceDataValidationException.class, () -> secondarySizeChangeValidator.validate(deltaWithStats));
		assertEquals("No change in reference data to process", exception.getMessage());
	}

	@Test
	public void shouldThrowExceptionWhenProductChangeExceedsMAxProductChange() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(5, 10, getDefaultSizeDelta());
		lenient().doReturn(createQuery()).when(productSecondarySizesBulkUpdater).createUpdateOperations(getDefaultSizeDelta());
		lenient().when( productBulkUpdateCount.getTheCountInDB()).thenReturn(5L);
		lenient().when( productBulkUpdateCount.calculateBulkUpdateCount(createQuery())).thenReturn(10L);
		assertThrows(ReferenceDataValidationException.class, () -> secondarySizeChangeValidator.validate(deltaWithStats));

	}

	@Test
	public void shouldNotThrowExceptionWhenProductChangeIsLessThanMaxProductChange() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(50, 2, getDefaultSizeDelta());
		doReturn(createQuery()).when(productSecondarySizesBulkUpdater).createUpdateOperations(getDefaultSizeDelta());
		when( productBulkUpdateCount.getTheCountInDB()).thenReturn(50L);
		when( productBulkUpdateCount.calculateBulkUpdateCount(createQuery())).thenReturn(2L);
		assertDoesNotThrow(() -> secondarySizeChangeValidator.validate(deltaWithStats), "Reference data bulk update of product has exceeded the threshold percentage");
	}

	@Test
	public void shouldNotThrowExceptionWhenProductCollectionIsEmpty() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(0, 10, getDefaultSizeDelta());
		lenient().doReturn(createQuery()).when(productSecondarySizesBulkUpdater).createUpdateOperations(getDefaultSizeDelta());
		lenient().when( productBulkUpdateCount.getTheCountInDB()).thenReturn(0L);
		lenient().when( productBulkUpdateCount.calculateBulkUpdateCount(createQuery())).thenReturn(10L);
		assertDoesNotThrow(() -> secondarySizeChangeValidator.validate(deltaWithStats), "Reference data bulk update of product has exceeded the threshold percentage");

	}

	@Test
	public void shouldThrowExceptionWhenProductChangeIsEqualToMaxProductChange() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(10, 10, getDefaultSizeDelta());
		lenient().doReturn(createQuery()).when(productSecondarySizesBulkUpdater).createUpdateOperations(getDefaultSizeDelta());
		lenient().when( productBulkUpdateCount.getTheCountInDB()).thenReturn(10L);
		lenient().when( productBulkUpdateCount.calculateBulkUpdateCount(createQuery())).thenReturn(10L);
		assertThrows(ReferenceDataValidationException.class, () -> secondarySizeChangeValidator.validate(deltaWithStats));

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