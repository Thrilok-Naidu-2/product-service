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
		I0016Message.Article article = message.getPayload().getArticleHeader().getArticles().get(0);
		productReconcilationHandler.createReconciliationData(article, message);
		Optional<ProductReconciliation> actualReconciledProduct = productReconciliationRepository.findById(article.getArticleNo());

		Assertions.assertEquals(ProductReconciliationFactory.getReconciledProduct_01().getProductId(), actualReconciledProduct.get().getProductId());
		Assertions.assertEquals(ProductReconciliationFactory.getReconciledProduct_01().getLastUpdatedSource(), actualReconciledProduct.get().getLastUpdatedSource());
		Assertions.assertEquals(ProductReconciliationFactory.getReconciledProduct_01().getIdocsProcessed().get(0).getIdocNumber(), actualReconciledProduct.get().getIdocsProcessed().get(0).getIdocNumber());
		Assertions.assertEquals(ProductReconciliationFactory.getReconciledProduct_01().getIdocsProcessed().get(0).getMessageId(), actualReconciledProduct.get().getIdocsProcessed().get(0).getMessageId());
	}

	@Test
	@DisplayName("Check if new idoc is added to existing list of idocs for a product")
	public void testIfNewIdocIsAdded() {
		productReconciliationRepository.save(ProductReconciliationFactory.getReconciledProduct_01());
		I0016Message message = I0016MessageCreator.createBareMinimumI0016MessageForReconciliationWithNewIdoc();
		I0016Message.Article article = message.getPayload().getArticleHeader().getArticles().get(0);
		productReconcilationHandler.createReconciliationData(article, message);
		Optional<ProductReconciliation> actualReconciledProduct = productReconciliationRepository.findById(article.getArticleNo());

		Assertions.assertEquals(ProductReconciliationFactory.getReconciledProduct_01_updated().getProductId(), actualReconciledProduct.get().getProductId());
		Assertions.assertEquals(ProductReconciliationFactory.getReconciledProduct_01_updated().getLastUpdatedSource(), actualReconciledProduct.get().getLastUpdatedSource());
		Assertions.assertEquals(ProductReconciliationFactory.getReconciledProduct_01_updated().getIdocsProcessed().get(0).getIdocNumber(), actualReconciledProduct.get().getIdocsProcessed().get(0).getIdocNumber());
		Assertions.assertEquals(ProductReconciliationFactory.getReconciledProduct_01_updated().getIdocsProcessed().get(0).getMessageId(), actualReconciledProduct.get().getIdocsProcessed().get(0).getMessageId());

		Assertions.assertEquals(ProductReconciliationFactory.getReconciledProduct_01_updated().getIdocsProcessed().get(1).getIdocNumber(), actualReconciledProduct.get().getIdocsProcessed().get(1).getIdocNumber());
		Assertions.assertEquals(ProductReconciliationFactory.getReconciledProduct_01_updated().getIdocsProcessed().get(1).getMessageId(), actualReconciledProduct.get().getIdocsProcessed().get(1).getMessageId());
	}

	@Test
	@DisplayName("check if same idoc is updated")
	public void testIfSameIdocIsUpdated() {
		productReconciliationRepository.save(ProductReconciliationFactory.getReconciledProduct_01());
		I0016Message message = I0016MessageCreator.createBareMinimumMessageForReconciliationWithMessageIdUpdated();
		I0016Message.Article article = message.getPayload().getArticleHeader().getArticles().get(0);
		productReconcilationHandler.createReconciliationData(article, message);
		Optional<ProductReconciliation> actualReconciledProduct = productReconciliationRepository.findById(article.getArticleNo());

		Assertions.assertEquals(ProductReconciliationFactory.getReconciledProduct_newMessageId().getProductId(), actualReconciledProduct.get().getProductId());
		Assertions.assertEquals(ProductReconciliationFactory.getReconciledProduct_newMessageId().getLastUpdatedSource(), actualReconciledProduct.get().getLastUpdatedSource());
		Assertions.assertEquals(ProductReconciliationFactory.getReconciledProduct_newMessageId().getIdocsProcessed().get(0).getIdocNumber(), actualReconciledProduct.get().getIdocsProcessed().get(0).getIdocNumber());
		Assertions.assertEquals(ProductReconciliationFactory.getReconciledProduct_newMessageId().getIdocsProcessed().get(0).getMessageId(), actualReconciledProduct.get().getIdocsProcessed().get(0).getMessageId());
	}

}
