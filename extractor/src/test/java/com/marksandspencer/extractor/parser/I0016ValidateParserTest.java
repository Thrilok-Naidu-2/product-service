package com.marksandspencer.extractor.parser;

import com.github.fge.jsonschema.core.exceptions.ProcessingException;
import com.github.fge.jsonschema.core.report.ProcessingReport;
import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.ProductEnums;
import com.marksandspencer.extractor.domain.persistence.Tax;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.extractor.service.ReferenceDataService;
import com.marksandspencer.extractor.util.I0016MessageCreator;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import com.marksandspencer.utils.logging.LoggingConstants;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

public class I0016ValidateParserTest {

	private ValidationJsonUtils validationJsonUtils = new ValidationJsonUtils("resource:/contract/raml/responses/product.schema.json#/properties/product");

	private I0016UpdateParser i0016UpdateParser;

	private final ProductRepository productRepository = mock(ProductRepository.class);

	@Mock
	private ReferenceDataService referenceDataService;

	@BeforeEach
	public void setUp() {
		i0016UpdateParser = new I0016UpdateParser(new CommonUtils(), referenceDataService);
		i0016UpdateParser.setProductRepository(productRepository);
	}

	@Test
	public void testValidatedProduct() throws IOException, ProcessingException {
		final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
		final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
		final ProcessingReport result = validationJsonUtils.getJsonValidationReport(resultProductList.get(0));
		assertEquals(1, resultProductList.size());
		assertTrue(result.isSuccess(), getReportResponse(result));

	}

	/**
	 * These are the required attributes at the root level of the product.
	 *
	 * <p>"required": [
	 * "productId",
	 * "lastUpdatedSource",
	 * "productCategory",
	 * "parentProductId",
	 * "productType",
	 * "assortmentListType",
	 * "PriceBandCategoryDesc",
	 * "productDescriptions",
	 * "merchandiseCat",
	 * "hierarchyLevel8",
	 * "status",
	 * "tax",
	 * "hierarchies"
	 * ]
	 *
	 * @throws IOException
	 * 		if cant load schema
	 * @throws ProcessingException
	 * 		if not proper json
	 */
	@Test
	public void testValidProductMissingRequiredAttrs() throws IOException, ProcessingException {
		final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();

		// these fields we are setting as null to test that NotDefined is set.
		I0016Message.Header header = sapMessage.getHeader();
		header.setCreatedAt(null);
		header.setMessageId(null);

		I0016Message.IntegrationExtension integrationExtension = header.getIntegrationExtension();
		integrationExtension.setiDocNum(null);

		I0016Message.ArticleHeader articleHeader = sapMessage.getPayload().getArticleHeader();
		articleHeader.setParentArticleNo(null);
		articleHeader.setArticleType(null);
		articleHeader.setMerchandiseCat(null);

		final I0016Message.Article article = articleHeader.getArticles().get(0);
		article.setHierarchyLevel(null);
		article.setAssortmentListType(null);
		article.setPriceBandCategoryDesc(null);
		article.setCreatedOn(null);

		final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
		assertEquals(1, resultProductList.size());

		Product product = resultProductList.get(0);
		assertEquals(LoggingConstants.INSTANT_NOT_DEFINED, product.getLastUpdatedSource());
		assertEquals(LoggingConstants.STRING_NOT_DEFINED, product.getMessageId());
		assertEquals(LoggingConstants.STRING_NOT_DEFINED, product.getSourceTransactionId());
		assertEquals(LoggingConstants.LOCAL_DATE_NOT_DEFINED, product.getCreatedOn());
		assertEquals(LoggingConstants.STRING_NOT_DEFINED, product.getParentProductId());
		assertEquals(LoggingConstants.STRING_NOT_DEFINED, product.getMerchandiseCat());
		assertEquals(LoggingConstants.STRING_NOT_DEFINED, product.getHierarchyLevel8());
		assertEquals(LoggingConstants.STRING_NOT_DEFINED, product.getAssortmentListType().value());
		assertEquals(LoggingConstants.STRING_NOT_DEFINED, product.getHierarchies().getMerchandising());
		assertEquals(LoggingConstants.STRING_NOT_DEFINED, product.getHierarchies().getProduct());

		final ProcessingReport result = validationJsonUtils.getJsonValidationReport(product);
		assertTrue(result.isSuccess(), getReportResponse(result));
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
		final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
		final I0016Message.ArticleDescription artDesc = new I0016Message.ArticleDescription();
		artDesc.setArticleDesc("Any Desc");
		sapMessage.getPayload().getArticleHeader().getArticles().get(0).setArticleDescription(Collections.singletonList(artDesc));

		final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
		assertEquals(1, resultProductList.get(0).getProductDescriptions().size());

		final ProcessingReport result = validationJsonUtils.getJsonValidationReport(resultProductList.get(0));
		assertTrue(result.isSuccess(), getReportResponse(result));
	}

