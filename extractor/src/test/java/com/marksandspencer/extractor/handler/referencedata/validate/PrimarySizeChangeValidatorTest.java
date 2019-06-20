package com.marksandspencer.extractor.handler.referencedata.validate;

import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.referencedata.delta.DeltaWithStats;
import com.marksandspencer.extractor.exception.ReferenceDataProcessingException;
import org.junit.jupiter.api.Test;
import com.marksandspencer.extractor.repository.referencedata.bulkupdate.ProductPrimarySizesBulkUpdater;
import org.junit.jupiter.api.BeforeAll;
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


@ExtendWith(MockitoExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class PrimarySizeChangeValidatorTest {

	private static final String SIZE_RANGE_PATH = "legacySize.primarySizeRange";

	private static final String SIZE_INDEX_PATH = "legacySize.primarySizeIndex";

	private static final String SIZE_DESCRIPTION_PATH = "size.primarySizeDesc";

	private static final String SIZE_POSITION_PATH = "size.primarySizePosition";

	private int productMaxChangePercentage = 10;

	@Mock
	private MongoTemplate mongoTemplate;

	@Mock
	private ProductPrimarySizesBulkUpdater productPrimarySizesBulkUpdater;

	private int maxChangePercentage = 20;

	@BeforeAll
	public void init() {
		primarySizeChangeValidator = new PrimarySizesChangeValidator(maxChangePercentage, productMaxChangePercentage, mongoTemplate, productPrimarySizesBulkUpdater);
		MockitoAnnotations.initMocks(this);
	}

	@InjectMocks
	private ReferenceDataChangeValidator primarySizeChangeValidator;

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
		ReferenceDataProcessingException exception = assertThrows(ReferenceDataProcessingException.class, () -> primarySizeChangeValidator.validate(deltaWithStats));
		assertEquals("Reference data delta has exceeded the threshold percentage", exception.getMessage());
	}

	@Test
	public void shouldThrowExceptionWhenNoDeltaStats() {
		ReferenceDataProcessingException exception = assertThrows(ReferenceDataProcessingException.class, () -> primarySizeChangeValidator.validate(null));
		assertEquals("No change in reference data to process", exception.getMessage());
	}

	@Test
	public void shouldThrowExceptionWhenNoDelta() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(10, 10, null);
		ReferenceDataProcessingException exception = assertThrows(ReferenceDataProcessingException.class, () -> primarySizeChangeValidator.validate(deltaWithStats));
		assertEquals("No change in reference data to process", exception.getMessage());
	}

	@Test
	public void shouldThrowExceptionWhenNoNewReferenceData() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(10, 10, null);
		ReferenceDataProcessingException exception = assertThrows(ReferenceDataProcessingException.class, () -> primarySizeChangeValidator.validate(deltaWithStats));
		assertEquals("No change in reference data to process", exception.getMessage());
	}

	@Test
	public void shouldThrowExceptionWhenProductChangeExceedsMaxProductChange() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(5, 10, getDefaultSizeDelta());
		lenient().doReturn(createQuery()).when(productPrimarySizesBulkUpdater).createUpdateOperations(getDefaultSizeDelta());
		lenient().doReturn(10L).when(mongoTemplate).count(createQuery().get(0).getFirst(), Product.class);
		lenient().doReturn(5L).when(mongoTemplate).count(new Query(), Product.class);
		assertThrows(ReferenceDataProcessingException.class, () -> primarySizeChangeValidator.validate(deltaWithStats));
	}

	@Test
	public void shouldNotThrowExceptionWhenProductChangeIsLessThanMaxProductChange() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(50, 2, getDefaultSizeDelta());
		doReturn(createQuery()).when(productPrimarySizesBulkUpdater).createUpdateOperations(getDefaultSizeDelta());
		doReturn(2L).when(mongoTemplate).count(createQuery().get(0).getFirst(), Product.class);
		doReturn(50L).when(mongoTemplate).count(new Query(), Product.class);
		assertDoesNotThrow(() -> primarySizeChangeValidator.validate(deltaWithStats), "Reference data bulk update of product has exceeded the threshold percentage");
	}

	@Test
	public void shouldNotTrowExceptionWhenProductCollectionIsEmpty() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(0, 2, getDefaultSizeDelta());
		lenient().doReturn(createQuery()).when(productPrimarySizesBulkUpdater).createUpdateOperations(getDefaultSizeDelta());
		lenient().doReturn(2L).when(mongoTemplate).count(createQuery().get(0).getFirst(), Product.class);
		lenient().doReturn(0L).when(mongoTemplate).count(new Query(), Product.class);
		assertDoesNotThrow(() -> primarySizeChangeValidator.validate(deltaWithStats), "Reference data bulk update of product has exceeded the threshold percentage");
	}

	@Test
	public void shouldThrowExceptionWhenProductChangeIsEqualToMaxProductChange() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(10, 10, getDefaultSizeDelta());
		lenient().doReturn(createQuery()).when(productPrimarySizesBulkUpdater).createUpdateOperations(getDefaultSizeDelta());
		lenient().doReturn(10L).when(mongoTemplate).count(createQuery().get(0).getFirst(), Product.class);
		lenient().doReturn(10L).when(mongoTemplate).count(new Query(), Product.class);
		assertThrows(ReferenceDataProcessingException.class, () -> primarySizeChangeValidator.validate(deltaWithStats));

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