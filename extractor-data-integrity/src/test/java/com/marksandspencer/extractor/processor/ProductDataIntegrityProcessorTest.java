package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.factory.DataIntegrityResultFactory;
import com.marksandspencer.extractor.repository.ProductReconciliationRepository;
import com.marksandspencer.extractor.util.I0882MessageCreator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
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


@ExtendWith(SpringExtension.class)
@SpringBootTest
@DirtiesContext
@ActiveProfiles("acceptanceTest")
@ComponentScan(basePackages = "com.marksandspencer.extractor.processor.ProductDataIntegrityProcessor")
@EmbeddedKafka
@TestPropertySource(properties = {"kafka.bootstrap-server=${spring.embedded.kafka.brokers}"})
public class ProductDataIntegrityProcessorTest {

	@Autowired
	private DataIntegrityProcessor dataIntegrityProcessor;

	@Autowired
	private ProductReconciliationRepository productReconciliationRepository;

	@Autowired
	public EmbeddedKafkaBroker embeddedKafka;

	public static I0882Message productMessage;

	public static I0882Message.MdInterface mdInterface;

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
	public void testDataIntegrityResult() {

		productReconciliationRepository.saveAll(DataIntegrityResultFactory.createReconciliationData());

		productMessage = I0882MessageCreator.createBareMinimumI0882MessageForI0016();
		mdInterface = I0882MessageCreator.getMdInterface(productMessage, 0);

		DataIntegrityResult dataIntegrityResult = dataIntegrityProcessor.getDataIntegrityResult(mdInterface);

		Assertions.assertEquals(5, dataIntegrityResult.getiDocCountInMongo());
		Assertions.assertEquals(9371, dataIntegrityResult.getiDocCountInSap());
		Assertions.assertEquals(33, dataIntegrityResult.getAdditionalIDocsInSap().size());

		Assertions.assertEquals(16, dataIntegrityResult.getVarArticleCountInSap());
		Assertions.assertEquals(5, dataIntegrityResult.getVarArticleCountInMongo());
		Assertions.assertEquals(11, dataIntegrityResult.getAdditionalVarArticlesInSap().size());

		Assertions.assertEquals(35, dataIntegrityResult.getSingleOrSSArticleCountInSap());
		Assertions.assertEquals(4, dataIntegrityResult.getSingleOrSSArticleCountInMongo());
		Assertions.assertEquals(31, dataIntegrityResult.getAdditionalSingleOrSSArticlesInSap().size());

	}
}