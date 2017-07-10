package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.Product;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class I0016UpdateParserTest {

	private static final String Y_STRING = "Y";

	private static final String N_STRING = "N";

	private static final String NON_EMPTY_STRING = "Description here";

	private static final String CREATION_STATUS_NOT_TO_SAVE = "08";

	private I0016UpdateParser i0016UpdateParser = new I0016UpdateParser();

	@Test
	public void checkOutletIsNFromEmpty() {
		final I0016Message sapMessage = createBareMinimumI0016Message();
		sapMessage.getPayload().getArticleHeader().getArticle().get(0).setaRMethodOutlets("");
		final List<Product> resultProductList = i0016UpdateParser.parse(sapMessage);
		assertTrue("Outlet product should be N instead of Y.", N_STRING.equals(resultProductList.get(0).getOutletProduct()));
	}

	@Test
	public void checkOutletIsNFromNull() {
		final I0016Message sapMessage = createBareMinimumI0016Message();
		sapMessage.getPayload().getArticleHeader().getArticle().get(0).setaRMethodOutlets(null);
		final List<Product> resultProductList = i0016UpdateParser.parse(sapMessage);
		assertTrue("Outlet product should be N instead Y.", N_STRING.equals(resultProductList.get(0).getOutletProduct()));
	}

	@Test
	public void checkOutletIsNFromNoField() {
		final I0016Message sapMessage = createBareMinimumI0016Message();
		final List<Product> resultProductList = i0016UpdateParser.parse(sapMessage);
		assertTrue("Outlet product should be N instead Y.", N_STRING.equals(resultProductList.get(0).getOutletProduct()));
	}

	@Test
	public void checkOutletIsYFromString() {
		final I0016Message sapMessage = createBareMinimumI0016Message();
		sapMessage.getPayload().getArticleHeader().getArticle().get(0).setaRMethodOutlets(NON_EMPTY_STRING);
		final List<Product> resultProductList = i0016UpdateParser.parse(sapMessage);
		assertTrue("Outlet product should be Y not N.", Y_STRING.equals(resultProductList.get(0).getOutletProduct()));
	}

	@Test
	public void checkOutletIsNandN() {
		final I0016Message sapMessage = createBareMinimumI0016Message();
		sapMessage.getPayload().getArticleHeader().getArticle().get(0).setaRMethodOutlets("");
		final I0016Message.Article article = createBareMinimumArticle();
		article.setaRMethodOutlets("");
		sapMessage.getPayload().getArticleHeader().getArticle().add(article);
		final List<Product> resultProductList = i0016UpdateParser.parse(sapMessage);
		assertTrue("Outlet product should be N not Y.", N_STRING.equals(resultProductList.get(0).getOutletProduct()));
		assertTrue("Outlet product should be N not Y.", N_STRING.equals(resultProductList.get(1).getOutletProduct()));
	}

	@Test
	public void checkOutletIsYandY() {
		final I0016Message sapMessage = createBareMinimumI0016Message();
		sapMessage.getPayload().getArticleHeader().getArticle().get(0).setaRMethodOutlets(NON_EMPTY_STRING);
		final I0016Message.Article article = createBareMinimumArticle();
		article.setaRMethodOutlets(NON_EMPTY_STRING);
		sapMessage.getPayload().getArticleHeader().getArticle().add(article);
		final List<Product> resultProductList = i0016UpdateParser.parse(sapMessage);
		assertTrue("Outlet product should be Y instead of N.", Y_STRING.equals(resultProductList.get(0).getOutletProduct()));
		assertTrue("Outlet product should be Y instead of N.", Y_STRING.equals(resultProductList.get(1).getOutletProduct()));
	}

	@Test
	public void checkOutletIsNandY() {
		final I0016Message sapMessage = createBareMinimumI0016Message();
		sapMessage.getPayload().getArticleHeader().getArticle().get(0).setaRMethodOutlets("");
		final I0016Message.Article article = createBareMinimumArticle();
		article.setaRMethodOutlets(NON_EMPTY_STRING);
		sapMessage.getPayload().getArticleHeader().getArticle().add(article);
		final List<Product> resultProductList = i0016UpdateParser.parse(sapMessage);
		assertTrue("Outlet product should be N not Y.", N_STRING.equals(resultProductList.get(0).getOutletProduct()));
		assertTrue("Outlet product should be Y instead of N.", Y_STRING.equals(resultProductList.get(1).getOutletProduct()));
	}

	@Test
	public void checkOutletIsYandN() {
		final I0016Message sapMessage = createBareMinimumI0016Message();
		sapMessage.getPayload().getArticleHeader().getArticle().get(0).setaRMethodOutlets(NON_EMPTY_STRING);
		final I0016Message.Article article = createBareMinimumArticle();
		sapMessage.getPayload().getArticleHeader().getArticle().add(article);
		final List<Product> resultProductList = i0016UpdateParser.parse(sapMessage);
		assertTrue("Outlet product should be Y not N.", Y_STRING.equals(resultProductList.get(0).getOutletProduct()));
		assertTrue("Outlet product should be N not Y.", N_STRING.equals(resultProductList.get(1).getOutletProduct()));
	}

	@Test
	public void checkWhitespaceIsRemovedFromColourCode() {
		final I0016Message sapMessage = createBareMinimumI0016Message();
		sapMessage.getPayload().getArticleHeader().getArticle().get(0).setaRMethodOutlets(NON_EMPTY_STRING);
		final I0016Message.Article article = createBareMinimumArticle();
		article.setColourCode(" Y0 ");
		sapMessage.getPayload().getArticleHeader().getArticle().add(article);
		final List<Product> resultProductList = i0016UpdateParser.parse(sapMessage);
		assertTrue("ColourCode should not have any whitespace.", "Y0".equals(resultProductList.get(1).getColourCode()));
	}

	@Test
	public void oneBarcodeExpected() {
		final I0016Message sapMessage = createBareMinimumI0016Message();
		final List<I0016Message.Uom> uomList = new ArrayList<>();
		final I0016Message.Uom uom = new I0016Message.Uom();
		final List<I0016Message.Ean> eanList = new ArrayList<>();
		final I0016Message.Ean ean = new I0016Message.Ean();
		ean.setIntlArticleNo("12345668");
		eanList.add(ean);
		uom.setEan(eanList);
		uomList.add(uom);
		sapMessage.getPayload().getArticleHeader().getArticle().get(0).setUomList(uomList);

		final List<Product> resultProductList = i0016UpdateParser.parse(sapMessage);
		assertEquals("Number of barcodes is not matching", 1, resultProductList.get(0).getBarcodes().size());
	}

	@Test
	public void multipleBarcodesNotExpected() {
		final I0016Message sapMessage = createBareMinimumI0016Message();
		final List<I0016Message.Uom> uomList = new ArrayList<>();
		final I0016Message.Uom uom = new I0016Message.Uom();
		final List<I0016Message.Ean> eanList = new ArrayList<>();
		final I0016Message.Ean ean = new I0016Message.Ean();
		ean.setIntlArticleNo("12345668");
		eanList.add(ean);
		eanList.add(ean);
		uom.setEan(eanList);
		uomList.add(uom);
		uomList.add(uom);
		sapMessage.getPayload().getArticleHeader().getArticle().get(0).setUomList(uomList);

		final List<Product> resultProductList = i0016UpdateParser.parse(sapMessage);
		assertEquals("Number of barcodes is not matching", 1, resultProductList.get(0).getBarcodes().size());
	}

	@Test
	public void multipleBarcodesOneExpected() {
		final I0016Message sapMessage = createBareMinimumI0016Message();
		final List<I0016Message.Uom> uomList = new ArrayList<>();
		final I0016Message.Uom uom = new I0016Message.Uom();
		final List<I0016Message.Ean> eanList = new ArrayList<>();
		final I0016Message.Ean ean = new I0016Message.Ean();
		ean.setIntlArticleNo("12345668");
		// This ean should not parse
		final I0016Message.Ean wrong_ean = new I0016Message.Ean();
		wrong_ean.setIntlArticleNo("1233");
		eanList.add(ean);
		eanList.add(wrong_ean);
		uom.setEan(eanList);
		uomList.add(uom);
		// This Uom has no EAN so should not be stored
		uomList.add(new I0016Message.Uom());
		sapMessage.getPayload().getArticleHeader().getArticle().get(0).setUomList(uomList);

		final List<Product> resultProductList = i0016UpdateParser.parse(sapMessage);
		assertEquals("Number of barcodes is not matching", 1, resultProductList.get(0).getBarcodes().size());
	}

	@Test
	public void uomDescriptions() {
		final I0016Message sapMessage = createBareMinimumI0016Message();
		final List<I0016Message.Uom> uomList = new ArrayList<>();
		final I0016Message.Uom uom = new I0016Message.Uom();
		uom.setUomName("EA");
		final I0016Message.UoMArtText uoMArtText = new I0016Message.UoMArtText();
		uoMArtText.setUoMArticleDesc("This is Till Desc");
		uom.setUoMArtText(uoMArtText);

		I0016Message.Ean ean = new I0016Message.Ean();
		ean.setIntlArticleNo("123456");
		List<I0016Message.Ean> eanList = new ArrayList<>();
		eanList.add(ean);
		uom.setEan(eanList);

		uomList.add(uom);
		sapMessage.getPayload().getArticleHeader().getArticle().get(0).setBaseUoM("EA");
		final I0016Message.ArticleDescription articleDescription = new I0016Message.ArticleDescription();
		articleDescription.setArticleDesc("This is Long Desc");
		sapMessage.getPayload().getArticleHeader().getArticle().get(0).setArticleDescription(articleDescription);
		sapMessage.getPayload().getArticleHeader().getArticle().get(0).setUomList(uomList);

		final List<Product> resultProductList = i0016UpdateParser.parse(sapMessage);
		assertTrue("This is Long Desc".equals(resultProductList.get(0).getProductDescriptions().get(0).getTextDesc()));
		assertTrue("LONG_DESCRIPTION".equals(resultProductList.get(0).getProductDescriptions().get(0).getTextDescType().value()));
		assertTrue("This is Till Desc".equals(resultProductList.get(0).getProductDescriptions().get(1).getTextDesc()));
		assertTrue("TILL_DESCRIPTION".equals(resultProductList.get(0).getProductDescriptions().get(1).getTextDescType().value()));
	}

	@Test
	public void shouldHaveTrueAlcoholIndicator() {
		final I0016Message sapMessage = createBareMinimumI0016Message();
		sapMessage.getPayload().getArticleHeader().getArticle().get(0).setAlcoholPercentage("4.4");
		final List<Product> resultProductList = i0016UpdateParser.parse(sapMessage);
		assertTrue(resultProductList.get(0).getProductRestrictions().getAlcoholIndicator());
	}

	@Test
	public void shouldHaveFalseAlcoholIndicator() {
		final I0016Message sapMessage = createBareMinimumI0016Message();
		sapMessage.getPayload().getArticleHeader().getArticle().get(0).setAlcoholPercentage("0.0");
		final List<Product> resultProductList = i0016UpdateParser.parse(sapMessage);
		assertFalse(resultProductList.get(0).getProductRestrictions().getAlcoholIndicator());
	}

	@Test
	public void upcBarcodeShouldGiveUpcType() {
		final I0016Message sapMessage = createBareMinimumI0016Message();
		sapMessage.getPayload().getArticleHeader().getArticle().get(0).setUomList(createUomList());
		final List<Product> resultProductList = i0016UpdateParser.parse(sapMessage);
		assertTrue("Barcode type is not matching the inputted barcode", "12345678".equals(resultProductList.get(0).getBarcodes().get(Product.BarcodeType.UPC)));
	}

	@Test
	public void eanBarcodeShouldGiveEanType() {
		final I0016Message sapMessage = createBareMinimumI0016Message();
		final List<I0016Message.Uom> list = createUomList();
		list.get(0).getEan().get(0).setIntlArticleNo("1231231231231");
		sapMessage.getPayload().getArticleHeader().getArticle().get(0).setUomList(list);
		final List<Product> resultProductList = i0016UpdateParser.parse(sapMessage);
		assertTrue("Barcode type is not matching the inputted barcode", "1231231231231".equals(resultProductList.get(0).getBarcodes().get(Product.BarcodeType.EAN13)));
	}

	@Test
	public void shouldParseProductWithExpectedAttributes() {
		final I0016Message sapMessage = createBareMinimumI0016Message();
		final List<Product> resultProductList = i0016UpdateParser.parse(sapMessage);
		assertEquals(1, resultProductList.size());
	}

	@Test
	public void shouldNotParseProductWithCreationStatusNotToSave() {
		final I0016Message sapMessage = createBareMinimumI0016Message();
		sapMessage.getPayload().getArticleHeader().getArticle().get(0).setCreationStatus(CREATION_STATUS_NOT_TO_SAVE);
		final List<Product> resultProductList = i0016UpdateParser.parse(sapMessage);
		assertEquals(0, resultProductList.size());
	}

	@Test
	public void shouldNotParseProductWithoutUom() {
		final I0016Message sapMessage = createBareMinimumI0016Message();
		sapMessage.getPayload().getArticleHeader().getArticle().get(0).setUomList(Collections.emptyList());
		final List<Product> resultProductList = i0016UpdateParser.parse(sapMessage);
		assertEquals(0, resultProductList.size());
	}

	@Test
	public void shouldNotParseProductWithIntlArticleNo() {
		final I0016Message sapMessage = createBareMinimumI0016Message();
		sapMessage.getPayload().getArticleHeader().getArticle().get(0).getUomList().get(0).getEan().get(0).setIntlArticleNo(null);
		final List<Product> resultProductList = i0016UpdateParser.parse(sapMessage);
		assertEquals(0, resultProductList.size());
	}

	private I0016Message createBareMinimumI0016Message() {
		final I0016Message message = new I0016Message();
		final I0016Message.Payload payload = new I0016Message.Payload();
		final I0016Message.ArticleHeader articleHeader = new I0016Message.ArticleHeader();
		final List<I0016Message.Article> articleList = new ArrayList<>();
		final I0016Message.Article article = createBareMinimumArticle();
		articleList.add(article);
		articleHeader.setArticle(articleList);
		payload.setArticleHeader(articleHeader);
		message.setPayload(payload);
		return message;
	}

	private I0016Message.Article createBareMinimumArticle() {
		final I0016Message.Article article = new I0016Message.Article();
		article.setArticleCategory("02");
		article.setCreationStatus("05");
		article.setUomList(createUomList());
		article.setHierarchyLevel(new ArrayList<>());
		return article;
	}

	private List<I0016Message.Uom> createUomList() {
		final List<I0016Message.Uom> uomList = new ArrayList<>();
		final I0016Message.Uom uom = new I0016Message.Uom();
		final I0016Message.Ean ean = new I0016Message.Ean();
		ean.setIntlArticleNo("12345678");
		uom.setEan(Arrays.asList(ean));
		uomList.add(uom);
		return uomList;
	}
}