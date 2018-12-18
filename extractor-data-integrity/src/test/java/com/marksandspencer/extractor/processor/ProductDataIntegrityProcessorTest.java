package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.projection.ProductIdWithCategory;
import com.marksandspencer.extractor.domain.projection.SourceTransactionIdCount;
import com.marksandspencer.extractor.factory.DataIntegrityResultFactory;
import com.marksandspencer.extractor.factory.ProductFactory;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.extractor.util.I0882MessageCreator;
import com.marksandspencer.helper.product.DataReconciliationHelper;
import org.junit.BeforeClass;
import org.junit.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ProductDataIntegrityProcessorTest {

	private final ProductRepository productRepository = mock(ProductRepository.class);

	DataIntegrityProcessor productDataIntegrityProcessor = new ProductDataIntegrityProcessor(productRepository);

	final List<DataIntegrityResult> defaultDataIntegrityResultsList = DataIntegrityResultFactory.createDataIntegrityResultsList();

	final List<SourceTransactionIdCount> sourceTransactionIdCountList = DataIntegrityResultFactory.getSourceTransactionIdCounts();

	final List<ProductIdWithCategory> fullProductList = ProductFactory.getProductIdWithCategoryList();


	public static I0882Message productMessage;

	public static I0882Message locationMessage;

	public static I0882Message.MdInterface mdInterface;

	public static final Instant startTime = DataReconciliationHelper.getInstantForDateTime("04.07.2018 00:00:00", "dd.MM.yyyy HH:mm:ss");

	public static final Instant endTime = DataReconciliationHelper.getInstantForDateTime("04.07.2018 01:00:00", "dd.MM.yyyy HH:mm:ss");

	public static List<String> iDocsListFromSap = new ArrayList<>();

	@BeforeClass
	public static void getMessage() {

		productMessage = I0882MessageCreator.createBareMinimumI0882MessageForI0016();
		locationMessage = I0882MessageCreator.createBareMinimumI0882MessageForI0006();
		mdInterface = I0882MessageCreator.getMdInterface(productMessage, 0);

	}

	@Test
	public void testGetDataIntegrityResult() throws Exception {

		when(productRepository.findSourceTransactionIdsBetweenDates(any(Instant.class), any(Instant.class), any(List.class))).thenReturn(sourceTransactionIdCountList);
		when(productRepository.findProductByLastUpdatedSourceBetweenAndSourceTransactionIdIn(any(Instant.class), any(Instant.class), any(List.class))).thenReturn(fullProductList);

		DataIntegrityResult dataIntegrityResult = productDataIntegrityProcessor.getDataIntegrityResult(mdInterface, startTime, endTime);

		assertEquals(4, dataIntegrityResult.getiDocCountInMongo());
		assertEquals(9371, dataIntegrityResult.getiDocCountInSap());
		assertEquals(1, dataIntegrityResult.getAdditionalIDocsInMongo().size());
		assertEquals(35, dataIntegrityResult.getAdditionalIDocsInSap().size());

		assertEquals(18961, dataIntegrityResult.getVarArticleCountInSap());
		assertEquals(4, dataIntegrityResult.getVarArticleCountInMongo());
		assertEquals(3, dataIntegrityResult.getAdditionalVarArticlesInMongo().size());
		assertEquals(15, dataIntegrityResult.getAdditionalVarArticlesInSap().size());

		assertEquals(6222, dataIntegrityResult.getSingleOrSSArticleCountInSap());
		assertEquals(4, dataIntegrityResult.getSingleOrSSArticleCountInMongo());
		assertEquals(2, dataIntegrityResult.getAdditionalSingleOrSSArticlesInMongo().size());
		assertEquals(33, dataIntegrityResult.getAdditionalSingleOrSSArticlesInSap().size());

	}
}
