package com.marksandspencer.extractor.repository.referencedata.bulkupdate;

import com.marksandspencer.extractor.factory.ProductFactory;
import com.marksandspencer.extractor.factory.ReferenceDataDeltaFactory;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.extractor.util.BulkUpdateQueryCreator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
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

@ExtendWith(SpringExtension.class)
@ComponentScan(basePackages = "com.marksandspencer.extractor.repository.referencedata.bulkupdate")
@SpringBootTest
@ActiveProfiles("test")
@DirtiesContext
@EmbeddedKafka
@TestPropertySource(properties = {"kafka.bootstrap-server=${spring.embedded.kafka.brokers}"})
public class ProductBulkUpdateCountTest {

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
		productRepository.save(ProductFactory.getProduct_004());
		List<Pair<Query, Update>> updateOperations = BulkUpdateQueryCreator.createColoursBulkUpdateQueryList("BU", "ZU", "HU");
		long productChangeCount = productBulkUpdateCount.calculateBulkUpdateCount(updateOperations);
		Assertions.assertEquals(3L, productChangeCount);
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
		List<Pair<Query, Update>> updateOperations = BulkUpdateQueryCreator.createPrimarySizesBulkUpdateQuery(ReferenceDataDeltaFactory.getDefaultSizesAdded(), PRIMARY_SIZE_RANGE_PATH, PRIMARY_SIZE_INDEX_PATH, PRIMARY_SIZE_DESCRIPTION_PATH, PRIMARY_SIZE_POSITION_PATH);
		long productChangeCount = productBulkUpdateCount.calculateBulkUpdateCount(updateOperations);
		Assertions.assertEquals(2L, productChangeCount);
	}

	@Test
	public void checkIfSecondarySizeBulkUpdateCountIsAsExpected() {
		productRepository.save(ProductFactory.getProduct_001());
		productRepository.save(ProductFactory.getProduct_002());
		productRepository.save(ProductFactory.getProduct_003());
		List<Pair<Query, Update>> updateOperations = BulkUpdateQueryCreator.createPrimarySizesBulkUpdateQuery(ReferenceDataDeltaFactory.getDefaultSizesAdded(), SECONDARY_SIZE_RANGE_PATH, SECONDARY_SIZE_INDEX_PATH, SECONDARY_SIZE_DESCRIPTION_PATH, SECONDARY_SIZE_POSITION_PATH);
		long productChangeCount = productBulkUpdateCount.calculateBulkUpdateCount(updateOperations);
		Assertions.assertEquals(2L, productChangeCount);
	}

	@Test
	public void shouldReturnZeroIfProductCollectionIsEmpty() {
		List<Pair<Query, Update>> updateOperations = BulkUpdateQueryCreator.createPrimarySizesBulkUpdateQuery(ReferenceDataDeltaFactory.getDefaultSizesAdded(), SECONDARY_SIZE_RANGE_PATH, SECONDARY_SIZE_INDEX_PATH, SECONDARY_SIZE_DESCRIPTION_PATH, SECONDARY_SIZE_POSITION_PATH);
		long productChangeCount = productBulkUpdateCount.calculateBulkUpdateCount(updateOperations);
		Assertions.assertEquals(0L, productChangeCount);
	}

	@Test
	public void shouldReturnZeroUpdateOperationsIfNoUpdates() {
		List<Pair<Query, Update>> updateOperations = new ArrayList<>();
		long productChangeCount = productBulkUpdateCount.calculateBulkUpdateCount(updateOperations);
		Assertions.assertEquals(0L, productChangeCount);
	}

}
