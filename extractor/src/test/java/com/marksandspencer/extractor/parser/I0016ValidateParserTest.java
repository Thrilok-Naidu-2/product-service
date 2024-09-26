package com.marksandspencer.extractor.parser;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.ProductEnums;
import com.marksandspencer.extractor.domain.persistence.Tax;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.extractor.service.ReferenceDataService;
import com.marksandspencer.extractor.util.I0016MessageCreator;
import com.marksandspencer.utils.json.util.JsonValidationUtils;
import com.marksandspencer.utils.logging.LoggingConstants;
import com.marksandspencer.utils.xstream.CommonUtils;
import com.networknt.schema.ValidationMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class I0016ValidateParserTest {

    private final JsonValidationUtils jsonValidationUtils = new JsonValidationUtils("contract/raml/responses", new ObjectMapper());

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
    void testValidatedProduct() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        Set<ValidationMessage> jsonValidationMessageSet = jsonValidationUtils.validateObjectAgainstSchema(resultProductList.get(0), "product.schema.json#/properties/product");
        assertEquals(1, resultProductList.size());
        assertTrue(jsonValidationMessageSet.isEmpty(), getReportResponse(jsonValidationMessageSet));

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
     */
    @Test
    void testValidProductMissingRequiredAttrs() {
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

        final Set<ValidationMessage> jsonValidationMessageSet = jsonValidationUtils.validateObjectAgainstSchema(product, "product.schema.json#/properties/product");
        assertTrue(jsonValidationMessageSet.isEmpty(), getReportResponse(jsonValidationMessageSet));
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
     * Looking in the parser code, a description is only created when there is a non-null articleDescription.
     * We want to test that the minimum fields that make a description object set all required attributes.
     * Therefore, we will add an articleDescription.
     * The parser code uses its own default values rather than any NotDefined constants.
     *
     * <p>The UOM based till descriptions have null checks before creating that object.
     *
     */
    @Test
    void testValidProductMissingRequiredProdDescAttrs() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final I0016Message.ArticleDescription artDesc = new I0016Message.ArticleDescription();
        artDesc.setArticleDesc("Any Desc");
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setArticleDescription(Collections.singletonList(artDesc));

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertEquals(1, resultProductList.get(0).getProductDescriptions().size());

        final Set<ValidationMessage> jsonValidationMessageSet = jsonValidationUtils.validateObjectAgainstSchema(resultProductList.get(0), "product.schema.json#/properties/product");
        assertTrue(jsonValidationMessageSet.isEmpty(), getReportResponse(jsonValidationMessageSet));
    }

    @Test
    void testValidProductMissingRequiredProdShortDescAttrs() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final I0016Message.Uom uom = sapMessage.getPayload().getArticleHeader().getArticles().get(0).getUomList().get(0);

        final I0016Message.UoMArtText uomArtText = new I0016Message.UoMArtText();
        // Has to be non-null to be processed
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

        final Set<ValidationMessage> jsonValidationMessageSet = jsonValidationUtils.validateObjectAgainstSchema(resultProductList.get(0), "product.schema.json#/properties/product");
        assertTrue(jsonValidationMessageSet.isEmpty(), getReportResponse(jsonValidationMessageSet));

    }


    /**
     * Firstly, if there are no tax details we don't want to make a tax object with only country.
     * Secondly, if there are any details at all we check the country is set with ND.
     *
     */
    @Test
    void testValidProductMissingRequiredTaxAttrs() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final I0016Message.Tax tax = new I0016Message.Tax();
        tax.setDepCtryISO(null);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setTax(Collections.singletonList(tax));

        List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertEquals(0, resultProductList.get(0).getTax().size());


        final Set<ValidationMessage> jsonValidationMessageSet1 = jsonValidationUtils.validateObjectAgainstSchema(resultProductList.get(0), "product.schema.json#/properties/product");
        assertFalse(jsonValidationMessageSet1.isEmpty(), getReportResponse(jsonValidationMessageSet1));


        tax.setInputTaxInd("1");
        tax.setOutputTaxClass1("s");
        tax.setOutputTaxCat1("s");
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setTax(Collections.singletonList(tax));

        resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertEquals(1, resultProductList.get(0).getTax().size());
        assertEquals(LoggingConstants.STRING_SHORT_NOT_DEFINED, resultProductList.get(0).getTax().get(0).getCountry());

        final Set<ValidationMessage> jsonValidationMessageSet2 = jsonValidationUtils.validateObjectAgainstSchema(resultProductList.get(0), "product.schema.json#/properties/product");
        assertTrue(jsonValidationMessageSet2.isEmpty(), getReportResponse(jsonValidationMessageSet2));
    }

    /**
     * A OutputTax object has 3 required attributes.
     * Will need at least category attribute present to enforce the creation of the object.
     * The type attribute is default set in the code.
     *
     */
    @Test
    void testValidProductMissingRequiredOutputTaxAttrs() {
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


        final Set<ValidationMessage> jsonValidationMessageSet = jsonValidationUtils.validateObjectAgainstSchema(resultProductList.get(0), "product.schema.json#/properties/product");
        assertTrue(jsonValidationMessageSet.isEmpty(), getReportResponse(jsonValidationMessageSet));
    }

    /**
     * A OutputTax object has 3 required attributes.
     * Will need at least category attribute present to enforce the creation of the object.
     * The type attribute is default set in the code.
     *
     */
    @Test
    void testValidProductMissingRequiredSplitTaxAttrs() {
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

        final Set<ValidationMessage> jsonValidationMessageSet = jsonValidationUtils.validateObjectAgainstSchema(resultProductList.get(0), "product.schema.json#/properties/product");
        assertTrue(jsonValidationMessageSet.isEmpty(), getReportResponse(jsonValidationMessageSet));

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

        final Set<ValidationMessage> jsonValidationMessageSet2 = jsonValidationUtils.validateObjectAgainstSchema(resultProductList.get(0), "product.schema.json#/properties/product");
        assertTrue(jsonValidationMessageSet.isEmpty(), getReportResponse(jsonValidationMessageSet2));
    }

    /**
     * When a stroke description is created then all attributes are required.
     * Looking in the parser code, a description is only tried out when there is a non-null UoM List and text.
     * Therefore, we will add a basic UoM.
     * The object is then only created if either of its attributes are non-null - Therefore, we have two use cases.
     * The parser code uses its own default values rather than any NotDefined constants.
     *
     *
     */
    @Test
    void testValidProductMissingRequiredStrokeDescAttrs() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final I0016Message.Uom uom = sapMessage.getPayload().getArticleHeader().getArticles().get(0).getUomList().get(0);
        // These have to match for the parser to process
        uom.setUomName("EA");
        uom.getEan().get(0).setIntlArticleNoCat("");
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setBaseUoM("EA");
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setArticleDescription(Collections.singletonList(new I0016Message.ArticleDescription()));
        final I0016Message.UoMArtText uomArtText = new I0016Message.UoMArtText();
        // Has to be non-null to be processed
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

        final Set<ValidationMessage> jsonValidationMessageSet = jsonValidationUtils.validateObjectAgainstSchema(resultProductList.get(0), "product.schema.json#/properties/product");
        assertTrue(jsonValidationMessageSet.isEmpty(), getReportResponse(jsonValidationMessageSet));
    }

    private String getReportResponse(final Set<ValidationMessage> result) {
        final String[] resultString = {""};

        result.iterator().forEachRemaining(processingMessage -> resultString[0] = resultString[0].concat(processingMessage.getMessage().concat("\n")));

        return resultString[0];
    }
}
