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
import static com.marksandspencer.extractor.factory.ProductFactory.getProductsWithIncorrectVersion0;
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
	ProductRepository productRepository;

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
	public void shouldUpdateVersionForFoodProductsWithIncorrectVersion0() {
		List<Product> productsWithIncorrectVersion0 = getProductsWithIncorrectVersion0();
		productRepository.saveAll(productsWithIncorrectVersion0);
		productVersionUpdaterService.updateCurrentVersionForFoodProducts();
		Product productInDb = productRepository.findById(productsWithIncorrectVersion0.get(0).getProductId()).get();
		Product expectedProduct = getProductsWithCorrectVersion0().get(0);
		assertEquals(expectedProduct, productInDb);
	}

	@Test
	@DisplayName("If there is no version-0 set currently, then version 0 should be updated to the version is currently active")
	public void shouldUpdateVersionForFoodProductsWithNoVersion0() {
		List<Product> productsWithNoVersion0 = getProductsWithNoVersion0();
		productRepository.saveAll(productsWithNoVersion0);
		productVersionUpdaterService.updateCurrentVersionForFoodProducts();
		Product productInDb = productRepository.findById(productsWithNoVersion0.get(0).getProductId()).get();
		Product expectedProduct = getProductsWithCorrectVersion0().get(0);
		assertEquals(expectedProduct, productInDb);
	}

	@Test
	@DisplayName("If version-0 set currently has an end date that is in the past and there is no currently active version, then version-0 should be removed")
	public void shouldRemoveVersion0ForFoodProductsIfNoCurrentVersionExists() {
		List<Product> productsWithNoCurrentVersion = getProductsWithNoCurrentVersion();
		productRepository.saveAll(productsWithNoCurrentVersion);
		productVersionUpdaterService.updateCurrentVersionForFoodProducts();
		Product productInDb = productRepository.findById(productsWithNoCurrentVersion.get(0).getProductId()).get();
		Product expectedProduct = getProductsWithVersion0Removed().get(0);
		assertEquals(expectedProduct, productInDb);
	}
}