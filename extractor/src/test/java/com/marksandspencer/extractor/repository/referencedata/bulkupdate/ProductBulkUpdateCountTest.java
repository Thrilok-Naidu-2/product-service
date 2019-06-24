package com.marksandspencer.extractor.repository.referencedata.bulkupdate;

import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeLookupKey;
import com.marksandspencer.extractor.domain.referencedata.delta.ReferenceDataDelta;
import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import com.marksandspencer.extractor.factory.ProductFactory;
import com.marksandspencer.extractor.factory.ReferenceDataDeltaFactory;
import com.marksandspencer.extractor.handler.referencedata.ReferenceDataConstants;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.utils.logging.LoggingConstants;
import com.mongodb.BasicDBObject;
import com.mongodb.DBObject;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.data.util.Pair;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.marksandspencer.extractor.domain.persistence.ProductEnums.ColourChart.MANDS;
import static java.lang.Integer.parseInt;
import static java.util.stream.Collectors.toList;
import static org.codehaus.groovy.runtime.InvokerHelper.asList;

@ExtendWith(SpringExtension.class)
@ComponentScan(basePackages = "com.marksandspencer.extractor.repository.referencedata.bulkupdate")
@SpringBootTest
@ActiveProfiles("test")
@DirtiesContext
@EmbeddedKafka
@TestPropertySource(properties = {"kafka.bootstrap-server=${spring.embedded.kafka.brokers}"})
public class ProductBulkUpdateCountTest {

	private static final String COLOURS_FIELD = "colours";

	private static final String COLOUR_CODE_FIELD = "code";

	private static final String COLOUR_CHART_FIELD = "chart";

	private static final String COLOUR_DESCRIPTIONS_FIELD = "descriptions";

	private static final String COLOUR_DESCRIPTIONS_UPDATE_PATH = COLOURS_FIELD + ".$." + COLOUR_DESCRIPTIONS_FIELD;

	private static final String DESCRIPTION_FIELD = "description";

	private static final String LANGUAGE_FIELD = "language";


	private static final String PRIMARY_SIZE_RANGE_PATH = "legacySize.primarySizeRange";

	private static final String PRIMARY_SIZE_INDEX_PATH = "legacySize.primarySizeIndex";

	private static final String PRIMARY_SIZE_DESCRIPTION_PATH = "size.primarySizeDesc";

	private static final String PRIMARY_SIZE_POSITION_PATH = "size.primarySizePosition";

	private static final String SECONDARY_SIZE_RANGE_PATH = "legacySize.secondarySizeRange";

	private static final String SECONDARY_SIZE_INDEX_PATH = "legacySize.secondarySizeIndex";

	private static final String SECONDARY_SIZE_DESCRIPTION_PATH = "size.secondarySizeDesc";

	private static final String SECONDARY_SIZE_POSITION_PATH = "size.secondarySizePosition";

	@Autowired
	private ProductBulkUpdateCount productBulkUpdateCount;

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private MongoTemplate mongoTemplate;

	@Autowired
	public EmbeddedKafkaBroker embeddedKafka;

	@BeforeAll
	public static void setUpBeforeClass() {
		System.setProperty("appender", "logstashConsoleAppender");
		System.setProperty("elasticSearchUrl", "");
	}

	@AfterEach
	public void tearDown() {
		productRepository.deleteAll();
	}

	@Test
	public void checkIfColoursBulkUpdateCountIsAsExpected() {
		productRepository.save(ProductFactory.getProduct_001());
		productRepository.save(ProductFactory.getProduct_002());
		productRepository.save(ProductFactory.getProduct_003());
		List<Pair<Query, Update>> updateOperations = createColoursBulkUpdateQuery("BU");
		long productChangeCount = productBulkUpdateCount.calculateBulkUpdateCount(updateOperations);
		Assertions.assertEquals(2L, productChangeCount);
	}

	@Test
	public void checkIfCountIsReturnedForProductCollection() {
		productRepository.save(ProductFactory.getProduct_001());
		productRepository.save(ProductFactory.getProduct_002());
		productRepository.save(ProductFactory.getProduct_003());
		long productCountsInDB = productBulkUpdateCount.getTheCountInDB();
		Assertions.assertEquals(3L, productCountsInDB);
	}

	@Test
	public void checkIfPrimarySizeBulkUpdateCountIsAsExpected() {
		productRepository.save(ProductFactory.getProduct_001());
		productRepository.save(ProductFactory.getProduct_002());
		productRepository.save(ProductFactory.getProduct_003());
		List<Pair<Query, Update>> updateOperations = createPrimarySizesBulkUpdateQuery(ReferenceDataDeltaFactory.getDefaultSizesAdded(), PRIMARY_SIZE_RANGE_PATH, PRIMARY_SIZE_INDEX_PATH, PRIMARY_SIZE_DESCRIPTION_PATH, PRIMARY_SIZE_POSITION_PATH);
		long productChangeCount = productBulkUpdateCount.calculateBulkUpdateCount(updateOperations);
		Assertions.assertEquals(1L, productChangeCount);
	}

