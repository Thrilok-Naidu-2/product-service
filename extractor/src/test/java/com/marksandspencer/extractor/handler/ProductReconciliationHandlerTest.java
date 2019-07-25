package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.reconciliation.ProductReconciliation;
import com.marksandspencer.extractor.factory.ProductReconciliationFactory;
import com.marksandspencer.extractor.repository.ProductReconciliationRepository;
import com.marksandspencer.extractor.util.I0016MessageCreator;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;
import java.util.Optional;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@ActiveProfiles("test")
@DirtiesContext
@ComponentScan(basePackages = "com.marksandspencer.extractor.handler.ProductReconcilationHandler")
@EmbeddedKafka
@TestPropertySource(properties = {"kafka.bootstrap-server=${spring.embedded.kafka.brokers}"})
public class ProductReconciliationHandlerTest {

	@Autowired
	private ProductReconcilationHandler productReconcilationHandler;

	@Autowired
	private ProductReconciliationRepository productReconciliationRepository;

	@Autowired
	private CommonUtils commonUtils;

	@Autowired
	public EmbeddedKafkaBroker embeddedKafka;

	@BeforeAll
	public static void setUpBeforeClass() {
		System.setProperty("appender", "logstashConsoleAppender");
		System.setProperty("elasticSearchUrl", "");
	}

	@AfterEach
	public void tearUp() {
		productReconciliationRepository.deleteAll();
	}

	@Test
	@DisplayName("Check if new reconciliation data is created when there is no existing reconciliation data")
	public void testIfNewReconciliationDataIsAdded() {
		I0016Message message = I0016MessageCreator.createBareMinimumI0016MessageForReconciliation();
		List<I0016Message.Article> article = message.getPayload().getArticleHeader().getArticles();
		productReconcilationHandler.createReconciliationData(article, message);

		Optional<ProductReconciliation> actualReconciledProduct = productReconciliationRepository.findById("0000000011600593");

		Assertions.assertEquals(ProductReconciliationFactory.getReconciledProduct().getIdocNumber(), actualReconciledProduct.get().getIdocNumber());
		Assertions.assertEquals(ProductReconciliationFactory.getReconciledProduct().getMessageId(), actualReconciledProduct.get().getMessageId());
		Assertions.assertEquals(ProductReconciliationFactory.getReconciledProduct().getLastUpdatedSource(), actualReconciledProduct.get().getLastUpdatedSource());
		Assertions.assertEquals(ProductReconciliationFactory.getReconciledProduct().getArticlesProcessed().get(0).getProductId(), actualReconciledProduct.get().getArticlesProcessed().get(0).getProductId());
		Assertions.assertEquals(ProductReconciliationFactory.getReconciledProduct().getArticlesProcessed().get(0).getProductCategory(), actualReconciledProduct.get().getArticlesProcessed().get(0).getProductCategory());
	}

	@Test
	@DisplayName("check if new Idoc is added to the reconciliation data")
	public void testIfNewIdocIsAdded() {

		productReconciliationRepository.save(ProductReconciliationFactory.getReconciledProduct());

		I0016Message message = I0016MessageCreator.createBareMinimumI0016MessageForReconciliationWithNewIdoc();
		List<I0016Message.Article> article = message.getPayload().getArticleHeader().getArticles();
		productReconcilationHandler.createReconciliationData(article, message);

		List<ProductReconciliation> actualReconciledProducts = productReconciliationRepository.findAll();

		Assertions.assertEquals(ProductReconciliationFactory.getListOfReconciledProduct().get(0).getIdocNumber(), actualReconciledProducts.get(0).getIdocNumber());
		Assertions.assertEquals(ProductReconciliationFactory.getListOfReconciledProduct().get(0).getMessageId(), actualReconciledProducts.get(0).getMessageId());
		Assertions.assertEquals(ProductReconciliationFactory.getListOfReconciledProduct().get(0).getLastUpdatedSource(), actualReconciledProducts.get(0).getLastUpdatedSource());
		Assertions.assertEquals(ProductReconciliationFactory.getListOfReconciledProduct().get(0).getArticlesProcessed().get(0).getProductId(), actualReconciledProducts.get(0).getArticlesProcessed().get(0).getProductId());
		Assertions.assertEquals(ProductReconciliationFactory.getListOfReconciledProduct().get(0).getArticlesProcessed().get(0).getProductCategory(), actualReconciledProducts.get(0).getArticlesProcessed().get(0).getProductCategory());

		Assertions.assertEquals(ProductReconciliationFactory.getListOfReconciledProduct().get(1).getIdocNumber(), actualReconciledProducts.get(1).getIdocNumber());
		Assertions.assertEquals(ProductReconciliationFactory.getListOfReconciledProduct().get(1).getMessageId(), actualReconciledProducts.get(1).getMessageId());
		Assertions.assertEquals(ProductReconciliationFactory.getListOfReconciledProduct().get(1).getLastUpdatedSource(), actualReconciledProducts.get(1).getLastUpdatedSource());
		Assertions.assertEquals(ProductReconciliationFactory.getListOfReconciledProduct().get(1).getArticlesProcessed().get(0).getProductId(), actualReconciledProducts.get(1).getArticlesProcessed().get(0).getProductId());
		Assertions.assertEquals(ProductReconciliationFactory.getListOfReconciledProduct().get(1).getArticlesProcessed().get(0).getProductCategory(), actualReconciledProducts.get(1).getArticlesProcessed().get(0).getProductCategory());

	}
}
