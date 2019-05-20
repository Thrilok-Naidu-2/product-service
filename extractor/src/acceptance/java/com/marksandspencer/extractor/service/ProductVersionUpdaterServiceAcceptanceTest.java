package com.marksandspencer.extractor.service;

import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.extractor.service.impl.ProductVersionUpdaterService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.context.EmbeddedKafka;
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
import static com.marksandspencer.extractor.factory.ProductFactory.getProductsWithNoVersion0;
import static com.marksandspencer.extractor.factory.ProductFactory.getProductsWithVersion0Removed;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("acceptanceTest")
@DirtiesContext
@EmbeddedKafka(topics = {"sample-topic"})
@TestPropertySource(properties = {"kafka.bootstrap-server=${spring.embedded.kafka.brokers}", "kafka.referenceDataDeltaEvent.enabled=false"})
public class ProductVersionUpdaterServiceAcceptanceTest {

	@Autowired
	private ProductVersionUpdaterService productVersionUpdaterService;

	@Autowired
	private ProductRepository productRepository;

	@AfterEach
	public void tearDown() {
		productRepository.deleteAll();
	}

	@BeforeAll
	public static void setUpBeforeClass() {
		System.setProperty("appender", "logstashConsoleAppender");
		System.setProperty("elasticSearchUrl", "");
	}

	@Test
	@DisplayName("If version-0 set currently has an end date that is in the past, then version 0 should be updated to the version is currently active")
	public void shouldUpdateVersionForExpiredVersion0() throws CloneNotSupportedException {
		List<Product> productsWithExpiredVersion0 = getProductsWithExpiredVersion0();
		productRepository.saveAll(productsWithExpiredVersion0);
		productVersionUpdaterService.updateCurrentVersionForFoodProducts();
		Product productInDb = productRepository.findById(productsWithExpiredVersion0.get(0).getProductId()).get();
		Product expectedProduct = getProductsWithCorrectVersion0().get(0);
		assertEquals(expectedProduct, productInDb);
	}

	@Test
	@DisplayName("If there is no version-0 set currently, then version 0 should be updated to the version is currently active")
	public void shouldUpdateVersionForNoVersion0() throws CloneNotSupportedException {
		List<Product> productsWithNoVersion0 = getProductsWithNoVersion0();
		productRepository.saveAll(productsWithNoVersion0);
		productVersionUpdaterService.updateCurrentVersionForFoodProducts();
		Product productInDb = productRepository.findById(productsWithNoVersion0.get(0).getProductId()).get();
		Product expectedProduct = getProductsWithCorrectVersion0().get(0);
		assertEquals(expectedProduct, productInDb);
	}

	@Test
	@DisplayName("If version-0 set currently has an end date that is in the past and there is no currently active version, then version-0 should be removed")
	public void shouldRemoveVersion0IfNoCurrentVersionExists() {
		List<Product> productsWithNoCurrentVersion = getProductsWithNoCurrentVersion();
		productRepository.saveAll(productsWithNoCurrentVersion);
		productVersionUpdaterService.updateCurrentVersionForFoodProducts();
		Product productInDb = productRepository.findById(productsWithNoCurrentVersion.get(0).getProductId()).get();
		Product expectedProduct = getProductsWithVersion0Removed().get(0);
		assertEquals(expectedProduct, productInDb);
	}

	@Test
	@DisplayName("If version-0 set currently is active from today, but has a future version in the list there is no update to version 0")
	public void shouldNotUpdateVersion0ActiveFromTodayWithFutureVersion() throws CloneNotSupportedException {
		List<Product> productsWithFutureVersionAndVersion0HavingStartDateToday = getProductsWithFutureVersionAndVersion0HavingStartDateToday();
		productRepository.saveAll(productsWithFutureVersionAndVersion0HavingStartDateToday);
		productVersionUpdaterService.updateCurrentVersionForFoodProducts();
		Product productInDb = productRepository.findById(productsWithFutureVersionAndVersion0HavingStartDateToday.get(0).getProductId()).get();
		Product expectedProduct = productsWithFutureVersionAndVersion0HavingStartDateToday.get(0);
		assertEquals(expectedProduct, productInDb);
	}

	@Test
	@DisplayName("If version-0 set currently is active till today, but has a future version in the list there is no update to version 0")
	public void shouldNotUpdateVersion0ActiveTillTodayWithFutureVersion() throws CloneNotSupportedException {
		List<Product> productsWithFutureVersionAndVersion0HavingEndDateToday = getProductsWithFutureVersionAndVersion0HavingEndDateToday();
		productRepository.saveAll(productsWithFutureVersionAndVersion0HavingEndDateToday);
		productVersionUpdaterService.updateCurrentVersionForFoodProducts();
		Product productInDb = productRepository.findById(productsWithFutureVersionAndVersion0HavingEndDateToday.get(0).getProductId()).get();
		Product expectedProduct = productsWithFutureVersionAndVersion0HavingEndDateToday.get(0);
		assertEquals(expectedProduct, productInDb);
	}
}