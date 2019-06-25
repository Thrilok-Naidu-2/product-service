package com.marksandspencer.extractor.handler.referencedata.validate;

import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.referencedata.delta.DeltaWithStats;
import com.marksandspencer.extractor.exception.ReferenceDataProcessingException;
import com.marksandspencer.extractor.handler.referencedata.ReferenceDataConstants;
import com.marksandspencer.extractor.repository.referencedata.bulkupdate.ProductBulkUpdateCount;
import com.marksandspencer.extractor.repository.referencedata.bulkupdate.ProductColoursBulkUpdater;
import com.marksandspencer.utils.logging.LoggingConstants;
import com.mongodb.BasicDBObject;
import com.mongodb.DBObject;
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

import static com.marksandspencer.extractor.domain.persistence.ProductEnums.ColourChart.MANDS;
import static com.marksandspencer.extractor.factory.ReferenceDataDeltaFactory.getDefaultColourDelta;
import static org.codehaus.groovy.runtime.InvokerHelper.asList;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ColoursChangeValidatorTest {

	private static final String COLOURS_FIELD = "colours";

	private static final String COLOUR_CODE_FIELD = "code";

	private static final String COLOUR_CHART_FIELD = "chart";

	private static final String COLOUR_DESCRIPTIONS_FIELD = "descriptions";

	private static final String COLOUR_DESCRIPTIONS_UPDATE_PATH = COLOURS_FIELD + ".$." + COLOUR_DESCRIPTIONS_FIELD;

	private static final String DESCRIPTION_FIELD = "description";

	private static final String LANGUAGE_FIELD = "language";

	private int maxChangePercentage = 20;

	private int productMaxChangePercentage = 10;

	@Mock
	private MongoTemplate mongoTemplate;

	@Mock
	private ProductColoursBulkUpdater productColoursBulkUpdater;

	@Mock
	private ProductBulkUpdateCount productBulkUpdateCount;

	@BeforeAll
	public void init() {
		coloursChangeValidator = new ColoursChangeValidator(maxChangePercentage, productMaxChangePercentage, mongoTemplate, productColoursBulkUpdater, productBulkUpdateCount);
		MockitoAnnotations.initMocks(this);
	}

	@InjectMocks
	private ReferenceDataChangeValidator coloursChangeValidator;

	@Test
	public void shouldNotThrowExceptionWhenDeltaWithinMaxChangePercentage() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(20, 20, getDefaultColourDelta());
		coloursChangeValidator.validate(deltaWithStats);
	}

	@Test
	public void shouldNotThrowExceptionWhenNoCurrentRefData() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(0, 10, getDefaultColourDelta());
		coloursChangeValidator.validate(deltaWithStats);
	}

	@Test
	public void shouldThrowExceptionWhenDeltaExceedMaxChangePercentage() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(3, 4, getDefaultColourDelta());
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
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(5, 10, getDefaultColourDelta());
		List<Pair<Query, Update>> updateOperations = createBulkUpdateQuery("BL");
		lenient().doReturn(updateOperations).when(productColoursBulkUpdater).createUpdateOperations(getDefaultColourDelta());
		lenient().doReturn(10L).when(mongoTemplate).count(updateOperations.get(0).getFirst(), Product.class);
		lenient().doReturn(5L).when(mongoTemplate).count(new Query(), Product.class);
		assertThrows(ReferenceDataValidationException.class, () -> coloursChangeValidator.validate(deltaWithStats), "Reference data bulk update of product has exceeded the threshold percentage");
	}

	@Test
	public void shouldNotThrowExceptionWhenProductChangeIsLessThanMaxProductChange() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(50, 2, getDefaultColourDelta());
		List<Pair<Query, Update>> updateOperations = createBulkUpdateQuery("BL");
		lenient().doReturn(updateOperations).when(productColoursBulkUpdater).createUpdateOperations(getDefaultColourDelta());
		when(productBulkUpdateCount.getTheCountInDB()).thenReturn(50L);
		when(productBulkUpdateCount.calculateBulkUpdateCount(updateOperations)).thenReturn(2L);
		assertDoesNotThrow(() -> coloursChangeValidator.validate(deltaWithStats), "Reference data bulk update of product has exceeded the threshold percentage");
	}

	@Test
	public void shouldNotThrowExceptionWhenProductCollectionIsEmpty() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(0, 2, getDefaultColourDelta());
		List<Pair<Query, Update>> updateOperations = createBulkUpdateQuery("BL");
		lenient().doReturn(updateOperations).when(productColoursBulkUpdater).createUpdateOperations(getDefaultColourDelta());
		lenient().when(productBulkUpdateCount.getTheCountInDB()).thenReturn(0L);
		lenient().when(productBulkUpdateCount.calculateBulkUpdateCount(updateOperations)).thenReturn(2L);
		assertDoesNotThrow(() -> coloursChangeValidator.validate(deltaWithStats), "Reference data bulk update of product has exceeded the threshold percentage");

	}

	@Test
	public void shouldThrowExceptionWhenProductChangeIsEqualToMaxProductChange() {
		DeltaWithStats deltaWithStats = new DeltaWithStats<>(10, 10, getDefaultColourDelta());
		List<Pair<Query, Update>> updateOperations = createBulkUpdateQuery("BL");
		lenient().doReturn(updateOperations).when(productColoursBulkUpdater).createUpdateOperations(getDefaultColourDelta());
		lenient().when(productBulkUpdateCount.getTheCountInDB()).thenReturn(10L);
		lenient().when(productBulkUpdateCount.calculateBulkUpdateCount(updateOperations)).thenReturn(10L);
		assertThrows(ReferenceDataValidationException.class, () -> coloursChangeValidator.validate(deltaWithStats), "Reference data bulk update of product has exceeded the threshold percentage");

	}

	public List<Pair<Query, Update>> createBulkUpdateQuery(String colourCode) {
		List<Pair<Query, Update>> list = new ArrayList<>();
		Criteria criteria = new Criteria(COLOURS_FIELD).elemMatch(new Criteria(COLOUR_CODE_FIELD).is(colourCode).and(COLOUR_CHART_FIELD).is(MANDS.value()));
		Query query = new Query().addCriteria(criteria);
		Update update = createDescriptionsUpdateOperation(createUndefinedDescriptionDocument());
		list.add(Pair.of(query, update));
		return list;
	}

	private Update createDescriptionsUpdateOperation(List<DBObject> descriptions) {
		return new Update().set(COLOUR_DESCRIPTIONS_UPDATE_PATH, descriptions);
	}

	private DBObject createDescriptionDocument(String descriptionText, String language) {
		return new BasicDBObject()
				.append(DESCRIPTION_FIELD, descriptionText)
				.append(LANGUAGE_FIELD, language);
	}

	private List<DBObject> createUndefinedDescriptionDocument() {
		return asList(createDescriptionDocument(LoggingConstants.STRING_NOT_DEFINED, ReferenceDataConstants.LANGUAGE_EN));
	}
}