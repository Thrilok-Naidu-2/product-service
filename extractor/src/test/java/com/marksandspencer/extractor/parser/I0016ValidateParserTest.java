package com.marksandspencer.extractor.parser;

import com.github.fge.jsonschema.core.exceptions.ProcessingException;
import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.logging.LoggingConstants;
import com.marksandspencer.extractor.util.I0016MessageCreatorHelper;
import com.marksandspencer.helper.product.ValidationJsonUtils;
import org.junit.Test;

import java.io.IOException;
import java.util.List;

import static junit.framework.TestCase.assertTrue;
import static org.junit.Assert.assertEquals;

public class I0016ValidateParserTest {

	private I0016UpdateParser i0016UpdateParser = new I0016UpdateParser();

	@Test
	public void testValidatedProduct() throws IOException, ProcessingException {
		final I0016Message sapMessage = I0016MessageCreatorHelper.createBareMinimumI0016Message();
		final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
		assertTrue(ValidationJsonUtils.getJsonValidationReport(resultProductList.get(0)).isSuccess());
	}

	/**
	 * "required": [
	 "productId",
	 "createdTimestamp",
	 "productCategory",
	 "parentProductId",
	 "productType",
	 "productDescriptions",
	 "merchandiseCat",
	 "hierarchyLevel8",
	 "status"
	 ]
	 *
	 * @throws IOException
	 * @throws ProcessingException
	 */

	@Test
	public void testValidProductMissingRequiredAttrs() throws IOException, ProcessingException {
		final I0016Message sapMessage = I0016MessageCreatorHelper.createBareMinimumI0016Message();

//		These four fields are used to filter out products not to save
//		sapMessage.getPayload().getArticleHeader().setArticleCategory(null);
//		sapMessage.getPayload().getArticleHeader().setArticleType(null);
//		article.setCreationStatus(null);
//		article.setArticleNo(null);

		final I0016Message.Article article = sapMessage.getPayload().getArticleHeader().getArticle().get(0);
		sapMessage.getHeader().setCreatedAt(null);
		sapMessage.getPayload().getArticleHeader().setParentArticleNo(null);
		sapMessage.getPayload().getArticleHeader().setMerchandiseCat(null);
		article.setHierarchyLevel(null);

		article.setArticleDescription(null);
		article.setAssortmentListType(null);
		final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
		assertEquals(1, resultProductList.size());
		assertTrue(ValidationJsonUtils.getJsonValidationReport(resultProductList.get(0)).isSuccess());
		assertEquals(LoggingConstants.INSTANT_NOT_DEFINED, resultProductList.get(0).getCreatedTimestamp());
		assertEquals(LoggingConstants.STRING_NOT_DEFINED, resultProductList.get(0).getParentProductId());
		assertEquals(LoggingConstants.STRING_NOT_DEFINED, resultProductList.get(0).getMerchandiseCat());
	}
}