	@Test
	public void checkIfSecondarySizeBulkUpdateCountIsAsExpected() {
		productRepository.save(ProductFactory.getProduct_001());
		productRepository.save(ProductFactory.getProduct_002());
		productRepository.save(ProductFactory.getProduct_003());
		List<Pair<Query, Update>> updateOperations = createPrimarySizesBulkUpdateQuery(ReferenceDataDeltaFactory.getDefaultSizesAdded(), SECONDARY_SIZE_RANGE_PATH, SECONDARY_SIZE_INDEX_PATH, SECONDARY_SIZE_DESCRIPTION_PATH, SECONDARY_SIZE_POSITION_PATH);
		long productChangeCount = productBulkUpdateCount.calculateBulkUpdateCount(updateOperations);
		Assertions.assertEquals(2L, productChangeCount);
	}

	@Test
	public void shouldReturnZeroIfProductCollectionIsEmpty() {
		List<Pair<Query, Update>> updateOperations = createPrimarySizesBulkUpdateQuery(ReferenceDataDeltaFactory.getDefaultSizesAdded(), SECONDARY_SIZE_RANGE_PATH, SECONDARY_SIZE_INDEX_PATH, SECONDARY_SIZE_DESCRIPTION_PATH, SECONDARY_SIZE_POSITION_PATH);
		long productChangeCount = productBulkUpdateCount.calculateBulkUpdateCount(updateOperations);
		Assertions.assertEquals(0L, productChangeCount);
	}

	public List<Pair<Query, Update>> createPrimarySizesBulkUpdateQuery(ReferenceDataDelta delta, String sizeRangePath, String sizeIndexPath, String sizeDescriptionPath, String sizePositionPath) {
		SizesDelta sizesDelta = (SizesDelta) delta;

		List<Pair<Query, Update>> updateOperations = new ArrayList<>();

		List<Pair<Query, Update>> operationsToSetNewSizes = createSizeSettingOperations(sizesDelta.getSizesAdded(), sizeRangePath, sizeIndexPath, sizeDescriptionPath, sizePositionPath);
		updateOperations.addAll(operationsToSetNewSizes);

		return updateOperations;
	}

	private List<Pair<Query, Update>> createSizeSettingOperations(Map<SizeLookupKey, Size> sizes, String sizeRangePath, String sizeIndexPath, String sizeDescriptionPath, String sizePositionPath) {
		List<Pair<Query, Update>> list = new ArrayList<>();
		for (Map.Entry<SizeLookupKey, Size> entry : sizes.entrySet()) {
			Pair<Query, Update> sizeSettingOperation = createSizeSettingOperation(entry.getKey(), entry.getValue(), sizeRangePath, sizeIndexPath, sizeDescriptionPath, sizePositionPath);
			list.add(sizeSettingOperation);
		}
		return list;
	}

	private Pair<Query, Update> createSizeSettingOperation(SizeLookupKey sizeKey, Size size, String sizeRangePath, String sizeIndexPath, String sizeDescriptionPath, String sizePositionPath) {
		Query query = getQueryToFindSize(sizeKey, sizeRangePath, sizeIndexPath);
		Update update = createSizeUpdateOperation(size, sizeDescriptionPath, sizePositionPath);
		return Pair.of(query, update);
	}

	private Query getQueryToFindSize(SizeLookupKey sizeKey, String sizeRangePath, String sizeIndexPath) {
		Criteria criteria = new Criteria(sizeRangePath).is(sizeKey.getRangeCode()).and(sizeIndexPath).is(getIndex(sizeKey));
		return new Query().addCriteria(criteria);
	}

	private Update createSizeUpdateOperation(Size size, String sizeDescriptionPath, String sizePositionPath) {
		return createSizeUpdateOperation(getDescription(size), getPosition(size), sizeDescriptionPath, sizePositionPath);
	}

	private Update createSizeUpdateOperation(String description, Integer position, String sizeDescriptionPath, String sizePositionPath) {
		return new Update().set(sizeDescriptionPath, description).set(sizePositionPath, position);
	}

	private int getIndex(SizeLookupKey sizeKey) {
		//It is expected that getSizeIndex is always padded integer at this stage therefore there is no error handling for potential parsing exceptions
		return parseInt(sizeKey.getSizeIndex());
	}

	private String getDescription(Size size) {
		//size.getDescriptions() cannot be null here
		//Size should have only English descriptions here. If those will not be filtered out at a previous stage in the future, they need to be filtered here
		List<String> englishDescriptions = size.getDescriptions().stream()
				.map(description -> description.getDescription())
				.filter(StringUtils::isNotBlank)
				.distinct()
				.collect(toList());

		if (englishDescriptions.size() < 1) {
			return "NOT_DEFINED";
		}

		return englishDescriptions.get(0);
	}

	private Integer getPosition(Size size) {
		try {
			return new Integer(size.getPosition());
		} catch (NumberFormatException nfe) {
			return -1;
		}
	}

	public List<Pair<Query, Update>> createColoursBulkUpdateQuery(String colourCode) {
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
