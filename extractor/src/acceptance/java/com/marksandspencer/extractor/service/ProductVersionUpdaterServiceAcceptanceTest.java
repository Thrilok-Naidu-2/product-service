package com.marksandspencer.extractor.service;


import com.marksandspencer.extensions.services.containers.KafkaContainerExtension;
import com.marksandspencer.extensions.services.containers.MongoContainerExtension;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.handler.event.ProductUpdateEventHandler;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.extractor.service.impl.ProductVersionUpdaterService;
import com.marksandspencer.kafkaeventhub.domain.event.CloudEvent;
import com.marksandspencer.kafkaeventhub.repository.FailedKafkaCloudEventRepository;
import com.marksandspencer.kafkaeventhub.service.KafkaCloudEventService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;

import static com.marksandspencer.extractor.factory.ProductFactory.getProductsWithCorrectVersion0;
import static com.marksandspencer.extractor.factory.ProductFactory.getProductsWithExpiredVersion0;
import static com.marksandspencer.extractor.factory.ProductFactory.getProductsWithFutureVersionAndVersion0HavingEndDateToday;
import static com.marksandspencer.extractor.factory.ProductFactory.getProductsWithFutureVersionAndVersion0HavingStartDateToday;
import static com.marksandspencer.extractor.factory.ProductFactory.getProductsWithNoCurrentVersion;
import static com.marksandspencer.extractor.factory.ProductFactory.getProductsWithNoVersion0Weights;
import static com.marksandspencer.extractor.factory.ProductFactory.getProductsWithVersion0WeightsRemoved;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("acceptanceTest")
@DirtiesContext
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration", "kafka.referenceDataDeltaEvent.enabled=false"})
public class ProductVersionUpdaterServiceAcceptanceTest {

	@Autowired
	private ProductVersionUpdaterService productVersionUpdaterService;

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private ProductUpdateEventHandler productUpdateEventHandler;

	@MockBean
	private KafkaCloudEventService kafkaCloudEventService;

	@MockBean
	FailedKafkaCloudEventRepository failedKafkaCloudEventRepository;

	private static final String KAFKA_CLOUD_EVENT_EXCEPTION_MESSAGE = "Unexpected Exception thrown while calling kafka cloud event";

	@RegisterExtension
	public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();

	@RegisterExtension
	public static final KafkaContainerExtension KAFKA_CONTAINER_EXTENSION = new KafkaContainerExtension();

	@AfterEach
	public void tearDown() {
		productRepository.deleteAll();
	}

	@BeforeAll
	public static void setUpBeforeClass() {
		System.setProperty("appender", "logstashConsoleAppender");
		System.setProperty("elasticSearchUrl", "");
		System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
		System.setProperty("kafka.bootstrap-server", KAFKA_CONTAINER_EXTENSION.getBootstrapServer());
	}

	@Test
	@DisplayName("If version-0 set currently has an end date in the past, then it should be updated to the one that is currently active")
	public void shouldUpdateVersionForExpiredVersion0() {
		List<Product> productsWithExpiredVersion0 = getProductsWithExpiredVersion0();
		productRepository.saveAll(productsWithExpiredVersion0);
		productVersionUpdaterService.updateCurrentVersionForFoodProducts();
		Product productInDb = productRepository.findById(productsWithExpiredVersion0.get(0).getProductId()).get();
		Product expectedProduct = getProductsWithCorrectVersion0().get(0);
		assertEquals(expectedProduct, productInDb);
	}

	@Test
	@DisplayName("If there is no version-0 weights set currently, then it should be updated to the one that is currently active")
	public void shouldUpdateVersionForNoVersion0Weights() {
		List<Product> productsWithNoVersion0 = getProductsWithNoVersion0Weights();
		productRepository.saveAll(productsWithNoVersion0);
		productVersionUpdaterService.updateCurrentVersionForFoodProducts();
		Product productInDb = productRepository.findById(productsWithNoVersion0.get(0).getProductId()).get();
		Product expectedProduct = getProductsWithCorrectVersion0().get(0);
		assertEquals(expectedProduct, productInDb);
	}

	@Test
	@DisplayName("If version-0 weights set currently has an end date that is in the past and there is no currently active version, then the weights should be removed")
	public void shouldRemoveVersion0WeightsIfNoCurrentVersionExists() {
		List<Product> productsWithNoCurrentVersion = getProductsWithNoCurrentVersion();
		productRepository.saveAll(productsWithNoCurrentVersion);
		productVersionUpdaterService.updateCurrentVersionForFoodProducts();
		Product productInDb = productRepository.findById(productsWithNoCurrentVersion.get(0).getProductId()).get();
		Product expectedProduct = getProductsWithVersion0WeightsRemoved().get(0);
		assertEquals(expectedProduct, productInDb);
	}

	@Test
	@DisplayName("If version-0 set currently is active from today, but has a future version in the list there is no update to version 0")
	public void shouldNotUpdateVersion0ActiveFromTodayWithFutureVersion() {
		List<Product> productsWithFutureVersionAndVersion0HavingStartDateToday = getProductsWithFutureVersionAndVersion0HavingStartDateToday();
		productRepository.saveAll(productsWithFutureVersionAndVersion0HavingStartDateToday);
		productVersionUpdaterService.updateCurrentVersionForFoodProducts();
		Product productInDb = productRepository.findById(productsWithFutureVersionAndVersion0HavingStartDateToday.get(0).getProductId()).get();
		Product expectedProduct = productsWithFutureVersionAndVersion0HavingStartDateToday.get(0);
		assertEquals(expectedProduct, productInDb);
	}

	@Test
	@DisplayName("If version-0 set currently is active till today, but has a future version in the list there is no update to version 0")
	public void shouldNotUpdateVersion0ActiveTillTodayWithFutureVersion() {
		List<Product> productsWithFutureVersionAndVersion0HavingEndDateToday = getProductsWithFutureVersionAndVersion0HavingEndDateToday();
		productRepository.saveAll(productsWithFutureVersionAndVersion0HavingEndDateToday);
		productVersionUpdaterService.updateCurrentVersionForFoodProducts();
		Product productInDb = productRepository.findById(productsWithFutureVersionAndVersion0HavingEndDateToday.get(0).getProductId()).get();
		Product expectedProduct = productsWithFutureVersionAndVersion0HavingEndDateToday.get(0);
		assertEquals(expectedProduct, productInDb);
	}

	@Test
	public void shouldSendKafkaCloudEventForVersionUpdate() throws InterruptedException {
		productVersionUpdaterService.setSendEvents(true);
		productVersionUpdaterService.setSendProductChangeEvents(true);
		productUpdateEventHandler.setSendProductChangeEvents(true);
		List<Product> productsWithNoCurrentVersion = getProductsWithNoCurrentVersion();
		productRepository.saveAll(productsWithNoCurrentVersion);
		productVersionUpdaterService.updateCurrentVersionForFoodProducts();

		try {
			verify(kafkaCloudEventService, times(1)).emitCloudEvent(any(CloudEvent.class), any(), eq(false));
		} catch (Exception e) {
			fail(KAFKA_CLOUD_EVENT_EXCEPTION_MESSAGE);
		}
	}
}