	@Test
	public void testValidProductMissingRequiredProdShortDescAttrs() throws IOException, ProcessingException {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final I0016Message.Uom uom = sapMessage.getPayload().getArticleHeader().getArticles().get(0).getUomList().get(0);

        final I0016Message.UoMArtText uomArtText = new I0016Message.UoMArtText();
        // Has to be non null to be processed
        uomArtText.setUoMArticleDesc("");
        uomArtText.setTextId("02");
		final List<I0016Message.UoMArtText> uomArtTextList = new ArrayList<>();
		uomArtTextList.add(uomArtText);
        uom.setUoMArtTextList(uomArtTextList);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setUomList(Collections.singletonList(uom));

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertEquals(1, resultProductList.size());
        assertEquals(2, resultProductList.get(0).getProductDescriptions().size());

        // default is currently EN
        assertEquals("EN", resultProductList.get(0).getProductDescriptions().get(1).getTextLanguage());
        assertEquals(ProductEnums.TextDescType.TILL, resultProductList.get(0).getProductDescriptions().get(1).getTextDescType());
        assertEquals(LoggingConstants.STRING_NOT_DEFINED, resultProductList.get(0).getProductDescriptions().get(1).getTextDesc());

        final ProcessingReport result = validationJsonUtils.getJsonValidationReport(resultProductList.get(0));
        assertTrue(result.isSuccess(), getReportResponse(result));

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
		final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
		final I0016Message.Tax tax = new I0016Message.Tax();
		tax.setDepCtryISO(null);
		sapMessage.getPayload().getArticleHeader().getArticles().get(0).setTax(Collections.singletonList(tax));

		List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
		assertEquals(0, resultProductList.get(0).getTax().size());

		ProcessingReport result = validationJsonUtils.getJsonValidationReport(resultProductList.get(0));
		assertFalse(result.isSuccess(), getReportResponse(result));

		tax.setInputTaxInd("1");
		tax.setOutputTaxClass1("s");
		tax.setOutputTaxCat1("s");
		sapMessage.getPayload().getArticleHeader().getArticles().get(0).setTax(Collections.singletonList(tax));

		resultProductList = i0016UpdateParser.parseMessage(sapMessage);
		assertEquals(1, resultProductList.get(0).getTax().size());
		assertEquals(LoggingConstants.STRING_SHORT_NOT_DEFINED, resultProductList.get(0).getTax().get(0).getCountry());

		result = validationJsonUtils.getJsonValidationReport(resultProductList.get(0));
		assertTrue(result.isSuccess(), getReportResponse(result));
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
		final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
		final I0016Message.Tax tax = new I0016Message.Tax();
		tax.setOutputTaxCat1("1");
		sapMessage.getPayload().getArticleHeader().getArticles().get(0).setTax(Collections.singletonList(tax));

		List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
		assertEquals(1, resultProductList.get(0).getTax().size());

		final List<Tax.OutputTax> outputTax = resultProductList.get(0).getTax().get(0).getOutputTax();
		assertEquals(1, outputTax.size());

		assertEquals(LoggingConstants.STRING_SHORT_NOT_DEFINED, outputTax.get(0).getClassification());
		assertNotNull(outputTax.get(0).getOutputTaxType());

		final ProcessingReport result = validationJsonUtils.getJsonValidationReport(resultProductList.get(0));
		assertTrue(result.isSuccess(), getReportResponse(result));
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
		final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
		final I0016Message.Tax tax = new I0016Message.Tax();
		final I0016Message.SplitRateTax splitRateTax = new I0016Message.SplitRateTax();
		splitRateTax.setTaxCategory("1");
		tax.setSplitRateTax(Collections.singletonList(splitRateTax));
		sapMessage.getPayload().getArticleHeader().getArticles().get(0).setTax(Collections.singletonList(tax));

		List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
		assertEquals(1, resultProductList.get(0).getTax().size());

		List<Tax.SplitTaxRate> splitTaxList = resultProductList.get(0).getTax().get(0).getSplitTaxRate();
		assertEquals(1, splitTaxList.size());

		assertEquals(LoggingConstants.STRING_SHORT_NOT_DEFINED, splitTaxList.get(0).getClassificationValue());
		assertEquals(LoggingConstants.DOUBLE_NOT_DEFINED, splitTaxList.get(0).getPercentage(), 0.1);

		ProcessingReport result = validationJsonUtils.getJsonValidationReport(resultProductList.get(0));
		assertTrue(result.isSuccess(), getReportResponse(result));

		final I0016Message.SplitRateTax splitRateTax2 = new I0016Message.SplitRateTax();
		splitRateTax2.setTaxClassification("1");
		tax.setSplitRateTax(Collections.singletonList(splitRateTax2));
		sapMessage.getPayload().getArticleHeader().getArticles().get(0).setTax(Collections.singletonList(tax));

		resultProductList = i0016UpdateParser.parseMessage(sapMessage);
		assertEquals(1, resultProductList.get(0).getTax().size());

		splitTaxList = resultProductList.get(0).getTax().get(0).getSplitTaxRate();
		assertEquals(1, splitTaxList.size());

		assertEquals(LoggingConstants.STRING_SHORT_NOT_DEFINED, splitTaxList.get(0).getCategoryValue());
		assertEquals(LoggingConstants.DOUBLE_NOT_DEFINED, splitTaxList.get(0).getPercentage(), 0.1);

		result = validationJsonUtils.getJsonValidationReport(resultProductList.get(0));
		assertTrue(result.isSuccess(), getReportResponse(result));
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
		final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
		final I0016Message.Uom uom = sapMessage.getPayload().getArticleHeader().getArticles().get(0).getUomList().get(0);
		// These have to match for the parser to process
		uom.setUomName("EA");
		uom.getEan().get(0).setIntlArticleNoCat("");
		sapMessage.getPayload().getArticleHeader().getArticles().get(0).setBaseUoM("EA");
		sapMessage.getPayload().getArticleHeader().getArticles().get(0).setArticleDescription(Collections.singletonList(new I0016Message.ArticleDescription()));
		final I0016Message.UoMArtText uomArtText = new I0016Message.UoMArtText();
		// Has to be non null to be processed
		uomArtText.setUoMArticleDesc("");
		uomArtText.setTextId("02");
		final List<I0016Message.UoMArtText> uomArtTextList = new ArrayList<>();
		uomArtTextList.add(uomArtText);
		uom.setUoMArtTextList(uomArtTextList);
		sapMessage.getPayload().getArticleHeader().getArticles().get(0).setUomList(Collections.singletonList(uom));
		sapMessage.getPayload().getArticleHeader().getArticles().get(0).setContentUnitISO("GRM");

		final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
		assertEquals(1, resultProductList.size());
		assertEquals(1, resultProductList.get(0).getStrokeDesc().size());

		// default is currently EN
		assertEquals("EN", resultProductList.get(0).getStrokeDesc().get(0).getLanguage());
		assertEquals(LoggingConstants.STRING_NOT_DEFINED, resultProductList.get(0).getStrokeDesc().get(0).getDescription());

		final ProcessingReport result = validationJsonUtils.getJsonValidationReport(resultProductList.get(0));
		assertTrue(result.isSuccess(), getReportResponse(result));
	}

	private String getReportResponse(final ProcessingReport result) {
		final String[] resultString = {""};

		result.iterator().forEachRemaining(processingMessage -> resultString[0] = resultString[0].concat(processingMessage.getMessage().concat("\n")));

		return resultString[0];
	}
}
