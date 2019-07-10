package com.marksandspencer.extractor.reconciliation;


import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.reconciliation.ProductReconciliation;
import com.marksandspencer.extractor.handler.ProductReconcilationHandler;
import com.marksandspencer.extractor.repository.ProductReconciliationRepository;
import com.marksandspencer.extractor.repository.ProductRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static com.marksandspencer.extractor.factory.ProductReconciliationFactory.getProduct_01;
import static com.marksandspencer.extractor.factory.ProductReconciliationFactory.getProduct_01_updated;
import static com.marksandspencer.extractor.factory.ProductReconciliationFactory.getReconciledProduct_01;
import static com.marksandspencer.extractor.factory.ProductReconciliationFactory.getReconciledProduct_01_updated;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("acceptanceTest")
@DirtiesContext
@EmbeddedKafka(topics = {"sample-topic"})
@TestPropertySource(properties = {"kafka.bootstrap-server=${spring.embedded.kafka.brokers}", "kafka.referenceDataDeltaEvent.enabled=false"})
public class ProductReconciliationAcceptanceTest {

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private ProductReconciliationRepository productReconciliationRepository;

	@Autowired
	private ProductReconcilationHandler productReconcilationHandler;

	@BeforeAll
	public static void setUpBeforeClass() {
		System.setProperty("appender", "logstashConsoleAppender");
		System.setProperty("elasticSearchUrl", "");
	}

	@AfterEach
	public void tearUp() {
		productRepository.deleteAll();
		productReconciliationRepository.deleteAll();
	}

	@Test
	public void testIfReconciliationDataIsStoredForNewProduct() {
		Product product = getProduct_01();
		productReconcilationHandler.createReconciliationData(product);
		ProductReconciliation reconciledProduct = productReconciliationRepository.findByProductId(product.getProductId());
		Assertions.assertEquals(reconciledProduct.getProductId(), getReconciledProduct_01().getProductId());
		Assertions.assertEquals(reconciledProduct.getIdocsProcessed().size(), getReconciledProduct_01().getIdocsProcessed().size());
		Assertions.assertEquals(reconciledProduct.getIdocsProcessed().get(0).getIdocNumber(), getReconciledProduct_01().getIdocsProcessed().get(0).getIdocNumber());

	}

	@Test
	public void testIfNewIdocIsAddedForExistingProduct() {
		productReconciliationRepository.save(getReconciledProduct_01());
		Product product = getProduct_01_updated();
		productReconcilationHandler.createReconciliationData(product);
		ProductReconciliation reconciledProduct = productReconciliationRepository.findByProductId(product.getProductId());
		Assertions.assertEquals(reconciledProduct.getProductId(), getReconciledProduct_01().getProductId());
		Assertions.assertEquals(reconciledProduct.getIdocsProcessed().size(), getReconciledProduct_01_updated().getIdocsProcessed().size());
		Assertions.assertEquals(reconciledProduct.getIdocsProcessed().get(0).getIdocNumber(), getReconciledProduct_01_updated().getIdocsProcessed().get(0).getIdocNumber());
		Assertions.assertEquals(reconciledProduct.getIdocsProcessed().get(1).getIdocNumber(), getReconciledProduct_01_updated().getIdocsProcessed().get(1).getIdocNumber());
	}


}
