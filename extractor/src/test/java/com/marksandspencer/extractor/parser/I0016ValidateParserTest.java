package com.marksandspencer.extractor.parser;

import com.github.fge.jsonschema.core.exceptions.ProcessingException;
import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.logging.LoggingConstants;
import com.marksandspencer.extractor.util.I0016MessageCreatorHelper;
import com.marksandspencer.helper.product.ValidationJsonUtils;
import org.junit.Test;

import java.io.IOException;
import java.util.ArrayList;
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
	 * These are the required attributes at the root level of the product.
	 *
	 * <p>"required": [
	 * "productId",
	 * "createdTimestamp",
	 * "productCategory",
	 * "parentProductId",
	 * "productType",
	 * "productDescriptions",
	 * "merchandiseCat",
	 * "hierarchyLevel8",
	 * "status"
	 * ]
	 *
	 * @throws IOException
	 * 		if cant load schema
	 * @throws ProcessingException
	 * 		if not proper json
	 */
	@Test
	public void testValidProductMissingRequiredAttrs() throws IOException, ProcessingException {
		final I0016Message sapMessage = I0016MessageCreatorHelper.createBareMinimumI0016Message();

//		These three fields are used to filter out products not to save
//		sapMessage.getPayload().getArticleHeader().setArticleCategory(null);
//		article.setCreationStatus(null);
//		article.setArticleNo(null);

		final I0016Message.Article article = sapMessage.getPayload().getArticleHeader().getArticle().get(0);
		// these fields we are setting as null to test that NotDefined is set.
		sapMessage.getHeader().setCreatedAt(null);
		sapMessage.getPayload().getArticleHeader().setParentArticleNo(null);
		sapMessage.getPayload().getArticleHeader().setArticleType(null);
		sapMessage.getPayload().getArticleHeader().setMerchandiseCat(null);
		article.setHierarchyLevel(null);

		// These are set to null to not distract the test
		article.setArticleDescription(null);
		article.setAssortmentListType(null);

		final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
		assertEquals(1, resultProductList.size());

		assertTrue(ValidationJsonUtils.getJsonValidationReport(resultProductList.get(0)).isSuccess());
		assertEquals(LoggingConstants.INSTANT_NOT_DEFINED, resultProductList.get(0).getCreatedTimestamp());
		assertEquals(LoggingConstants.STRING_NOT_DEFINED, resultProductList.get(0).getParentProductId());
		assertEquals(LoggingConstants.STRING_NOT_DEFINED, resultProductList.get(0).getMerchandiseCat());
		assertEquals(LoggingConstants.STRING_NOT_DEFINED, resultProductList.get(0).getHierarchyLevel8());
	}

	/*
	These objects all have required attributes inside them:
	* ProductDescription-textDescType,textDesc,textLanguage
	* DemandPlanning-country (Object only created if valid country)
	* Version-version (is a set value for now)
	* ProductLife-totalShelfLife,periodIndicator
		(Parser will only create object when there is a nonBlank TotalShelfLife attribute.
	     Additionally, period indicator has a default value rather than notDefined.)
	* Tax-country
	* (Tax)-OutputTax-outputTaxType,category,classification,
	* (Tax)-SplitTaxRate-categoryValue,classificationValue,percentage
	* StrokeDesc-language,description
	*/

	/**
	 * When a description is created then all attributes are required.
	 * Looking in the parser code, a description is only created when there is a non null articleDescription.
	 * We want to test that the minimum fields that make a description object set all required attributes.
	 * Therefore we will add an articleDescription.
	 * The parser code uses its own default values rather than any NotDefined constants.
	 *
	 * <p>The UOM based till descriptions have null checks before creating that object.
	 *
	 * @throws IOException
	 * 		if cant load schema
	 * @throws ProcessingException
	 * 		if not proper json
	 */
	@Test
	public void testValidProductMissingRequiredProdDescAttrs() throws IOException, ProcessingException {
		final I0016Message sapMessage = I0016MessageCreatorHelper.createBareMinimumI0016Message();
		final List<I0016Message.ArticleDescription> artDescList = new ArrayList<I0016Message.ArticleDescription>(1);
		final I0016Message.ArticleDescription artDesc = new I0016Message.ArticleDescription();
		artDesc.setArticleDesc("Any Desc");
		artDescList.add(artDesc);
		sapMessage.getPayload().getArticleHeader().getArticle().get(0).setArticleDescription(artDescList);

		final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
		assertEquals(1, resultProductList.get(0).getProductDescriptions().size());

		assertTrue(ValidationJsonUtils.getJsonValidationReport(resultProductList.get(0)).isSuccess());
	}

	/**
	 * Firstly, if there are no tax details we don't want to make a tax object with only country.
	 * Secondly, if there are any details at all we check the country is set.
	 *
	 * @throws IOException
	 * 		if cant load schema
	 * @throws ProcessingException
	 * 		if not proper json
	 */
	@Test
	public void testValidProductMissingRequiredTaxAttrs() throws IOException, ProcessingException {
		final I0016Message sapMessage = I0016MessageCreatorHelper.createBareMinimumI0016Message();
		final List<I0016Message.Tax> taxList = new ArrayList<I0016Message.Tax>(1);
		I0016Message.Tax tax = new I0016Message.Tax();
		tax.setDepCtryISO(null);
		taxList.add(tax);
		sapMessage.getPayload().getArticleHeader().getArticle().get(0).setTax(taxList);

		List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
		assertEquals(0, resultProductList.get(0).getTax().size());
		assertTrue(ValidationJsonUtils.getJsonValidationReport(resultProductList.get(0)).isSuccess());

		final List<I0016Message.Tax> taxList2 = new ArrayList<I0016Message.Tax>(1);
		tax.setInputTaxInd("1");
		taxList2.add(tax);
		sapMessage.getPayload().getArticleHeader().getArticle().get(0).setTax(taxList2);

		resultProductList = i0016UpdateParser.parseMessage(sapMessage);
		assertEquals(1, resultProductList.get(0).getTax().size());
		assertEquals(LoggingConstants.STRING_NOT_DEFINED, resultProductList.get(0).getTax().get(0).getCountry());

		assertTrue(ValidationJsonUtils.getJsonValidationReport(resultProductList.get(0)).isSuccess());
	}
}
