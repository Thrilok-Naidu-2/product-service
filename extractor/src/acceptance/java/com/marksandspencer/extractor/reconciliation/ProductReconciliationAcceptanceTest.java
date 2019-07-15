package com.marksandspencer.extractor.reconciliation;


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

import java.util.List;

import static com.marksandspencer.extractor.factory.ProductReconciliationFactory.getDeletedProducts;
import static com.marksandspencer.extractor.factory.ProductReconciliationFactory.getProduct_01;
import static com.marksandspencer.extractor.factory.ProductReconciliationFactory.getProduct_01_TimeStampUpdated;
import static com.marksandspencer.extractor.factory.ProductReconciliationFactory.getProduct_01_UpcRemoved;
import static com.marksandspencer.extractor.factory.ProductReconciliationFactory.getProduct_01_updated;
import static com.marksandspencer.extractor.factory.ProductReconciliationFactory.getReconciledDataForDeletedProduct;
import static com.marksandspencer.extractor.factory.ProductReconciliationFactory.getReconciledProduct_01;
import static com.marksandspencer.extractor.factory.ProductReconciliationFactory.getReconciledProduct_01_TimeStampUpdated;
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

		productReconcilationHandler.createReconciliationData(getProduct_01());
		ProductReconciliation reconciledProduct = productReconciliationRepository.findByProductId(getProduct_01().getProductId());

		Assertions.assertEquals(reconciledProduct.getProductId(), getReconciledProduct_01().getProductId());
		Assertions.assertEquals(reconciledProduct.getIdocsProcessed().size(), getReconciledProduct_01().getIdocsProcessed().size());
		Assertions.assertEquals(reconciledProduct.getIdocsProcessed().get(0).getIdocNumber(), getReconciledProduct_01().getIdocsProcessed().get(0).getIdocNumber());
		Assertions.assertEquals(reconciledProduct.getIdocsProcessed().get(0).getLastUpdatedSource(), getReconciledProduct_01().getIdocsProcessed().get(0).getLastUpdatedSource());


	}

	@Test
	public void testIfNewIdocIsAddedToExistingReconciliationData() {

		productReconciliationRepository.save(getReconciledProduct_01());

		productReconcilationHandler.createReconciliationData(getProduct_01_updated());
		ProductReconciliation reconciledProduct = productReconciliationRepository.findByProductId(getProduct_01_updated().getProductId());

		Assertions.assertEquals(reconciledProduct.getProductId(), getReconciledProduct_01().getProductId());
		Assertions.assertEquals(reconciledProduct.getIdocsProcessed().size(), getReconciledProduct_01_updated().getIdocsProcessed().size());
		Assertions.assertEquals(reconciledProduct.getIdocsProcessed().get(0).getIdocNumber(), getReconciledProduct_01_updated().getIdocsProcessed().get(0).getIdocNumber());
		Assertions.assertEquals(reconciledProduct.getIdocsProcessed().get(0).getLastUpdatedSource(), getReconciledProduct_01_updated().getIdocsProcessed().get(0).getLastUpdatedSource());


		Assertions.assertEquals(reconciledProduct.getIdocsProcessed().get(1).getIdocNumber(), getReconciledProduct_01_updated().getIdocsProcessed().get(1).getIdocNumber());
		Assertions.assertEquals(reconciledProduct.getIdocsProcessed().get(1).getLastUpdatedSource(), getReconciledProduct_01_updated().getIdocsProcessed().get(1).getLastUpdatedSource());

	}

	@Test
	public void testIfReconcilationDataIsStoredForProductWithStatus08() {

		productReconcilationHandler.parseProductForReconciliation(getDeletedProducts());

		List<ProductReconciliation> reconciledProducts = productReconciliationRepository.findAll();

		Assertions.assertEquals(reconciledProducts.get(0).getIdocsProcessed().size(), getReconciledDataForDeletedProduct().get(0).getIdocsProcessed().size());
		Assertions.assertEquals(reconciledProducts.get(0).getProductId(), getReconciledDataForDeletedProduct().get(0).getProductId());
		Assertions.assertEquals(reconciledProducts.get(0).getIdocsProcessed().get(0).getIdocNumber(), getReconciledDataForDeletedProduct().get(0).getIdocsProcessed().get(0).getIdocNumber());
		Assertions.assertEquals(reconciledProducts.get(0).getIdocsProcessed().get(0).getLastUpdatedSource(), getReconciledDataForDeletedProduct().get(0).getIdocsProcessed().get(0).getLastUpdatedSource());

		Assertions.assertEquals(reconciledProducts.get(1).getIdocsProcessed().size(), getReconciledDataForDeletedProduct().get(1).getIdocsProcessed().size());
		Assertions.assertEquals(reconciledProducts.get(1).getProductId(), getReconciledDataForDeletedProduct().get(1).getProductId());
		Assertions.assertEquals(reconciledProducts.get(1).getIdocsProcessed().get(0).getIdocNumber(), getReconciledDataForDeletedProduct().get(1).getIdocsProcessed().get(0).getIdocNumber());
		Assertions.assertEquals(reconciledProducts.get(1).getIdocsProcessed().get(0).getLastUpdatedSource(), getReconciledDataForDeletedProduct().get(1).getIdocsProcessed().get(0).getLastUpdatedSource());

	}

	@Test
	public void testIfTimeStampIsUpdatedForSameIdocPresent() {
		productReconciliationRepository.save(getReconciledProduct_01());

		productReconcilationHandler.createReconciliationData(getProduct_01_TimeStampUpdated());
		ProductReconciliation reconciledProduct = productReconciliationRepository.findByProductId(getProduct_01_updated().getProductId());

		Assertions.assertEquals(reconciledProduct.getProductId(), getReconciledProduct_01_TimeStampUpdated().getProductId());
		Assertions.assertEquals(reconciledProduct.getIdocsProcessed().size(), getReconciledProduct_01_TimeStampUpdated().getIdocsProcessed().size());
		Assertions.assertEquals(reconciledProduct.getIdocsProcessed().get(0).getIdocNumber(), getReconciledProduct_01_TimeStampUpdated().getIdocsProcessed().get(0).getIdocNumber());
		Assertions.assertEquals(reconciledProduct.getIdocsProcessed().get(0).getLastUpdatedSource(), getReconciledProduct_01_TimeStampUpdated().getIdocsProcessed().get(0).getLastUpdatedSource());

	}

	@Test
	public void testIfReconciliationDataIsStoredForProductsWithRemovedUpc() {
		productReconcilationHandler.createReconciliationData(getProduct_01_UpcRemoved());
		ProductReconciliation reconciledProduct = productReconciliationRepository.findByProductId(getProduct_01_UpcRemoved().getProductId());

		Assertions.assertEquals(reconciledProduct.getProductId(), getReconciledProduct_01().getProductId());
		Assertions.assertEquals(reconciledProduct.getIdocsProcessed().size(), getReconciledProduct_01().getIdocsProcessed().size());
		Assertions.assertEquals(reconciledProduct.getIdocsProcessed().get(0).getIdocNumber(), getReconciledProduct_01().getIdocsProcessed().get(0).getIdocNumber());
		Assertions.assertEquals(reconciledProduct.getIdocsProcessed().get(0).getLastUpdatedSource(), getReconciledProduct_01().getIdocsProcessed().get(0).getLastUpdatedSource());

	}


}
