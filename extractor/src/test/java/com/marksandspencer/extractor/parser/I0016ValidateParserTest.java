package com.marksandspencer.extractor.parser;

import com.github.fge.jsonschema.core.exceptions.ProcessingException;
import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.Tax;
import com.marksandspencer.extractor.util.I0016MessageCreatorHelper;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import com.marksandspencer.utils.logging.LoggingConstants;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.junit.Before;
import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static junit.framework.TestCase.assertFalse;
import static junit.framework.TestCase.assertTrue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class I0016ValidateParserTest {

	private ValidationJsonUtils validationJsonUtils = new ValidationJsonUtils("resource:/contract/raml/responses/product.schema.json#/properties/product");

	private I0016UpdateParser i0016UpdateParser = new I0016UpdateParser();

	@Before
	public void setUp() {
		ReflectionTestUtils.setField(i0016UpdateParser, "commonUtils", new CommonUtils());
	}

	@Test
	public void testValidatedProduct() throws IOException, ProcessingException {
		final I0016Message sapMessage = I0016MessageCreatorHelper.createBareMinimumI0016Message();
		final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
		assertTrue(validationJsonUtils.getJsonValidationReport(resultProductList.get(0)).isSuccess());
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
	 * "assortmentListType",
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
		article.setAssortmentListType(null);

		// These are set to null to not distract the test
		article.setArticleDescription(null);

		final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
		assertEquals(1, resultProductList.size());

		assertEquals(LoggingConstants.INSTANT_NOT_DEFINED, resultProductList.get(0).getCreatedTimestamp());
		assertEquals(LoggingConstants.STRING_NOT_DEFINED, resultProductList.get(0).getParentProductId());
		assertEquals(LoggingConstants.STRING_NOT_DEFINED, resultProductList.get(0).getMerchandiseCat());
		assertEquals(LoggingConstants.STRING_NOT_DEFINED, resultProductList.get(0).getHierarchyLevel8());
		assertEquals(LoggingConstants.STRING_NOT_DEFINED, resultProductList.get(0).getAssortmentListType().value());
		assertTrue(validationJsonUtils.getJsonValidationReport(resultProductList.get(0)).isSuccess());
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
		final I0016Message.ArticleDescription artDesc = new I0016Message.ArticleDescription();
		artDesc.setArticleDesc("Any Desc");
		sapMessage.getPayload().getArticleHeader().getArticle().get(0).setArticleDescription(Collections.singletonList(artDesc));

		final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
		assertEquals(1, resultProductList.get(0).getProductDescriptions().size());

		assertTrue(validationJsonUtils.getJsonValidationReport(resultProductList.get(0)).isSuccess());
	}

	/**
	 * Firstly, if there are no tax details we don't want to make a tax object with only country.
	 * Secondly, if there are any details at all we check the country is set with ND.
	 *
	 * @throws IOException
	 * 		if cant load schema
	 * @throws ProcessingException
	 * 		if not proper json
	 */
	@Test
	public void testValidProductMissingRequiredTaxAttrs() throws IOException, ProcessingException {
		final I0016Message sapMessage = I0016MessageCreatorHelper.createBareMinimumI0016Message();
		final I0016Message.Tax tax = new I0016Message.Tax();
		tax.setDepCtryISO(null);
		sapMessage.getPayload().getArticleHeader().getArticle().get(0).setTax(Collections.singletonList(tax));

		List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
		assertEquals(0, resultProductList.get(0).getTax().size());
		assertTrue(validationJsonUtils.getJsonValidationReport(resultProductList.get(0)).isSuccess());

		tax.setInputTaxInd("1");
		sapMessage.getPayload().getArticleHeader().getArticle().get(0).setTax(Collections.singletonList(tax));

		resultProductList = i0016UpdateParser.parseMessage(sapMessage);
		assertEquals(1, resultProductList.get(0).getTax().size());
		assertEquals(LoggingConstants.STRING_SHORT_NOT_DEFINED, resultProductList.get(0).getTax().get(0).getCountry());

		assertTrue(validationJsonUtils.getJsonValidationReport(resultProductList.get(0)).isSuccess());
	}

	/**
	 * A OutputTax object has 3 required attributes.
	 * Will need at least category attribute present to enforce the creation of the object.
	 * The type attribute is default set in the code.
	 *
	 * @throws IOException
	 * 		if cant load schema
	 * @throws ProcessingException
	 * 		if not proper json
	 */
	@Test
	public void testValidProductMissingRequiredOutputTaxAttrs() throws IOException, ProcessingException {
		final I0016Message sapMessage = I0016MessageCreatorHelper.createBareMinimumI0016Message();
		final I0016Message.Tax tax = new I0016Message.Tax();
		tax.setOutputTaxCat1("1");
		sapMessage.getPayload().getArticleHeader().getArticle().get(0).setTax(Collections.singletonList(tax));

		List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
		assertEquals(1, resultProductList.get(0).getTax().size());

		final List<Tax.OutputTax> outputTax = resultProductList.get(0).getTax().get(0).getOutputTax();
		assertEquals(1, outputTax.size());

		assertEquals(LoggingConstants.STRING_SHORT_NOT_DEFINED, outputTax.get(0).getClassification());
		assertNotNull(outputTax.get(0).getOutputTaxType());
		assertTrue(validationJsonUtils.getJsonValidationReport(resultProductList.get(0)).isSuccess());
	}

	/**
	 * A OutputTax object has 3 required attributes.
	 * Will need at least category attribute present to enforce the creation of the object.
	 * The type attribute is default set in the code.
	 *
	 * @throws IOException
	 * 		if cant load schema
	 * @throws ProcessingException
	 * 		if not proper json
	 */
	@Test
	public void testValidProductMissingRequiredSplitTaxAttrs() throws IOException, ProcessingException {
		final I0016Message sapMessage = I0016MessageCreatorHelper.createBareMinimumI0016Message();
		final I0016Message.Tax tax = new I0016Message.Tax();
		final I0016Message.SplitRateTax splitRateTax = new I0016Message.SplitRateTax();
		splitRateTax.setTaxCategory("1");
		tax.setSplitRateTax(Collections.singletonList(splitRateTax));
		sapMessage.getPayload().getArticleHeader().getArticle().get(0).setTax(Collections.singletonList(tax));

		List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
		assertEquals(1, resultProductList.get(0).getTax().size());

		List<Tax.SplitTaxRate> splitTaxList = resultProductList.get(0).getTax().get(0).getSplitTaxRate();
		assertEquals(1, splitTaxList.size());

		assertEquals(LoggingConstants.STRING_SHORT_NOT_DEFINED, splitTaxList.get(0).getClassificationValue());
		assertEquals(LoggingConstants.DOUBLE_NOT_DEFINED, splitTaxList.get(0).getPercentage(), 0);
		assertTrue(validationJsonUtils.getJsonValidationReport(resultProductList.get(0)).isSuccess());

		final I0016Message.SplitRateTax splitRateTax2 = new I0016Message.SplitRateTax();
		splitRateTax2.setTaxClassification("1");
		tax.setSplitRateTax(Collections.singletonList(splitRateTax2));
		sapMessage.getPayload().getArticleHeader().getArticle().get(0).setTax(Collections.singletonList(tax));

		resultProductList = i0016UpdateParser.parseMessage(sapMessage);
		assertEquals(1, resultProductList.get(0).getTax().size());

		splitTaxList = resultProductList.get(0).getTax().get(0).getSplitTaxRate();
		assertEquals(1, splitTaxList.size());

		assertEquals(LoggingConstants.STRING_SHORT_NOT_DEFINED, splitTaxList.get(0).getCategoryValue());
		assertEquals(LoggingConstants.DOUBLE_NOT_DEFINED, splitTaxList.get(0).getPercentage(), 0);
		assertTrue(validationJsonUtils.getJsonValidationReport(resultProductList.get(0)).isSuccess());
	}

	/**
	 * When a stroke description is created then all attributes are required.
	 * Looking in the parser code, a description is only tried out when there is a non null UoM List and text.
	 * Therefore we will add a basic UoM.
	 * The object is then only created if either of its attributes are non null - therefore we have two use cases.
	 * The parser code uses its own default values rather than any NotDefined constants.
	 *
	 *
	 * @throws IOException
	 * 		if cant load schema
	 * @throws ProcessingException
	 * 		if not proper json
	 */
	@Test
	public void testValidProductMissingRequiredStrokeDescAttrs() throws IOException, ProcessingException {
		final I0016Message sapMessage = I0016MessageCreatorHelper.createBareMinimumI0016Message();
		final I0016Message.Uom uom = sapMessage.getPayload().getArticleHeader().getArticle().get(0).getUomList().get(0);
		// These have to match for the parser to process
		uom.setUomName("EA");
		uom.getEan().get(0).setIntlArticleNoCat("");
		sapMessage.getPayload().getArticleHeader().getArticle().get(0).setBaseUoM("EA");
		sapMessage.getPayload().getArticleHeader().getArticle().get(0).setArticleDescription(Collections.singletonList(new I0016Message.ArticleDescription()));
		final I0016Message.UoMArtText uomArtText = new I0016Message.UoMArtText();
		// Has to be non null to be processed
		uomArtText.setUoMArticleDesc("");
		uom.setUoMArtText(uomArtText);
		sapMessage.getPayload().getArticleHeader().getArticle().get(0).setUomList(Collections.singletonList(uom));

		final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
		assertEquals(1, resultProductList.size());
		assertEquals(1, resultProductList.get(0).getStrokeDesc().size());

		// default is currently EN
		assertEquals("EN", resultProductList.get(0).getStrokeDesc().get(0).getLanguage());
		assertEquals(LoggingConstants.STRING_NOT_DEFINED, resultProductList.get(0).getStrokeDesc().get(0).getDescription());
		assertTrue(validationJsonUtils.getJsonValidationReport(resultProductList.get(0)).isSuccess());
	}


	/**
	 * Test that Product Restrictions required rules a being met.
	 *
	 *
	 * @throws IOException if cant load schema
	 * @throws ProcessingException if not proper json
	 */
	@Test
	public void testValidationOfProductWhenMissingRequiredProductRestrictionsAttribute() throws IOException, ProcessingException {

		final I0016Message sapMessage = I0016MessageCreatorHelper.createBareMinimumI0016Message();
		final List<I0016Message.DemandPlanningAndAgeRestriction> ageRestrictionList = new ArrayList<>();
		final I0016Message.DemandPlanningAndAgeRestriction ageRestriction = new I0016Message.DemandPlanningAndAgeRestriction();
		ageRestriction.setCountry("Z102");

		ageRestrictionList.add(ageRestriction);

		sapMessage.getPayload().getArticleHeader().getArticle().get(0).setDemandPlanningAndAgeRestriction(ageRestrictionList);

		List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);

		assertEquals(1, resultProductList.get(0).getProductRestrictions().getAgeRestriction().size());

		assertFalse(validationJsonUtils.getJsonValidationReport(resultProductList.get(0)).isSuccess());

		ageRestriction.setAgeRestrictionCode("18");

		resultProductList = i0016UpdateParser.parseMessage(sapMessage);

		assertEquals(1, resultProductList.get(0).getProductRestrictions().getAgeRestriction().size());

		assertTrue(validationJsonUtils.getJsonValidationReport(resultProductList.get(0)).isSuccess());

	}
}
