package com.marksandspencer.extractor.parser;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.kafka.ProductConstants;
import com.marksandspencer.extractor.domain.persistence.Colour;
import com.marksandspencer.extractor.domain.persistence.DeliveryMethodEnums;
import com.marksandspencer.extractor.domain.persistence.LegacySize;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.ProductEnums;
import com.marksandspencer.extractor.domain.persistence.ProductGroups;
import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import com.marksandspencer.extractor.domain.persistence.StoreDisplaySales;
import com.marksandspencer.extractor.domain.persistence.Tariffs;
import com.marksandspencer.extractor.domain.persistence.Tax;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeDescription;
import com.marksandspencer.extractor.enums.BomUnitQuantityEnum;
import com.marksandspencer.extractor.enums.HazardousMaterialDescriptionEnum;
import com.marksandspencer.extractor.enums.RecordTypeDescriptionEnum;
import com.marksandspencer.extractor.enums.RecordTypeEnum;
import com.marksandspencer.extractor.factory.ProductFactory;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.extractor.service.ReferenceDataService;
import com.marksandspencer.extractor.util.I0016MessageCreator;
import com.marksandspencer.utils.logging.LoggingConstants;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.hamcrest.collection.IsEmptyCollection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.LoggerFactory;

import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Month;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static com.marksandspencer.utils.logging.LoggingConstants.INSTANT_NOT_DEFINED;
import static com.marksandspencer.utils.logging.LoggingConstants.LOCAL_DATE_NOT_DEFINED;
import static java.util.Arrays.asList;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class I0016UpdateParserTest {

    private static final String Y_STRING = "Y";

    private static final String
            N_STRING = "N";

    private static final String NON_EMPTY_STRING = "Description here";

    private static final String CREATION_STATUS_NOT_TO_SAVE = "00";

    private static final String CREATION_STATUS_08 = "08";

    private static final String OUTLET_PRODUCT_SHOULD_BE_N_INSTEAD_OF_Y = "Outlet product should be N instead of Y.";

    private static final String OUTLET_PRODUCT_SHOULD_BE_Y_INSTEAD_OF_N = "Outlet product should be Y instead of N.";

    public static final String ARTICLE_NO = "12345668";

    private final String barcodeShort = "12345";

    private final String barcodeMed = "12345678";

    private final String barcodeLong = "1231231231231";

    private final String barcodeUpcA = "182289010021";

    private I0016UpdateParser i0016UpdateParser;

    private static final String A_R_METHOD_OUTLET = "1";

    private static final String Z1 = "Z1";

    private static final String EA = "EA";

    private static final String ONE_AS_STRING = "1";

    private static final String TWO_AS_STRING = "2";

    private static final String THREE_AS_STRING = "3";

    private static final String FOUR_AS_STRING = "4";

    private static final String FIVE_AS_STRING = "5";

    private static final String SIX_AS_STRING = "6";

    private static final String SEVEN_AS_STRING = "7";

    private static final String STRING_NOT_DEFINED = "NotDefined";

    private static final String DIS = "DIS";

    private static final String SAMPLE_STROKE_DESCRIPTION = "1136  PANA PTX60 H/THEA";

    private static final String PACK_ID = "000000898DIS";

    private static final String PRODUCT_ID = "000000898";

    private static final String EMPTY_STRING = "";

    private static final String SERVICE_WARRANTY_NOT_APPLICABLE = "00";

    private static final String COUPON_NOT_ACCEPTED = "01";

    private static final String LANGUAGE_EN = "EN";

    private static final String LANGUAGE_FR = "FR";

    private static final String PRIMARY_SIZE_RANGE_CODE = "A6";

    private static final String PRIMARY_SIZE_DESC_ID = "73";

    private static final String SECONDARY_SIZE_RANGE_CODE = "91";

    private static final String SECONDARY_SIZE_DESC_ID = "01";

    private static final String SIZE_DESC_1 = "32A";

    private static final String SIZE_DESC_2 = "32B";

    private static final String SIZE_DESC_ID_1 = "000073";

    private static final String SIZE_DESC_ID_2 = "000074";

    private static final String SIZE_INDEX = "05";

    private static final String SIZE_POSITION = "08";

    private static final int SIZE_POSITION_REF_DATA = 8;

    private static final String COLOUR_DESC_1 = "BLACK";

    private static final String COLOUR_DESC_2 = "BLUE";

    private static final String COLOUR_CODE = "Y0";

    private static final String COLOUR_ID1 = "ID1";

    private static final String COLOUR_ID2 = "ID2";

    private static final String DEMAND_PLANNING_SALES_PROFILE = "2519";

    private static final String DEMAND_PLANNING_SALES_PROFILE_DESC = "WINES & DRINKS";

    private static final String HIERARCHY_ID = "MS";

    private static final String HIERARCHY_LEVEL = "08";

    private static final String HIERARCHY_NODE = "G8-T0441V";

    private static final String EXPECTED_HIERARCHIES_PRODUCT = "G8-T0441V";

    private static final String SITE = "Z102";

    private static final String START_DATE = "20130927";

    private static final String START_DATE1 = "20120927";

    private static final String START_DATE2 = "20210928";

    private static final String FUTURE_START_DATE = "20300927";

    private static final String FUTURE_END_DATE = "20400927";

    private static final String END_DATE = "20250927";

    private static final String END_DATE1 = "20210930";

    private static final String ARTICLE_NUMBER = "123456";

    private static final LocalDate REPSTART_DATE = LocalDate.of(2013, Month.SEPTEMBER, 27);

    private static final LocalDate REPSTART_DATE1 = LocalDate.of(2012, Month.SEPTEMBER, 27);

    private static final Date REPSTART_FUTURE_DATE = Date.from(Instant.now().plus(1, ChronoUnit.DAYS));

    private static final LocalDate REPEND_DATE = LocalDate.of(2025, Month.SEPTEMBER, 27);

    private static final LocalDate REPEND_DATE2 = LocalDate.of(2018, Month.SEPTEMBER, 27);

    private static final LocalDate REPEND_DATE3 = LocalDate.of(2021, Month.SEPTEMBER, 28);

    private static final String CONTENT_UNIT = "contentUnitISO";

    private static final String BASE_UOM = "KG";

    private static final String LITRE = "L";

    private static final String SUPPLYCHAIN_TYPE = "F02";

    private static final String HAZARDOUS_MATERIAL_NO = "3164";

    private static final String ZERO_TWO_AS_STRING = "02";

    private final ProductRepository productRepository = mock(ProductRepository.class);

    @Mock
    ReferenceDataService referenceDataService;


    @BeforeEach
    public void setUp() {
        i0016UpdateParser = new I0016UpdateParser(new CommonUtils(), referenceDataService);
        i0016UpdateParser.setProductRepository(productRepository);
    }

    @Test
    public void checkDeliveryType() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setaRMethodOutlets("");
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertTrue(N_STRING.equals(resultProductList.get(0).getOutletProduct()), OUTLET_PRODUCT_SHOULD_BE_N_INSTEAD_OF_Y);
    }

    @Test
    public void checkOutletIsNFromEmpty() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setaRMethodOutlets("");
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertTrue(N_STRING.equals(resultProductList.get(0).getOutletProduct()), OUTLET_PRODUCT_SHOULD_BE_N_INSTEAD_OF_Y);
    }

    @Test
    public void checkOutletIsNFromNull() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setaRMethodOutlets(null);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertTrue(N_STRING.equals(resultProductList.get(0).getOutletProduct()), OUTLET_PRODUCT_SHOULD_BE_N_INSTEAD_OF_Y);
    }

    @Test
    public void checkOutletIsNFromNoField() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertTrue(N_STRING.equals(resultProductList.get(0).getOutletProduct()), OUTLET_PRODUCT_SHOULD_BE_N_INSTEAD_OF_Y);
    }

    @Test
    public void checkOutletIsNFromWhiteSpace() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setaRMethodOutlets(" ");
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertTrue(N_STRING.equals(resultProductList.get(0).getOutletProduct()), OUTLET_PRODUCT_SHOULD_BE_N_INSTEAD_OF_Y);
    }

    @Test
    public void checkOutletIsNFromRandomString() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setaRMethodOutlets(NON_EMPTY_STRING);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertTrue(N_STRING.equals(resultProductList.get(0).getOutletProduct()), OUTLET_PRODUCT_SHOULD_BE_N_INSTEAD_OF_Y);
    }

    @Test
    public void checkOutletIsNFrom0String() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setaRMethodOutlets("0");
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertTrue(N_STRING.equals(resultProductList.get(0).getOutletProduct()), OUTLET_PRODUCT_SHOULD_BE_N_INSTEAD_OF_Y);
    }

    @Test
    public void checkOutletIsNFrom12String() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setaRMethodOutlets("12");
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertTrue(N_STRING.equals(resultProductList.get(0).getOutletProduct()), OUTLET_PRODUCT_SHOULD_BE_N_INSTEAD_OF_Y);
    }

    @Test
    public void checkOutletIsNFrom123String() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setaRMethodOutlets("123");
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertTrue(N_STRING.equals(resultProductList.get(0).getOutletProduct()), OUTLET_PRODUCT_SHOULD_BE_N_INSTEAD_OF_Y);
    }

    @Test
    public void getPriceBandCategoryDesc() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertEquals(resultProductList.get(0).getPriceBandCategoryDesc(), "Good");

    }

    @Test
    public void checkOutletIsYFrom1String() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setaRMethodOutlets(A_R_METHOD_OUTLET);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertTrue(Y_STRING.equals(resultProductList.get(0).getOutletProduct()), OUTLET_PRODUCT_SHOULD_BE_Y_INSTEAD_OF_N);
    }

    @Test
    public void checkOutletIsYlFrom2String() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setaRMethodOutlets(ZERO_TWO_AS_STRING);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertTrue(Y_STRING.equals(resultProductList.get(0).getOutletProduct()), OUTLET_PRODUCT_SHOULD_BE_Y_INSTEAD_OF_N);
    }

    @Test
    public void checkOutletIsYFrom3String() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setaRMethodOutlets("0030");
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertTrue(Y_STRING.equals(resultProductList.get(0).getOutletProduct()), OUTLET_PRODUCT_SHOULD_BE_Y_INSTEAD_OF_N);
    }

    @Test
    public void checkOutletIsNandN() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setaRMethodOutlets("");
        final I0016Message.Article article = I0016MessageCreator.createBareMinimumArticle();
        article.setaRMethodOutlets("");
        sapMessage.getPayload().getArticleHeader().getArticles().add(article);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertTrue(N_STRING.equals(resultProductList.get(0).getOutletProduct()), OUTLET_PRODUCT_SHOULD_BE_N_INSTEAD_OF_Y);
        assertTrue(N_STRING.equals(resultProductList.get(1).getOutletProduct()), OUTLET_PRODUCT_SHOULD_BE_N_INSTEAD_OF_Y);
    }

    @Test
    public void checkOutletIsYandY() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setaRMethodOutlets(A_R_METHOD_OUTLET);
        final I0016Message.Article article = I0016MessageCreator.createBareMinimumArticle();
        article.setaRMethodOutlets(TWO_AS_STRING);
        sapMessage.getPayload().getArticleHeader().getArticles().add(article);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertTrue(Y_STRING.equals(resultProductList.get(0).getOutletProduct()), OUTLET_PRODUCT_SHOULD_BE_Y_INSTEAD_OF_N);
        assertTrue(Y_STRING.equals(resultProductList.get(1).getOutletProduct()), OUTLET_PRODUCT_SHOULD_BE_Y_INSTEAD_OF_N);
    }

    @Test
    public void checkOutletIsNandY() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setaRMethodOutlets("");
        final I0016Message.Article article = I0016MessageCreator.createBareMinimumArticle();
        article.setaRMethodOutlets(ONE_AS_STRING);
        sapMessage.getPayload().getArticleHeader().getArticles().add(article);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertTrue(N_STRING.equals(resultProductList.get(0).getOutletProduct()), OUTLET_PRODUCT_SHOULD_BE_N_INSTEAD_OF_Y);
        assertTrue(Y_STRING.equals(resultProductList.get(1).getOutletProduct()), OUTLET_PRODUCT_SHOULD_BE_Y_INSTEAD_OF_N);
    }

    @Test
    public void checkOutletIsYandN() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setaRMethodOutlets(ONE_AS_STRING);
        final I0016Message.Article article = I0016MessageCreator.createBareMinimumArticle();
        sapMessage.getPayload().getArticleHeader().getArticles().add(article);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertTrue(Y_STRING.equals(resultProductList.get(0).getOutletProduct()), OUTLET_PRODUCT_SHOULD_BE_Y_INSTEAD_OF_N);
        assertTrue(N_STRING.equals(resultProductList.get(1).getOutletProduct()), OUTLET_PRODUCT_SHOULD_BE_N_INSTEAD_OF_Y);
    }

    @Test
    public void checkWhitespaceIsRemovedFromColourCode() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final I0016Message.Article article = I0016MessageCreator.createBareMinimumArticle();
        article.setColourCode(" Y0 ");
        sapMessage.getPayload().getArticleHeader().getArticles().add(article);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertTrue("Y0".equals(resultProductList.get(1).getColourCode()), "ColourCode should not have any whitespace.");
    }

    @Test
    public void checkWhitespaceIsRemovedFromColourDesc() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final I0016Message.Article article = I0016MessageCreator.createBareMinimumArticle();
        article.setColourDesc(" red ");
        sapMessage.getPayload().getArticleHeader().getArticles().add(article);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertTrue("red".equals(resultProductList.get(1).getColourDesc()), "ColourCode should not have any whitespace.");
    }

    @Test
    public void checkSeasonCorrect() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final I0016Message.Article article = I0016MessageCreator.createBareMinimumArticle();
        sapMessage.getPayload().getArticleHeader().getArticles().add(article);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        resultProductList.forEach(p -> {
            assertTrue(p.getSeason().getSeason().equals(ProductEnums.SeasonCode.WI.toString()));
            assertTrue(p.getSeason().getYear().equals("2017"));
        });
    }

    @Test
    public void checkBarCodeIndicatorisCorrect() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final I0016Message.Article article = I0016MessageCreator.createBareMinimumArticle();
        sapMessage.getPayload().getArticleHeader().getArticles().add(article);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        resultProductList.forEach(p -> {
            assertTrue(p.isBarcodeIndicator());
        });
    }

    @Test
    public void checkProductLifeIsCorrect() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final I0016Message.Article article = I0016MessageCreator.createBareMinimumArticle();
        sapMessage.getPayload().getArticleHeader().getArticles().add(article);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        resultProductList.forEach(p -> {
            assertTrue(p.getProductLife().getPeriodIndicator().equals(ProductEnums.PeriodIndicatorEnum.M));
            assertTrue(p.getProductLife().getTotalShelfLife().equals("10"));
        });
    }


    @Test
    public void oneBarcodeExpected() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<I0016Message.Uom> uomList = new ArrayList<>();
        final I0016Message.Uom uom = new I0016Message.Uom();
        final List<I0016Message.Ean> eanList = new ArrayList<>();
        final I0016Message.Ean ean = new I0016Message.Ean();
        uom.setUomName(EA);
        ean.setIntlArticleNoCat(Z1);
        ean.setIntlArticleNo(ARTICLE_NO);
        eanList.add(ean);
        uom.setEan(eanList);
        uom.setMainIntlArticleNo(ARTICLE_NO);
        uomList.add(uom);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setUomList(uomList);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setBaseUoM(EA);

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertEquals(1, resultProductList.get(0).getBarcodes().size(), "Number of barcodes is not matching");
    }

    @Test
    public void multipleBarcodesNotExpected() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<I0016Message.Uom> uomList = new ArrayList<>();
        final I0016Message.Uom uom = new I0016Message.Uom();
        final List<I0016Message.Ean> eanList = new ArrayList<>();
        final I0016Message.Ean ean = new I0016Message.Ean();
        uom.setUomName(EA);
        ean.setIntlArticleNoCat(Z1);
        ean.setIntlArticleNo(ARTICLE_NO);
        eanList.add(ean);
        eanList.add(ean);
        uom.setEan(eanList);
        uom.setMainIntlArticleNo(ARTICLE_NO);
        uomList.add(uom);
        uomList.add(uom);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setUomList(uomList);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setBaseUoM(EA);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertEquals(1, resultProductList.get(0).getBarcodes().size(), "Number of barcodes is not matching");
    }

    @Test
    public void multipleBarcodesOneExpected() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<I0016Message.Uom> uomList = new ArrayList<>();
        final I0016Message.Uom uom = new I0016Message.Uom();
        final List<I0016Message.Ean> eanList = new ArrayList<>();
        final I0016Message.Ean ean = new I0016Message.Ean();
        ean.setIntlArticleNoCat(Z1);
        ean.setIntlArticleNo(ARTICLE_NO);
        // This ean should not parseMessage
        final I0016Message.Ean wrong_ean = new I0016Message.Ean();
        /*wrong_ean.setIntlArticleNo("1233");
          wrong_ean.setIntlArticleNoCat("ZZ");*/
        eanList.add(ean);
        //eanList.add(wrong_ean);
        uom.setEan(eanList);
        uom.setMainIntlArticleNo(ARTICLE_NO);
        uomList.add(uom);
        // This Uom has no EAN so should not be stored
        uomList.add(new I0016Message.Uom());
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setUomList(uomList);

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertEquals(1, resultProductList.get(0).getBarcodes().size(), "Number of barcodes is not matching");
    }

    @Test
    public void testNoBarcodeExpectedIfBaseUoMisNotMatching() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<I0016Message.Uom> uomList = new ArrayList<>();
        final I0016Message.Uom uom = new I0016Message.Uom();
        final List<I0016Message.Ean> eanList = new ArrayList<>();
        final I0016Message.Ean ean = new I0016Message.Ean();
        uom.setUomName("ZA");
        ean.setIntlArticleNoCat(Z1);
        ean.setIntlArticleNo(ARTICLE_NO);
        eanList.add(ean);
        uom.setEan(eanList);
        uomList.add(uom);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setUomList(uomList);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setBaseUoM(EA);

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertEquals(0, resultProductList.get(0).getBarcodes().size());
    }

    @Test
    public void uomDescriptions() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<I0016Message.Uom> uomList = new ArrayList<>();
        final I0016Message.Uom uom = new I0016Message.Uom();
        final I0016Message.UoMArtText uoMArtText = new I0016Message.UoMArtText();
        uoMArtText.setUoMArticleDesc("This is Till Desc");
        uoMArtText.setLangKeyIso(LANGUAGE_FR);
        uoMArtText.setTextId(ZERO_TWO_AS_STRING);
        final List<I0016Message.UoMArtText> uoMArtTextList = new ArrayList<>();
        uoMArtTextList.add(uoMArtText);
        uom.setUoMArtTextList(uoMArtTextList);

        I0016Message.Ean ean = new I0016Message.Ean();
        ean.setIntlArticleNo(ARTICLE_NUMBER);
        ean.setIntlArticleNoCat(Z1);
        List<I0016Message.Ean> eanList = new ArrayList<>();
        eanList.add(ean);
        uom.setEan(eanList);

        uomList.add(uom);
        final I0016Message.ArticleDescription articleDescription = new I0016Message.ArticleDescription();
        articleDescription.setArticleDesc("This is Long Desc");
        final List<I0016Message.ArticleDescription> articleDescriptions = new ArrayList<>();
        articleDescriptions.add(articleDescription);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setArticleDescription(articleDescriptions);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setUomList(uomList);

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertTrue("This is Long Desc".equals(resultProductList.get(0).getProductDescriptions().get(0).getTextDesc()));
        assertTrue("LONG".equals(resultProductList.get(0).getProductDescriptions().get(0).getTextDescType().toString()));
        assertTrue(LANGUAGE_EN.equals(resultProductList.get(0).getProductDescriptions().get(0).getTextLanguage()));
        assertTrue("This is Till Desc".equals(resultProductList.get(0).getProductDescriptions().get(1).getTextDesc()));
        assertTrue("TILL".equals(resultProductList.get(0).getProductDescriptions().get(1).getTextDescType().toString()));
        assertTrue(LANGUAGE_FR.equals(resultProductList.get(0).getProductDescriptions().get(1).getTextLanguage()));
    }

    @Test
    public void shouldFetchLegacyProductId() {

        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final I0016Message.Article article = sapMessage.getPayload().getArticleHeader().getArticles().get(0);
        article.setBaseUoM(EA);

        final List<I0016Message.Uom> uomList = I0016MessageCreator.createUomListWithMainIntlArticleNo();
        article.setUomList(uomList);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertTrue("06478636".equals(resultProductList.get(0).getLegacyProductId()));
    }

    @Test
    public void shouldAlcoholPercentageBeTrimmed() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setAlcoholPercentage("0.0 ");
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertEquals(0.0, resultProductList.get(0).getConsumerInformation().getAlcoholPercentage(), 0.1);
    }

    @Test
    public void upcBarcodeShouldGiveUpcType() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setUomList(I0016MessageCreator.createUomList());
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setBaseUoM(EA);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertEquals(barcodeMed, resultProductList.get(0).getBarcodes().get(ProductEnums.BarcodeType.UPC), "Barcode type UPC is not matching the inputted barcode");
    }

    @Test
    public void eanBarcodeShouldGiveEan13Type() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<I0016Message.Uom> list = I0016MessageCreator.createUomList();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setUomList(list);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setBaseUoM(EA);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertEquals(barcodeLong, resultProductList.get(0).getBarcodes().get(ProductEnums.BarcodeType.EAN13), "Barcode type EAN13 is not matching the inputted barcode");
    }

    @Test
    public void eanBarcodeShouldGiveEan8Type() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<I0016Message.Uom> list = I0016MessageCreator.createUomList();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setUomList(list);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setBaseUoM(EA);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertEquals(barcodeMed, resultProductList.get(0).getBarcodes().get(ProductEnums.BarcodeType.EAN8), "Barcode type EAN8 is not matching the inputted barcode");
    }

    @Test
    public void eanBarcodeShouldGiveShortCodeType() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<I0016Message.Uom> list = I0016MessageCreator.createUomList();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setUomList(list);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setBaseUoM(EA);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertEquals(barcodeShort, resultProductList.get(0).getBarcodes().get(ProductEnums.BarcodeType.SHORTCODE), "Barcode type ShortCode is not matching the inputted barcode");
    }

    @Test
    public void eanBarcodeShouldGiveUpcAType() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<I0016Message.Uom> list = I0016MessageCreator.createUomList();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setUomList(list);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setBaseUoM(EA);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertEquals(barcodeUpcA,  resultProductList.get(0).getBarcodes().get(ProductEnums.BarcodeType.UPCA), "Barcode type upcA is not matching the inputted barcode");
    }

    @Test
    public void ealBarcodeShouldGiveMultipleTypes() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<I0016Message.Uom> list = I0016MessageCreator.createUomList();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setUomList(list);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setBaseUoM(EA);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertEquals(barcodeShort, resultProductList.get(0).getBarcodes().get(ProductEnums.BarcodeType.SHORTCODE), "Barcode type SHORTCODE is not matching the inputted barcode");
        assertEquals(barcodeMed, resultProductList.get(0).getBarcodes().get(ProductEnums.BarcodeType.EAN8), "Barcode type EAN8 is not matching the inputted barcode");
        assertEquals(barcodeLong, resultProductList.get(0).getBarcodes().get(ProductEnums.BarcodeType.EAN13), "Barcode type EAN13 is not matching the inputted barcode");
        assertEquals(barcodeMed, resultProductList.get(0).getBarcodes().get(ProductEnums.BarcodeType.UPC), "Barcode type UPC is not matching the inputted barcode");
        assertEquals(barcodeUpcA, resultProductList.get(0).getBarcodes().get(ProductEnums.BarcodeType.UPCA), "Barcode type UPCA is not matching the inputted barcode");

    }

    @Test
    public void shouldNotSetSizeIfAllAttributesNotAvailable() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertNull(resultProductList.get(0).getSize());
    }

    @Test
    public void shouldGetPrimarySizeDescAndPosition() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        addSizeParameters(sapMessage);
        com.marksandspencer.extractor.domain.persistence.referencedata.Size size = getDefaultSize();
        when(referenceDataService.getPrimarySize(PRIMARY_SIZE_RANGE_CODE, PRIMARY_SIZE_DESC_ID)).thenReturn(size);
        List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertThat(resultProductList.get(0).getSize().getPrimarySizeDesc(), is(SIZE_DESC_1));
        assertThat(resultProductList.get(0).getSize().getPrimarySizePosition(), is(SIZE_POSITION_REF_DATA));
    }

    @Test
    public void shouldGetSecondarySizeDescAndPosition() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        addSizeParameters(sapMessage);
        com.marksandspencer.extractor.domain.persistence.referencedata.Size size = getDefaultSize();
        when(referenceDataService.getSecondarySize(SECONDARY_SIZE_RANGE_CODE, SECONDARY_SIZE_DESC_ID)).thenReturn(size);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertThat(resultProductList.get(0).getSize().getSecondarySizeDesc(), is(SIZE_DESC_1));
        assertThat(resultProductList.get(0).getSize().getSecondarySizePosition(), is(SIZE_POSITION_REF_DATA));
    }

    @Test
    public void shouldNotGetPrimarySizeIfPrimaryRangeIsNotGiven() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final I0016Message.Article article = sapMessage.getPayload().getArticleHeader().getArticles().get(0);
        addSizeParameters(sapMessage);
        article.setPrimSizeRange(EMPTY_STRING);
        com.marksandspencer.extractor.domain.persistence.referencedata.Size size = getDefaultSize();
        lenient().doReturn(size).when(referenceDataService).getPrimarySize(anyString(), anyString());
        lenient().doReturn(size).when(referenceDataService).getSecondarySize(anyString(), anyString());
        List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertThat(resultProductList.get(0).getSize().getPrimarySizeDesc(), is(LoggingConstants.STRING_NOT_DEFINED));
        assertEquals(resultProductList.get(0).getSize().getPrimarySizePosition(), Integer.valueOf(LoggingConstants.INT_NOT_DEFINED));
        assertThat(resultProductList.get(0).getSize().getSecondarySizeDesc(), is(SIZE_DESC_1));
        assertThat(resultProductList.get(0).getSize().getSecondarySizePosition(), is(SIZE_POSITION_REF_DATA));

    }

    @Test
    public void shouldNotGetPrimarySizeIfPrimaryIndexIsNotGiven() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final I0016Message.Article article = sapMessage.getPayload().getArticleHeader().getArticles().get(0);
        addSizeParameters(sapMessage);
        article.setPrimarySizeIndex(EMPTY_STRING);
        com.marksandspencer.extractor.domain.persistence.referencedata.Size size = getDefaultSize();
        lenient().doReturn(size).when(referenceDataService).getPrimarySize(anyString(), anyString());
        lenient().doReturn(size).when(referenceDataService).getSecondarySize(anyString(), anyString());
        List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertThat(resultProductList.get(0).getSize().getPrimarySizeDesc(), is(LoggingConstants.STRING_NOT_DEFINED));
        assertEquals(resultProductList.get(0).getSize().getPrimarySizePosition(), Integer.valueOf(LoggingConstants.INT_NOT_DEFINED));
        assertThat(resultProductList.get(0).getSize().getSecondarySizeDesc(), is(SIZE_DESC_1));
        assertThat(resultProductList.get(0).getSize().getSecondarySizePosition(), is(SIZE_POSITION_REF_DATA));

    }

    @Test
    public void shouldNotGetSecondarySizeIfSecondaryRangeIsNotGiven() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final I0016Message.Article article = sapMessage.getPayload().getArticleHeader().getArticles().get(0);
        addSizeParameters(sapMessage);
        article.setSecSizeRange(EMPTY_STRING);
        com.marksandspencer.extractor.domain.persistence.referencedata.Size size = getDefaultSize();
        lenient().doReturn(size).when(referenceDataService).getPrimarySize(anyString(), anyString());
        lenient().doReturn(size).when(referenceDataService).getSecondarySize(anyString(), anyString());
        List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertThat(resultProductList.get(0).getSize().getPrimarySizeDesc(), is(SIZE_DESC_1));
        assertThat(resultProductList.get(0).getSize().getPrimarySizePosition(), is(SIZE_POSITION_REF_DATA));
        assertNull(resultProductList.get(0).getSize().getSecondarySizeDesc());
        assertNull(resultProductList.get(0).getSize().getSecondarySizePosition());

    }

    @Test
    public void shouldNotGetSecondarySizeIfSecondaryIndexIsNotGiven() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final I0016Message.Article article = sapMessage.getPayload().getArticleHeader().getArticles().get(0);
        addSizeParameters(sapMessage);
        article.setSecondarySizeIndex(EMPTY_STRING);
        com.marksandspencer.extractor.domain.persistence.referencedata.Size size = getDefaultSize();
        lenient().doReturn(size).when(referenceDataService).getPrimarySize(anyString(), anyString());
        lenient().doReturn(size).when(referenceDataService).getSecondarySize(anyString(), anyString());

        List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertThat(resultProductList.get(0).getSize().getPrimarySizeDesc(), is(SIZE_DESC_1));
        assertThat(resultProductList.get(0).getSize().getPrimarySizePosition(), is(SIZE_POSITION_REF_DATA));
        assertNull(resultProductList.get(0).getSize().getSecondarySizeDesc());
        assertNull(resultProductList.get(0).getSize().getSecondarySizePosition());

    }

    @Test
    public void shouldSetDefaultPrimarySizeValuesIfNoPrimaryReferenceDataFound() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        addSizeParameters(sapMessage);
        when(referenceDataService.getPrimarySize(PRIMARY_SIZE_RANGE_CODE, PRIMARY_SIZE_DESC_ID)).thenReturn(null);
        List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertThat(resultProductList.get(0).getSize().getPrimarySizeDesc(), is(LoggingConstants.STRING_NOT_DEFINED));
        assertThat(resultProductList.get(0).getSize().getPrimarySizePosition(), is(LoggingConstants.INT_NOT_DEFINED));

    }

    @Test
    public void shouldNotSetSecondarySizeIfNoSecondarySizeReferenceDataFound() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        addSizeParameters(sapMessage);
        when(referenceDataService.getSecondarySize(SECONDARY_SIZE_RANGE_CODE, SECONDARY_SIZE_DESC_ID)).thenReturn(null);
        List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertNull(resultProductList.get(0).getSize().getSecondarySizeDesc());
        assertNull(resultProductList.get(0).getSize().getSecondarySizePosition());

    }

    @Test
    public void shouldSetDefaultSizeDescIfNoPrimaryReferenceDescriptionDataFoundForLanguageEN() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        addSizeParameters(sapMessage);
        com.marksandspencer.extractor.domain.persistence.referencedata.Size sizeRef = getDefaultSizeWithSingleSizeDescription();
        when(referenceDataService.getPrimarySize(PRIMARY_SIZE_RANGE_CODE, PRIMARY_SIZE_DESC_ID)).thenReturn(sizeRef);
        List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertThat(resultProductList.get(0).getSize().getPrimarySizeDesc(), is(LoggingConstants.STRING_NOT_DEFINED));
        assertThat(resultProductList.get(0).getSize().getPrimarySizePosition(), is(SIZE_POSITION_REF_DATA));

    }

    @Test
    public void shouldNotSetSizeDescIfNoSecondaryReferenceDescriptionDataFoundForLanguageEN() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        addSizeParameters(sapMessage);
        com.marksandspencer.extractor.domain.persistence.referencedata.Size sizeRef = getDefaultSizeWithSingleSizeDescription();
        when(referenceDataService.getSecondarySize(SECONDARY_SIZE_RANGE_CODE, SECONDARY_SIZE_DESC_ID)).thenReturn(sizeRef);
        List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertNull(resultProductList.get(0).getSize().getSecondarySizeDesc());
        assertThat(resultProductList.get(0).getSize().getSecondarySizePosition(), is(SIZE_POSITION_REF_DATA));

    }


    private com.marksandspencer.extractor.domain.persistence.referencedata.Size getDefaultSize() {
        List<SizeDescription> sizeDescriptions = asList(new SizeDescription(LANGUAGE_EN, SIZE_DESC_1, SIZE_DESC_ID_1), new SizeDescription(LANGUAGE_FR, SIZE_DESC_2, SIZE_DESC_ID_2));
        Size size = new com.marksandspencer.extractor.domain.persistence.referencedata.Size(SIZE_INDEX, SIZE_POSITION, sizeDescriptions);
        return size;
    }

    private com.marksandspencer.extractor.domain.persistence.referencedata.Size getDefaultSizeWithSingleSizeDescription() {
        List<SizeDescription> sizeDescriptions = asList(new SizeDescription(LANGUAGE_FR, SIZE_DESC_2, SIZE_DESC_ID_2));
        Size size = new com.marksandspencer.extractor.domain.persistence.referencedata.Size(SIZE_INDEX, SIZE_POSITION, sizeDescriptions);
        return size;
    }

    @Test
    public void alcoholPercentageShouldSetAsNullIfValueNotGiven() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016MessageWithNumberOfServing("8", "2");
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertNull(resultProductList.get(0).getConsumerInformation().getAlcoholPercentage(), "Alcohol Percentage value not returned correctly");
    }

    @Test
    public void shouldParseProductWithExpectedAttributes() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertEquals(1, resultProductList.size());
    }

    @Test
    public void shouldNotParseProductWithCreationStatusNotToSave() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setCreationStatus(CREATION_STATUS_NOT_TO_SAVE);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertEquals(0, resultProductList.size());
    }

    @Test
    public void shouldParseProductWithCreationStatus08() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setCreationStatus(CREATION_STATUS_08);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertEquals(1, resultProductList.size());
    }


    @Test
    public void shouldParseDeliveryDataToSave() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setAssortmentListType("B");
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setStorageConditions("B");
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);

        assertEquals(DeliveryMethodEnums.DeliveryType.REPLENISHMENT2, resultProductList.get(0).getDeliveryData().getDelMethDesc());
        assertEquals(DeliveryMethodEnums.FutureDeliveryType.REPLENISHMENT2, resultProductList.get(0).getDeliveryData().getFutDelMethDesc());


    }

    @Test
    public void checkDeliveryDataIfAssortmentListTypeIsForFoods() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setAssortmentListType("B");
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertEquals("A", resultProductList.get(0).getDeliveryData().getDeliveryMethod());
        assertEquals(DeliveryMethodEnums.DeliveryType.AMBIENT, resultProductList.get(0).getDeliveryData().getDelMethDesc());
        assertEquals("B", resultProductList.get(0).getDeliveryData().getFutureDeliveryMethod());
        assertEquals(DeliveryMethodEnums.FutureDeliveryType.REPLENISHMENT2, resultProductList.get(0).getDeliveryData().getFutDelMethDesc());
    }

    @Test
    public void checkDeliveryDataIfDeliveryMethodAndStorageConditionsIsNull() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setStorageConditions(null);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertNull(resultProductList.get(0).getDeliveryData());
    }

    @Test
    public void checkDeliveryDataIfAssortmentListTypeIsNotForFoods() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setAssortmentListType("A");
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertNull(resultProductList.get(0).getDeliveryData());
    }

    @Test
    public void shouldParseProductWithoutUom() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setUomList(Collections.emptyList());
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertEquals(1, resultProductList.size());
    }

    @Test
    public void shouldParseProductWithoutIntlArticleNo() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).getUomList().get(0).getEan().get(0).setIntlArticleNo(null);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertEquals(1, resultProductList.size());
    }

    @Test
    public void shouldNotParseProductWithInvalidArticleNo() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016MessageWithGivenArticleNumber("aaaa");
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertEquals(0, resultProductList.size());
    }

    @Test
    public void shouldNotParseProductWithNoArticleNo() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016MessageWithGivenArticleNumber(null);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertEquals(0, resultProductList.size());
    }

    @Test
    public void shouldOnlyParseProductsWithValidArticleNo() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016MessageWithGivenArticleNumber("aaaa");
        sapMessage.getPayload().getArticleHeader().getArticles().add(I0016MessageCreator.createBareMinimumArticle("00089389889"));
        sapMessage.getPayload().getArticleHeader().getArticles().add(I0016MessageCreator.createBareMinimumArticle(null));
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertEquals(1, resultProductList.size());
    }

    @Test
    public void shouldNotThrowErrorFromNull() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        // This message has no reference to any demand planning attributes so null is expected.
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setSite(null);
        //setting vendor list as null and expecting suppliers list as empty.
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setVendorList(null);

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);

        assertNull(resultProductList.get(0).getDemandPlanning());

        assertNull(resultProductList.get(0).getSuppliers());
    }

    @Test
    public void shouldSetDemandPlanning() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<I0016Message.Site> demandPlanning = I0016MessageCreator.createValidDemandPlanningList();

        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setSite(demandPlanning);

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);

        assertEquals(1, resultProductList.get(0).getDemandPlanning().size());
        assertThat(resultProductList.get(0).getDemandPlanning().get(0).getCountry(), is("GB"));
        assertThat(resultProductList.get(0).getDemandPlanning().get(0).getDemandPlanningStatus(), is(ProductEnums.DemandPlanningStatus.NOT_PLANNED));
        assertThat(resultProductList.get(0).getDemandPlanning().get(0).getActivationDate(), is(LocalDate.of(2016, Month.NOVEMBER, 14)));
        assertThat(resultProductList.get(0).getDemandPlanning().get(0).getSalesProfile(), is(DEMAND_PLANNING_SALES_PROFILE));
        assertThat(resultProductList.get(0).getDemandPlanning().get(0).getSalesProfileDesc(), is(DEMAND_PLANNING_SALES_PROFILE_DESC));
    }

    @Test
    public void shouldSetNotDefinedNonmappedCountry() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<I0016Message.Site> demandPlanningList = new ArrayList<>();
        final I0016Message.Site demandPlanning = new I0016Message.Site("Z100", "ACTIVE", "20171001", DEMAND_PLANNING_SALES_PROFILE, DEMAND_PLANNING_SALES_PROFILE_DESC, "20110623", "99991230");
        demandPlanningList.add(demandPlanning);

        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setSite(demandPlanningList);

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);

        assertEquals(1, resultProductList.get(0).getDemandPlanning().size());
        assertThat(resultProductList.get(0).getDemandPlanning().get(0).getCountry(), is("ND"));
        assertThat(resultProductList.get(0).getDemandPlanning().get(0).getDemandPlanningStatus(), is(ProductEnums.DemandPlanningStatus.NOT_DEFINED));
        assertThat(resultProductList.get(0).getDemandPlanning().get(0).getActivationDate(), is(LocalDate.of(2017, Month.OCTOBER, 1)));
        assertThat(resultProductList.get(0).getDemandPlanning().get(0).getSalesProfile(), is(DEMAND_PLANNING_SALES_PROFILE));
        assertThat(resultProductList.get(0).getDemandPlanning().get(0).getSalesProfileDesc(), is(DEMAND_PLANNING_SALES_PROFILE_DESC));
    }

    @Test
    public void shouldNotSetDemandPlanningInvalidSite() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<I0016Message.Site> demandPlanningList = new ArrayList<>(1);
        final I0016Message.Site demandPlanning = new I0016Message.Site("Z200", "ACTIVE", "20171001", DEMAND_PLANNING_SALES_PROFILE, DEMAND_PLANNING_SALES_PROFILE_DESC, "20100623", "99991231");
        demandPlanningList.add(demandPlanning);

        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setSite(demandPlanningList);

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);

        assertNull(resultProductList.get(0).getDemandPlanning());
    }

    @Test
    public void shouldNotSetDemandPlanningForNotDefinedCountryWithAllOtherInvalidValues() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<I0016Message.Site> demandPlanningList = new ArrayList<>(1);
        final I0016Message.Site demandPlanning = new I0016Message.Site("Z100", "INVALID", "00000000", "", "", "20080623", "99991230");
        demandPlanningList.add(demandPlanning);

        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setSite(demandPlanningList);

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);

        assertNull(resultProductList.get(0).getDemandPlanning());
    }

    @Test
    public void shouldSaveNonDate() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<I0016Message.Site> demandPlanningList = new ArrayList<>();
        final I0016Message.Site demandPlanning = new I0016Message.Site("Z102", "ACTIVE", "00000000", DEMAND_PLANNING_SALES_PROFILE, DEMAND_PLANNING_SALES_PROFILE_DESC, "20150210", "99991230");
        demandPlanningList.add(demandPlanning);

        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setSite(demandPlanningList);

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);

        assertEquals(1, resultProductList.get(0).getDemandPlanning().size());
        assertEquals("GB", resultProductList.get(0).getDemandPlanning().get(0).getCountry());
        assertEquals("2519", resultProductList.get(0).getDemandPlanning().get(0).getSalesProfile());
        assertEquals("WINES & DRINKS", resultProductList.get(0).getDemandPlanning().get(0).getSalesProfileDesc());
        assertNull(resultProductList.get(0).getDemandPlanning().get(0).getActivationDate());
    }


    @Test
    public void shouldSaveSalesProfileNonDateNonStatus() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<I0016Message.Site> demandPlanningList = new ArrayList<>();
        final I0016Message.Site demandPlanning = new I0016Message.Site(SITE, null, "00000000", DEMAND_PLANNING_SALES_PROFILE, DEMAND_PLANNING_SALES_PROFILE_DESC, "20161212", "99991230");
        demandPlanningList.add(demandPlanning);

        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setSite(demandPlanningList);

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);

        assertEquals(1, resultProductList.get(0).getDemandPlanning().size());
        assertNotNull(resultProductList.get(0).getDemandPlanning().get(0).getSalesProfile());
        assertNotNull(resultProductList.get(0).getDemandPlanning().get(0).getSalesProfileDesc());
    }

    @Test
    public void shouldSetDemandPlanningWithoutSalesProfile() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<I0016Message.Site> demandPlanningList = new ArrayList<>();
        final I0016Message.Site demandPlanning = new I0016Message.Site("Z102", "INACTIVE", "20171111", null, null, "20100623", "20990623");
        demandPlanningList.add(demandPlanning);

        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setSite(demandPlanningList);

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);

        assertEquals(1, resultProductList.get(0).getDemandPlanning().size());
        assertNull(resultProductList.get(0).getDemandPlanning().get(0).getSalesProfile());
        assertNull(resultProductList.get(0).getDemandPlanning().get(0).getSalesProfileDesc());
    }

    @Test
    public void shouldNotSetSalesProfileAndDescIfEmptyValuesPresent() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<I0016Message.Site> demandPlanningList = new ArrayList<>();
        final I0016Message.Site demandPlanning = new I0016Message.Site("Z117", "ACTIVE", "20161111", "", "", "20120314", "20501220");
        demandPlanningList.add(demandPlanning);

        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setSite(demandPlanningList);

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);

        assertEquals(1, resultProductList.get(0).getDemandPlanning().size());
        assertEquals("NL", resultProductList.get(0).getDemandPlanning().get(0).getCountry());
        assertNull(resultProductList.get(0).getDemandPlanning().get(0).getSalesProfile());
        assertNull(resultProductList.get(0).getDemandPlanning().get(0).getSalesProfileDesc());
    }

    @Test
    public void shouldHaveTrueEcomExclusiveIndicator() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();

        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setEcomExclusiveIndicator("yes");

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);

        assertTrue(resultProductList.get(0).isEcomExclusive());
    }

    @Test
    public void shouldHaveFalseEcomExclusiveIndicator() {
        // Tests against a present indicator.
        final I0016Message sapMessageWithIndicator = I0016MessageCreator.createBareMinimumI0016Message();

        sapMessageWithIndicator.getPayload().getArticleHeader().getArticles().get(0).setEcomExclusiveIndicator("no");

        final List<Product> resultProductListWithIndicator = i0016UpdateParser.parseMessage(sapMessageWithIndicator);

        assertFalse(resultProductListWithIndicator.get(0).isEcomExclusive(), "Present indicator should be interpreted as false.");

        // Tests against an absent indicator.
        final I0016Message sapMessageWithoutIndicator = I0016MessageCreator.createBareMinimumI0016Message();

        final List<Product> resultProductListWithoutIdicator = i0016UpdateParser.parseMessage(sapMessageWithoutIndicator);

        assertFalse(resultProductListWithoutIdicator.get(0).isEcomExclusive(), "Absent indicator should be interpreted as false.");
    }

    @Test
    public void shouldCorrectlyGiveBaseTradeItemFormatType() {
        final I0016Message sapMessageWithEA = I0016MessageCreator.createBareMinimumI0016Message();

        sapMessageWithEA.getPayload().getArticleHeader().getArticles().get(0).setBaseUoM(EA);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessageWithEA);

        assertEquals(ProductEnums.BaseTradeItemFormat.EA, resultProductList.get(0).getBaseTradeItemFormat());

        final I0016Message sapMessageWithKgm = I0016MessageCreator.createBareMinimumI0016Message();

        sapMessageWithKgm.getPayload().getArticleHeader().getArticles().get(0).setBaseUoM(BASE_UOM);
        final List<Product> resultProductListKgm = i0016UpdateParser.parseMessage(sapMessageWithKgm);

        assertEquals(ProductEnums.BaseTradeItemFormat.KGM, resultProductListKgm.get(0).getBaseTradeItemFormat());

        final I0016Message sapMessageWithLitre = I0016MessageCreator.createBareMinimumI0016Message();

        sapMessageWithLitre.getPayload().getArticleHeader().getArticles().get(0).setBaseUoM(LITRE);
        final List<Product> resultProductListLitre = i0016UpdateParser.parseMessage(sapMessageWithLitre);

        assertEquals(ProductEnums.BaseTradeItemFormat.LTR, resultProductListLitre.get(0).getBaseTradeItemFormat());
    }

    @Test
    public void checkDefaultValueIsSetBaseTradeItemFormatType() {
        final I0016Message sapMessageWithBlank = I0016MessageCreator.createBareMinimumI0016Message();

        sapMessageWithBlank.getPayload().getArticleHeader().getArticles().get(0).setBaseUoM("");
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessageWithBlank);

        assertEquals(ProductEnums.BaseTradeItemFormat.NOT_DEFINED, resultProductList.get(0).getBaseTradeItemFormat());

        final I0016Message sapMessageWithAny = I0016MessageCreator.createBareMinimumI0016Message();

        sapMessageWithAny.getPayload().getArticleHeader().getArticles().get(0).setBaseUoM("FAULTY");
        final List<Product> resultProductListAny = i0016UpdateParser.parseMessage(sapMessageWithAny);

        assertEquals(ProductEnums.BaseTradeItemFormat.UNKNOWN, resultProductListAny.get(0).getBaseTradeItemFormat());
    }

    @Test
    public void checkNullSetsDefaultValueBaseTradeItemFormatType() {
        final I0016Message sapMessageWithNull = I0016MessageCreator.createBareMinimumI0016Message();

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessageWithNull);

        assertEquals(ProductEnums.BaseTradeItemFormat.NOT_DEFINED, resultProductList.get(0).getBaseTradeItemFormat());
    }

    private void addSizeParameters(I0016Message sapMessage) {
        final I0016Message.Article article = sapMessage.getPayload().getArticleHeader().getArticles().get(0);
        article.setPrimSizeRange(PRIMARY_SIZE_RANGE_CODE);
        article.setPrimarySizeIndex(PRIMARY_SIZE_DESC_ID);
        article.setSecSizeRange(SECONDARY_SIZE_RANGE_CODE);
        article.setSecondarySizeIndex(SECONDARY_SIZE_DESC_ID);
    }

    @Test
    public void versionExtraction() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<I0016Message.Uom> uomList = new ArrayList<>();
        final I0016Message.Uom uom = new I0016Message.Uom();
        final Integer versionId = 0;
        final Integer versionId1 = Integer.parseInt(START_DATE);
        setUomList(uom);

        I0016Message.Ean ean = new I0016Message.Ean();
        ean.setIntlArticleNo(ARTICLE_NUMBER);
        ean.setIntlArticleNoCat(Z1);
        List<I0016Message.Ean> eanList = new ArrayList<>();
        eanList.add(ean);
        uom.setEan(eanList);

        uomList.add(uom);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setBaseUoM(EA);
        final I0016Message.ArticleDescription articleDescription = new I0016Message.ArticleDescription();
        final List<I0016Message.ArticleDescription> articleDescriptions = new ArrayList<>();
        articleDescriptions.add(articleDescription);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setArticleDescription(articleDescriptions);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setUomList(uomList);

        final I0016Message.FoodsUnitWeight foodsUnitWeight = new I0016Message.FoodsUnitWeight();
        foodsUnitWeight.setPackNetContent("12");
        foodsUnitWeight.setUnitNetWeight(TWO_AS_STRING);
        foodsUnitWeight.setSite("");
        foodsUnitWeight.setStartDate(START_DATE);
        foodsUnitWeight.setEndDate(END_DATE);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setFoodsUnitWeight(Arrays.asList(foodsUnitWeight, foodsUnitWeight));

        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setCompPriceUnit(ONE_AS_STRING);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setContentUnitISO(CONTENT_UNIT);


        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertTrue("20".equals(resultProductList.get(0).getVersion().get(0).getDepth()));
        assertTrue(TWO_AS_STRING.equals(resultProductList.get(0).getVersion().get(0).getHeight()));
        assertTrue("5".equals(resultProductList.get(0).getVersion().get(0).getWidth()));
        assertTrue("uoDiso".equals(resultProductList.get(0).getVersion().get(0).getUnitsOfDimension()));
        assertTrue("0.001".equals(resultProductList.get(0).getVersion().get(0).getVolume()));
        assertTrue("DMQ".equals(resultProductList.get(0).getVersion().get(0).getUnitsOfVolume()));
        assertTrue("0.000".equals(resultProductList.get(0).getVersion().get(0).getGrossWeight()));
        assertEquals(2.0, resultProductList.get(0).getVersion().get(0).getUnitNetWeight(), 0.1);
        assertEquals(12.0, resultProductList.get(0).getVersion().get(0).getDrainedWeight(), 0.1);
        assertTrue("KGN".equals(resultProductList.get(0).getVersion().get(0).getUnitsOfWeight()));
        assertEquals(1.0, resultProductList.get(0).getVersion().get(0).getComparativePricing().getValue(), 0.1);
        assertTrue("contentUnitISO".equals(resultProductList.get(0).getVersion().get(0).getComparativePricing().getUnitsOfComparison()));

        assertTrue(ARTICLE_NUMBER.equals(resultProductList.get(0).getVersion().get(0).getBarcodes().getUpc().get(0)));
        assertTrue(versionId.equals(resultProductList.get(0).getVersion().get(0).getVersion()));
        assertTrue(versionId1.equals(resultProductList.get(0).getVersion().get(1).getVersion()));
        assertTrue(REPSTART_DATE.equals(resultProductList.get(0).getVersion().get(0).getRepStartDate()));
        assertTrue(REPEND_DATE.equals(resultProductList.get(0).getVersion().get(0).getRepEndDate()));

    }

    @Test
    public void shouldCreateMultipleVersionForSiteBlank() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<I0016Message.Uom> uomList = new ArrayList<>();
        final I0016Message.Uom uom = new I0016Message.Uom();
        final Integer versionId0 = 0;
        Integer versionId1 = Integer.parseInt(START_DATE1);
        setUomList(uom);

        I0016Message.Ean ean = new I0016Message.Ean();
        ean.setIntlArticleNo(ARTICLE_NUMBER);
        ean.setIntlArticleNoCat(Z1);
        List<I0016Message.Ean> eanList = new ArrayList<>();
        eanList.add(ean);
        uom.setEan(eanList);

        uomList.add(uom);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setBaseUoM(EA);
        final I0016Message.ArticleDescription articleDescription = new I0016Message.ArticleDescription();
        final List<I0016Message.ArticleDescription> articleDescriptions = new ArrayList<>();
        articleDescriptions.add(articleDescription);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setArticleDescription(articleDescriptions);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setUomList(uomList);

        List<I0016Message.FoodsUnitWeight> foodsUnitWeights = new ArrayList<I0016Message.FoodsUnitWeight>();
        setFoodUnitList(foodsUnitWeights);

        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setFoodsUnitWeight(foodsUnitWeights);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setCompPriceUnit(ONE_AS_STRING);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setContentUnitISO(CONTENT_UNIT);

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);

        assertTrue(versionId0.equals(resultProductList.get(0).getVersion().get(0).getVersion()));
        assertTrue(REPSTART_DATE1.equals(resultProductList.get(0).getVersion().get(1).getRepStartDate()));
        assertTrue(REPEND_DATE.equals(resultProductList.get(0).getVersion().get(0).getRepEndDate()));
        assertEquals(2.0, resultProductList.get(0).getVersion().get(1).getUnitNetWeight(), 0.1);
        assertEquals(13.0, resultProductList.get(0).getVersion().get(1).getDrainedWeight(), 0.1);
        assertEquals(resultProductList.get(0).getVersion().get(0).getDepth(), resultProductList.get(0).getVersion().get(1).getDepth());
        assertEquals(resultProductList.get(0).getVersion().get(0).getGrossWeight(), resultProductList.get(0).getVersion().get(1).getGrossWeight());
        assertEquals(resultProductList.get(0).getVersion().get(0).getVolume(), resultProductList.get(0).getVersion().get(1).getVolume());
        assertEquals(resultProductList.get(0).getVersion().size(), 4);
    }

    @Test
    public void shouldNotCreateVersion0WeightForSiteBlankWithNoCurrentDate() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<I0016Message.Uom> uomList = new ArrayList<>();
        final I0016Message.Uom uom = new I0016Message.Uom();
        Integer versionId0 = 0;
        Integer versionId1 = Integer.parseInt(START_DATE1);
        setUomList(uom);

        I0016Message.Ean ean = new I0016Message.Ean();
        ean.setIntlArticleNo(ARTICLE_NUMBER);
        ean.setIntlArticleNoCat(Z1);
        List<I0016Message.Ean> eanList = new ArrayList<>();
        eanList.add(ean);
        uom.setEan(eanList);

        uomList.add(uom);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setBaseUoM(EA);
        final I0016Message.ArticleDescription articleDescription = new I0016Message.ArticleDescription();
        final List<I0016Message.ArticleDescription> articleDescriptions = new ArrayList<>();
        articleDescriptions.add(articleDescription);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setArticleDescription(articleDescriptions);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setUomList(uomList);

        List<I0016Message.FoodsUnitWeight> foodsUnitWeights = new ArrayList<I0016Message.FoodsUnitWeight>();
        setFoodUnitList(foodsUnitWeights);
        foodsUnitWeights.get(1).setEndDate("20180927");

        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setFoodsUnitWeight(foodsUnitWeights);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setCompPriceUnit(ONE_AS_STRING);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setContentUnitISO(CONTENT_UNIT);

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);

        assertEquals(resultProductList.get(0).getVersion().size(), 4);
        assertTrue(REPEND_DATE3.equals(resultProductList.get(0).getVersion().get(2).getRepStartDate()));
        assertTrue(REPEND_DATE2.equals(resultProductList.get(0).getVersion().get(1).getRepEndDate()));
        assertNull(resultProductList.get(0).getVersion().get(0).getRepStartDate());
        assertNull(resultProductList.get(0).getVersion().get(0).getRepEndDate());
        assertNull(resultProductList.get(0).getVersion().get(0).getUnitNetWeight());
        assertNull(resultProductList.get(0).getVersion().get(0).getDrainedWeight());
        assertTrue(ARTICLE_NUMBER.equals(resultProductList.get(0).getVersion().get(0).getBarcodes().getUpc().get(0)));
        assertEquals(resultProductList.get(0).getVersion().get(0).getDepth(), resultProductList.get(0).getVersion().get(1).getDepth());
        assertEquals(resultProductList.get(0).getVersion().get(0).getGrossWeight(), resultProductList.get(0).getVersion().get(1).getGrossWeight());
        assertEquals(resultProductList.get(0).getVersion().get(0).getVolume(), resultProductList.get(0).getVersion().get(1).getVolume());
        assertEquals(2.0, resultProductList.get(0).getVersion().get(2).getUnitNetWeight(), 0.1);
        assertEquals(13.0, resultProductList.get(0).getVersion().get(2).getDrainedWeight(), 0.1);
    }

    @Test
    public void shouldCreateDefaultVersionForFutureDate() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<I0016Message.Uom> uomList = new ArrayList<>();
        final I0016Message.Uom uom = new I0016Message.Uom();
        final Integer versionId0 = 0;
        setUomList(uom);

        I0016Message.Ean ean = new I0016Message.Ean();
        ean.setIntlArticleNo(ARTICLE_NUMBER);
        ean.setIntlArticleNoCat(Z1);
        List<I0016Message.Ean> eanList = new ArrayList<>();
        eanList.add(ean);
        uom.setEan(eanList);

        uomList.add(uom);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setBaseUoM(EA);
        final I0016Message.ArticleDescription articleDescription = new I0016Message.ArticleDescription();
        final List<I0016Message.ArticleDescription> articleDescriptions = new ArrayList<>();
        articleDescriptions.add(articleDescription);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setArticleDescription(articleDescriptions);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setUomList(uomList);

        final List<I0016Message.FoodsUnitWeight> foodsUnitWeights = new ArrayList<I0016Message.FoodsUnitWeight>();
        final I0016Message.FoodsUnitWeight foodsUnitWeight = new I0016Message.FoodsUnitWeight();
        SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMdd");
        String formattedString = formatter.format(REPSTART_FUTURE_DATE);
        foodsUnitWeight.setPackNetContent("12");
        foodsUnitWeight.setUnitNetWeight(TWO_AS_STRING);
        foodsUnitWeight.setSite(SITE);
        foodsUnitWeight.setStartDate(formattedString);
        foodsUnitWeight.setEndDate(END_DATE);


        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setFoodsUnitWeight(foodsUnitWeights);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setCompPriceUnit(ONE_AS_STRING);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setContentUnitISO(CONTENT_UNIT);

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);


        assertTrue(versionId0.equals(resultProductList.get(0).getVersion().get(0).getVersion()));
        assertNull((resultProductList.get(0).getVersion().get(0).getRepStartDate()));
        assertNull((resultProductList.get(0).getVersion().get(0).getRepEndDate()));
        assertNull(resultProductList.get(0).getVersion().get(0).getUnitNetWeight());

    }


    @Test
    public void versionBarcodeExtraction() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<I0016Message.Uom> uomList = new ArrayList<>();
        final I0016Message.Uom uom = new I0016Message.Uom();
        uom.setUomName(EA);

        List<I0016Message.Ean> eanList = new ArrayList<>();
        uom.setEan(eanList);

        I0016Message.Ean ean = new I0016Message.Ean();
        ean.setIntlArticleNo("UPC-Z1");
        ean.setIntlArticleNoCat(Z1);
        eanList.add(ean);

        ean = new I0016Message.Ean();
        ean.setIntlArticleNo("UPC-Z2");
        ean.setIntlArticleNoCat("Z2");
        eanList.add(ean);

        ean = new I0016Message.Ean();
        ean.setIntlArticleNo("UPC-ZF");
        ean.setIntlArticleNoCat("ZF");
        eanList.add(ean);

        ean = new I0016Message.Ean();
        ean.setIntlArticleNo("UPC-Z9");
        ean.setIntlArticleNoCat("Z9");
        eanList.add(ean);

        ean = new I0016Message.Ean();
        ean.setIntlArticleNo("UPC-ZA");
        ean.setIntlArticleNoCat("ZA");
        eanList.add(ean);

        ean = new I0016Message.Ean();
        ean.setIntlArticleNo("UPC-Z3");
        ean.setIntlArticleNoCat("Z3");
        eanList.add(ean);

        ean = new I0016Message.Ean();
        ean.setIntlArticleNo("UPC-ZB");
        ean.setIntlArticleNoCat("ZB");
        eanList.add(ean);

        ean = new I0016Message.Ean();
        ean.setIntlArticleNo("UPC-ZC");
        ean.setIntlArticleNoCat("ZC");
        eanList.add(ean);

        ean = new I0016Message.Ean();
        ean.setIntlArticleNo("UPC-Z4");
        ean.setIntlArticleNoCat("Z4");
        eanList.add(ean);

        ean = new I0016Message.Ean();
        ean.setIntlArticleNo("UPC-Z5");
        ean.setIntlArticleNoCat("Z5");
        eanList.add(ean);

        ean = new I0016Message.Ean();
        ean.setIntlArticleNo("UPC-Z6");
        ean.setIntlArticleNoCat("Z6");
        eanList.add(ean);

        ean = new I0016Message.Ean();
        ean.setIntlArticleNo("UPC-Z7");
        ean.setIntlArticleNoCat("Z7");
        eanList.add(ean);

        ean = new I0016Message.Ean();
        ean.setIntlArticleNo("UPC-Z8");
        ean.setIntlArticleNoCat("Z8");
        eanList.add(ean);

        ean = new I0016Message.Ean();
        ean.setIntlArticleNo("UPC-ZE");
        ean.setIntlArticleNoCat("ZE");
        eanList.add(ean);

        ean = new I0016Message.Ean();
        ean.setIntlArticleNo("UPC-ZI");
        ean.setIntlArticleNoCat("ZI");
        eanList.add(ean);

        ean = new I0016Message.Ean();
        ean.setIntlArticleNo("UPC-ZD");
        ean.setIntlArticleNoCat("ZD");
        eanList.add(ean);

        uomList.add(uom);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setBaseUoM(EA);
        final I0016Message.ArticleDescription articleDescription = new I0016Message.ArticleDescription();
        final List<I0016Message.ArticleDescription> articleDescriptions = new ArrayList<>();
        articleDescriptions.add(articleDescription);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setArticleDescription(articleDescriptions);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setUomList(uomList);

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);

        assertTrue(resultProductList.get(0).getVersion().get(0).getBarcodes().getUpc().contains("UPC-Z1"));
        assertTrue(resultProductList.get(0).getVersion().get(0).getBarcodes().getUpc().contains("UPC-Z2"));
        assertTrue(resultProductList.get(0).getVersion().get(0).getBarcodes().getUpc().contains("UPC-ZF"));
        assertTrue(resultProductList.get(0).getVersion().get(0).getBarcodes().getUpc().contains("UPC-Z9"));
        assertTrue(resultProductList.get(0).getVersion().get(0).getBarcodes().getUpc().contains("UPC-ZA"));


        assertTrue(resultProductList.get(0).getVersion().get(0).getBarcodes().getShortCode().contains("UPC-Z3"));


        assertTrue(resultProductList.get(0).getVersion().get(0).getBarcodes().getEan8().contains("UPC-ZB"));
        assertTrue(resultProductList.get(0).getVersion().get(0).getBarcodes().getEan8().contains("UPC-ZC"));

        assertTrue(resultProductList.get(0).getVersion().get(0).getBarcodes().getEan13().contains("UPC-Z4"));
        assertTrue(resultProductList.get(0).getVersion().get(0).getBarcodes().getEan13().contains("UPC-Z5"));
        assertTrue(resultProductList.get(0).getVersion().get(0).getBarcodes().getEan13().contains("UPC-Z6"));
        assertTrue(resultProductList.get(0).getVersion().get(0).getBarcodes().getEan13().contains("UPC-Z7"));
        assertTrue(resultProductList.get(0).getVersion().get(0).getBarcodes().getEan13().contains("UPC-Z8"));
        assertTrue(resultProductList.get(0).getVersion().get(0).getBarcodes().getEan13().contains("UPC-ZE"));
        assertTrue(resultProductList.get(0).getVersion().get(0).getBarcodes().getEan13().contains("UPC-ZI"));

        assertTrue(resultProductList.get(0).getVersion().get(0).getBarcodes().getUpcA().contains("UPC-ZD"));

    }

    @Test
    public void versionBarcodeExtractionDefaultValue() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<I0016Message.Uom> uomList = new ArrayList<>();
        final I0016Message.Uom uom = new I0016Message.Uom();
        uom.setUomName(EA);

        List<I0016Message.Ean> eanList = new ArrayList<>();
        uom.setEan(eanList);

        I0016Message.Ean ean = new I0016Message.Ean();
        ean.setIntlArticleNo("UPC-ZZ");
        ean.setIntlArticleNoCat("ZZ");
        eanList.add(ean);

        uomList.add(uom);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setBaseUoM(EA);
        final I0016Message.ArticleDescription articleDescription = new I0016Message.ArticleDescription();
        final List<I0016Message.ArticleDescription> articleDescriptions = new ArrayList<>();
        articleDescriptions.add(articleDescription);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setArticleDescription(articleDescriptions);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setUomList(uomList);

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);

        assertTrue(resultProductList.get(0).getVersion().get(0).getBarcodes().getUpc().size() == 0);
        assertTrue(resultProductList.get(0).getVersion().get(0).getBarcodes().getShortCode().size() == 0);
        assertTrue(resultProductList.get(0).getVersion().get(0).getBarcodes().getEan13().size() == 0);
        assertTrue(resultProductList.get(0).getVersion().get(0).getBarcodes().getEan8().size() == 0);
        assertTrue(resultProductList.get(0).getVersion().get(0).getBarcodes().getUpcA().size() == 0);

    }

    @Test
    public void shouldSetValidOrder() {
        validateOrderEquals("N ", ProductGroups.OrderType.NORMAL);
        validateOrderEquals("N", ProductGroups.OrderType.NORMAL);
        validateOrderEquals("D", ProductGroups.OrderType.DEPOSIT_PAID);
        validateOrderEquals("P", ProductGroups.OrderType.PERSONALISED_CAKE);
        validateOrderEquals("M", ProductGroups.OrderType.MADE_TO_MEASURE);
        validateOrderEquals("01 ", ProductGroups.OrderType.MTO_FURNITURE);
        validateOrderEquals("01", ProductGroups.OrderType.MTO_FURNITURE);
        validateOrderEquals("02", ProductGroups.OrderType.FLOWERS);
        validateOrderEquals("03", ProductGroups.OrderType.HOSPITALITY);
        validateOrderEquals("04", ProductGroups.OrderType.ENERGY_PRODUCTS);
        validateOrderEquals("05", ProductGroups.OrderType.CHILLED_HAMPERS);
    }

    @Test
    public void shouldSetValidOrderIfPadded() {
        validateOrderEquals("   N ", ProductGroups.OrderType.NORMAL);
        validateOrderEquals(" 01  ", ProductGroups.OrderType.MTO_FURNITURE);
    }

    @Test
    public void shouldSetNotDefinedOrderForUnknownValues() {
        validateOrderEquals("X", ProductGroups.OrderType.NOT_DEFINED);
        validateOrderEquals("11", ProductGroups.OrderType.NOT_DEFINED);
    }

    @Test
    public void shouldSetNullOrderForNullOrEmpty() {
        validateOrderNotSet(null, null);
        validateOrderNotSet("", null);
        validateOrderNotSet(" ", null);
    }

    @Test
    public void taxExtraction() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<I0016Message.Tax> taxList = buildDefaultTax();

        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setTax(taxList);

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);

        assertTrue("SA".equals(resultProductList.get(0).getTax().get(0).getCountry()));
        assertTrue(SEVEN_AS_STRING.equals(resultProductList.get(0).getTax().get(0).getInputTaxIndicator()));

        assertValidOutputTax(resultProductList.get(0).getTax().get(0).getOutputTax());

        assertTrue("CAT".equals(resultProductList.get(0).getTax().get(0).getSplitTaxRate().get(0).getCategoryValue()));
        assertTrue(THREE_AS_STRING.equals(resultProductList.get(0).getTax().get(0).getSplitTaxRate().get(0).getClassificationValue()));
        assertEquals(2.0, resultProductList.get(0).getTax().get(0).getSplitTaxRate().get(0).getPercentage(), 0.1);
    }

    @Test
    public void shouldNotSetTaxIfTaxFieldsNotPresent() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setTax(null);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertNull(resultProductList.get(0).getTax());
    }

    @Test
    public void shouldNotSetOutputTaxListIfOutputTaxCategoriesNotAvailable() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<I0016Message.Tax> taxList = buildDefaultTax();
        taxList.get(0).setOutputTaxCat1(null);
        taxList.get(0).setOutputTaxCat2(null);
        taxList.get(0).setOutputTaxCat3(null);
        taxList.get(0).setOutputTaxCat4(null);
        taxList.get(0).setOutputTaxCat5(null);
        taxList.get(0).setOutputTaxCat6(null);
        taxList.get(0).setOutputTaxCat7(null);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setTax(taxList);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertNotNull(resultProductList.get(0).getTax());
        assertNotNull(resultProductList.get(0).getTax().get(0).getSplitTaxRate());
        assertNull(resultProductList.get(0).getTax().get(0).getOutputTax());
    }

    @Test
    public void shouldNotSetSplitTaxListIftSplitRateTaxNotAvailable() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<I0016Message.Tax> taxList = buildDefaultTax();
        taxList.get(0).setSplitRateTax(null);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertNotNull(resultProductList.get(0).getTax());
        assertNotNull(resultProductList.get(0).getTax().get(0).getOutputTax());
        assertNull(resultProductList.get(0).getTax().get(0).getSplitTaxRate());
    }

    private List<I0016Message.Tax> buildDefaultTax() {
        final List<I0016Message.Tax> taxList = new ArrayList<>();
        final I0016Message.Tax tax = new I0016Message.Tax();
        tax.setDepCtryISO("SA");
        tax.setInputTaxInd(SEVEN_AS_STRING);

        tax.setOutputTaxCat1("ABC1");
        tax.setOutputTaxCat2("ABC2");
        tax.setOutputTaxCat3("ABC3");
        tax.setOutputTaxCat4("ABC4");
        tax.setOutputTaxCat5("ABC5");
        tax.setOutputTaxCat6("ABC6");
        tax.setOutputTaxCat7("ABC7");

        tax.setOutputTaxClass1(ONE_AS_STRING);
        tax.setOutputTaxClass2(TWO_AS_STRING);
        tax.setOutputTaxClass3(THREE_AS_STRING);
        tax.setOutputTaxClass4(FOUR_AS_STRING);
        tax.setOutputTaxClass5(FIVE_AS_STRING);
        tax.setOutputTaxClass6(SIX_AS_STRING);
        tax.setOutputTaxClass7(SEVEN_AS_STRING);

        I0016Message.SplitRateTax splitRateTax = new I0016Message.SplitRateTax();
        final List<I0016Message.SplitRateTax> splitRateTaxList = new ArrayList<>();

        splitRateTax.setProductPercentage(TWO_AS_STRING);
        splitRateTax.setTaxCategory("CAT");
        splitRateTax.setTaxClassification(THREE_AS_STRING);

        splitRateTaxList.add(splitRateTax);
        tax.setSplitRateTax(splitRateTaxList);

        taxList.add(tax);

        return taxList;
    }


    @Test
    public void shouldParseNumberOfServings() {

        List<Product> resultProductList = i0016UpdateParser.parseMessage(I0016MessageCreator.createBareMinimumI0016MessageWithNumberOfServing("2", "8"));
        assertEquals("4.0", resultProductList.get(0).getConsumerInformation().getNumberOfServings().toString(), "Number of servings is not matching");

        resultProductList = i0016UpdateParser.parseMessage(I0016MessageCreator.createBareMinimumI0016MessageWithNumberOfServing(" 9 ", " 3 "));
        assertEquals("0.333", resultProductList.get(0).getConsumerInformation().getNumberOfServings().toString(), "Number of servings is not matching");
    }

    @Test
    public void shouldParseNumberOfServingsAsNullAndNotBeIncludedInJson() throws JsonProcessingException {
        I0016Message i0016Message = I0016MessageCreator.createBareMinimumI0016MessageWithNumberOfServing(" 9 ", " 0 ");
        i0016Message.getPayload().getArticleHeader().getArticles().get(0).setAlcoholPercentage(ONE_AS_STRING);
        List<Product> resultProductList = i0016UpdateParser.parseMessage(i0016Message);

        assertEquals("0.0", resultProductList.get(0).getConsumerInformation().getNumberOfServings().toString(), "Number of servings is not matching");

        i0016Message = I0016MessageCreator.createBareMinimumI0016MessageWithNumberOfServing(" 0 ", " 9 ");
        i0016Message.getPayload().getArticleHeader().getArticles().get(0).setAlcoholPercentage(ONE_AS_STRING);
        resultProductList = i0016UpdateParser.parseMessage(i0016Message);
        assertNull(resultProductList.get(0).getConsumerInformation().getNumberOfServings(), "Number of servings is not null");

        i0016Message = I0016MessageCreator.createBareMinimumI0016MessageWithNumberOfServing(" num ", " den ");
        i0016Message.getPayload().getArticleHeader().getArticles().get(0).setAlcoholPercentage(ONE_AS_STRING);
        resultProductList = i0016UpdateParser.parseMessage(i0016Message);
        assertNull(resultProductList.get(0).getConsumerInformation().getNumberOfServings(), "Number of servings is not null");

        i0016Message = I0016MessageCreator.createBareMinimumI0016MessageWithNumberOfServing("  ", "  ");
        i0016Message.getPayload().getArticleHeader().getArticles().get(0).setAlcoholPercentage(ONE_AS_STRING);

        resultProductList = i0016UpdateParser.parseMessage(i0016Message);
        assertNull(resultProductList.get(0).getConsumerInformation().getNumberOfServings(), "Number of servings is not null");

        ObjectMapper mapper = new ObjectMapper();
        String productAsString = mapper.writeValueAsString(resultProductList.get(0));

        assertThat(productAsString, not(containsString("numberOfServings")));
    }

    @Test
    public void shouldNotSetConsumerInfoIfBothAlcoholPercentAndNumberOfServingsNotSet() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertNull(resultProductList.get(0).getConsumerInformation());
    }

    @Test
    public void shouldSetConsumerInfoIfEitherAlcoholPercentOrNumberOfServingsPresent() {
        I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setAlcoholPercentage("1 ");
        List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertNotNull(resultProductList.get(0).getConsumerInformation());
        assertThat(resultProductList.get(0).getConsumerInformation().getAlcoholPercentage(), is(1.0));
        assertNull(resultProductList.get(0).getConsumerInformation().getNumberOfServings());
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setAlcoholPercentage(null);
        sapMessage = I0016MessageCreator.createBareMinimumI0016MessageWithNumberOfServing("8", "2");
        resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertNull(resultProductList.get(0).getConsumerInformation().getAlcoholPercentage());
        assertEquals("0.25", resultProductList.get(0).getConsumerInformation().getNumberOfServings().toString());

    }


    private void assertValidOutputTax(List<Tax.OutputTax> outputTaxList) {
        if (outputTaxList != null) {
            for (Tax.OutputTax outputTax : outputTaxList) {
                switch (outputTax.getOutputTaxType()) {
                    case 1:
                        assertTrue("ABC1".equals(outputTax.getCategory()));
                        assertTrue(ONE_AS_STRING.equals(outputTax.getClassification()));
                        break;
                    case 2:
                        assertTrue("ABC2".equals(outputTax.getCategory()));
                        assertTrue(TWO_AS_STRING.equals(outputTax.getClassification()));
                        break;
                    case 3:
                        assertTrue("ABC3".equals(outputTax.getCategory()));
                        assertTrue(THREE_AS_STRING.equals(outputTax.getClassification()));
                        break;
                    case 4:
                        assertTrue("ABC4".equals(outputTax.getCategory()));
                        assertTrue(FOUR_AS_STRING.equals(outputTax.getClassification()));
                        break;
                    case 5:
                        assertTrue("ABC5".equals(outputTax.getCategory()));
                        assertTrue(FIVE_AS_STRING.equals(outputTax.getClassification()));
                        break;
                    case 6:
                        assertTrue("ABC6".equals(outputTax.getCategory()));
                        assertTrue(SIX_AS_STRING.equals(outputTax.getClassification()));
                        break;
                    case 7:
                        assertTrue("ABC7".equals(outputTax.getCategory()));
                        assertTrue(SEVEN_AS_STRING.equals(outputTax.getClassification()));
                        break;
                    default:
                        fail("Unknown OutputTaxType");
                }
            }
        } else {
            fail("No OutputTax found");
        }
    }

    private void validateOrderEquals(final String sapOrderType, final ProductGroups.OrderType expectedOrder) {
        final I0016Message sapMessageOrderType = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessageOrderType.getPayload().getArticleHeader().getArticles().get(0).setOrderType(sapOrderType);
        final List<Product> resultProductListOrderType = i0016UpdateParser.parseMessage(sapMessageOrderType);
        assertEquals(expectedOrder, resultProductListOrderType.get(0).getGroups().getOrder());
    }

    private void validateOrderNotSet(final String sapOrderType, final ProductGroups.OrderType expectedOrder) {
        final I0016Message sapMessageOrderType = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessageOrderType.getPayload().getArticleHeader().getArticles().get(0).setOrderType(sapOrderType);
        final List<Product> resultProductListOrderType = i0016UpdateParser.parseMessage(sapMessageOrderType);

        assertNull(resultProductListOrderType.get(0).getGroups().getOrder());
    }

    @Test
    public void shouldCorrectlySetStrokeDesc() {
        final List<Product> resultProductList = getProductListWithStrokeDescription(LANGUAGE_FR, SAMPLE_STROKE_DESCRIPTION, EA, EA);
        assertEquals(LANGUAGE_FR, resultProductList.get(0).getStrokeDesc().get(0).getLanguage());
        assertEquals(SAMPLE_STROKE_DESCRIPTION, resultProductList.get(0).getStrokeDesc().get(0).getDescription());
    }

    @Test
    public void shouldCorrectlySetDefaultStrokeDescLanguage() {
        final List<Product> resultProductListWithDefaultStrokeLang = getProductListWithStrokeDescription(null, SAMPLE_STROKE_DESCRIPTION, EA, EA);
        assertEquals(LANGUAGE_EN, resultProductListWithDefaultStrokeLang.get(0).getStrokeDesc().get(0).getLanguage());
        assertEquals(SAMPLE_STROKE_DESCRIPTION, resultProductListWithDefaultStrokeLang.get(0).getStrokeDesc().get(0).getDescription());
    }

    @Test
    public void shouldNotSetStrokeDescWhenUomNameDoesNotMatchBaseUom() {
        final List<Product> resultProductListEmpty = getProductListWithStrokeDescription(null, SAMPLE_STROKE_DESCRIPTION, EA, DIS);
        assertTrue(resultProductListEmpty.get(0).getStrokeDesc().isEmpty());
    }

    private List<Product> getProductListWithStrokeDescription(String articleLanguage, String uomArticleDesctiption, String uomName, String baseUoM) {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setBaseUoM(baseUoM);
        final I0016Message.ArticleDescription articleDescription = new I0016Message.ArticleDescription();
        articleDescription.setLangKeyIso(articleLanguage);
        final List<I0016Message.ArticleDescription> articleDescriptions = new ArrayList<>();
        articleDescriptions.add(articleDescription);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setArticleDescription(articleDescriptions);

        final List<I0016Message.Uom> uomList = new ArrayList<>();

        I0016Message.Ean ean = new I0016Message.Ean();
        ean.setIntlArticleNo("123456");
        ean.setIntlArticleNoCat(Z1);
        List<I0016Message.Ean> eanList = new ArrayList<>();
        eanList.add(ean);

        final I0016Message.Uom uomDIS = new I0016Message.Uom();
        uomDIS.setUomName(uomName);
        final I0016Message.UoMArtText uoMArtTextDIS = new I0016Message.UoMArtText();
        uoMArtTextDIS.setUoMArticleDesc(uomArticleDesctiption);
        uoMArtTextDIS.setLangKeyIso(articleLanguage);
        final List<I0016Message.UoMArtText> uoMArtTextDisList = new ArrayList<>();
        uoMArtTextDisList.add(uoMArtTextDIS);
        uomDIS.setUoMArtTextList(uoMArtTextDisList);
        uomDIS.setEan(eanList);
        uomList.add(uomDIS);

        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setUomList(uomList);

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        return resultProductList;
    }

    @Test
    public void shouldSetSuspendedDate() {
        String dateString = "20160927";
        LocalDate convertedDate = LocalDate.of(2016, Month.SEPTEMBER, 27);
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setSuspendedDate(dateString);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertEquals(convertedDate, resultProductList.get(0).getSuspendedDate());
    }

    @Test
    public void shouldSetValidDisplayMethod() {
        validateDisplayMethodEquals("U ", StoreDisplaySales.DisplayMethod.UNIT);
        validateDisplayMethodEquals("S ", StoreDisplaySales.DisplayMethod.DISPLAY_PACK);
    }

    @Test
    public void shouldSetNotDefinedDisplayMethodForUnknownValues() {
        validateDisplayMethodEquals("4", StoreDisplaySales.DisplayMethod.NOT_DEFINED);
        validateDisplayMethodEquals("N", StoreDisplaySales.DisplayMethod.NOT_DEFINED);
    }

    @Test
    public void shouldSetNullDisplayMethodForNullOrEmpty() {
        validateDisplayMethodEquals(null, null);
        validateDisplayMethodEquals("", null);
        validateDisplayMethodEquals(" ", null);
    }

    private void validateDisplayMethodEquals(final String sapDisplayMethod, final StoreDisplaySales.DisplayMethod expectedDisplayMethod) {
        final I0016Message sapMessageDisplayMethod = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessageDisplayMethod.getPayload().getArticleHeader().getArticles().get(0).setDisplayMethod(sapDisplayMethod);
        final List<Product> resultProductListDisplayMethod = i0016UpdateParser.parseMessage(sapMessageDisplayMethod);
        assertEquals(expectedDisplayMethod, resultProductListDisplayMethod.get(0).getStoreDisplaySales().getDisplayMethod());
    }

    @Test
    public void productRestrictionShouldBeNullForNonmappedCountry() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<I0016Message.Site> ageRestrictionList = new ArrayList<>();
        final I0016Message.Site ageRestriction = new I0016Message.Site();
        ageRestriction.setCountry("Z000");
        ageRestriction.setAgeRestrictionCode("1");
        ageRestrictionList.add(ageRestriction);

        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setSite(ageRestrictionList);

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);

        assertEquals(null, resultProductList.get(0).getProductRestrictions());
    }

    @Test
    public void productRestrictionShouldBeNullForBlankAgeCode() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<I0016Message.Site> ageRestrictionList = new ArrayList<>(1);
        final I0016Message.Site ageRestriction = new I0016Message.Site();
        ageRestriction.setCountry(SITE);
        ageRestriction.setAgeRestrictionCode("");
        ageRestrictionList.add(ageRestriction);

        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setSite(ageRestrictionList);

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);

        assertEquals(null, resultProductList.get(0).getProductRestrictions());
    }

    @Test
    public void productRestrictionShouldNotThrowErrorFromNullSapAgeRestriction() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();

        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setSite(null);

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);

        assertEquals(null, resultProductList.get(0).getProductRestrictions());
    }

    @Test
    public void productRestrictionsIsSetSuccessfully() {

        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<I0016Message.Site> ageRestrictionList = new ArrayList<>(2);

        I0016Message.Site ageRestriction = new I0016Message.Site();
        ageRestriction.setCountry(SITE);
        ageRestriction.setAgeRestrictionCode("18");
        ageRestrictionList.add(ageRestriction);

        ageRestriction = new I0016Message.Site();
        ageRestriction.setCountry("Z106");
        ageRestriction.setAgeRestrictionCode("21");
        ageRestrictionList.add(ageRestriction);

        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setSite(ageRestrictionList);

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);

        assertEquals(2, resultProductList.get(0).getProductRestrictions().getAgeRestriction().size());

    }

    @Test
    public void shouldSetTillcardTrueForNonEmptyTillCardInd() {
        validateTillcard(ONE_AS_STRING, true);
        validateTillcard(TWO_AS_STRING, true);
        validateTillcard(THREE_AS_STRING, true);
        validateTillcard(" 1 ", true);
    }

    @Test
    public void shouldSetTillcardFalseForNullOrEmptyTillCardInd() {
        validateTillcard(null, false);
        validateTillcard("", false);
    }

    private void validateTillcard(final String articleTillCardInd, final boolean expectedTillcard) {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setTillCardInd(articleTillCardInd);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertThat(resultProductList.get(0).getFreshChilled().isTillcard(), is(expectedTillcard));
    }

    @Test
    public void shouldSetTypeCodeTrueForNonEmptyScalesGroup() {
        validateTypeCode(ONE_AS_STRING, true);
        validateTypeCode(TWO_AS_STRING, true);
        validateTypeCode(" 2 ", true);
    }

    @Test
    public void shouldSetTypeCodeFalseForNullOrEmptyScalesGroup() {
        validateTypeCode(null, false);
        validateTypeCode("", false);
    }

    private void validateTypeCode(final String posScalesGroup, final boolean expectedTypeCode) {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<I0016Message.Pos> posList = new ArrayList<I0016Message.Pos>();
        I0016Message.Pos pos = new I0016Message.Pos();
        pos.setScalesGroup(posScalesGroup);
        pos.setSalesOrg(ProductConstants.SALES_ORG_UK);
        pos.setDistrributionChannel(ProductConstants.WHOLESALE_DISTRIBUTION_CHANNEL);
        posList.add(pos);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setPosList(posList);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertThat(resultProductList.get(0).getFreshChilled().isTypeCode(), is(expectedTypeCode));
    }

    @Test
    public void shouldSetValidCatchweightType() {
        validateCatchweightTypeEquals("CW", ProductEnums.CatchweightType.CATCHWEIGHT);
        validateCatchweightTypeEquals("LI", ProductEnums.CatchweightType.LOOSE_ITEM);
        validateCatchweightTypeEquals("LW", ProductEnums.CatchweightType.LOOSE_WEIGHED);
        validateCatchweightTypeEquals("SL", ProductEnums.CatchweightType.SLICED);
    }

    @Test
    public void shouldSetValidCatchweightTypeIfPadded() {
        validateCatchweightTypeEquals("  CW  ", ProductEnums.CatchweightType.CATCHWEIGHT);
        validateCatchweightTypeEquals("SL  ", ProductEnums.CatchweightType.SLICED);
    }

    @Test
    public void shouldSetNotDefinedCatchweightTypeForUnknownValues() {
        validateCatchweightTypeEquals("X", ProductEnums.CatchweightType.NOT_DEFINED);
    }

    @Test
    public void shouldSetNullCatchweightTypeForNullOrEmpty() {
        validateCatchweightTypeEquals(null, null);
        validateCatchweightTypeEquals("", null);
    }

    @Test
    public void shouldSetMessageId() {
        String messageId = "58C5FE66B1B62510E10080000A9020E9";
        parseAndAssertMessageId(messageId, messageId);
    }

    @Test
    public void shouldSetToNotDefinedIfMessageIdIsMissing() {
        parseAndAssertMessageId(null, STRING_NOT_DEFINED);
    }

    private void parseAndAssertMessageId(String receivedValue, String parsedValue) {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();

        sapMessage.getHeader().setMessageId(receivedValue);

        List<Product> products = i0016UpdateParser.parseMessage(sapMessage);

        assertEquals(1, products.size());
        assertEquals(parsedValue, products.get(0).getMessageId());
    }

    @Test
    public void shouldSetSourceTransactionId() {
        String sourceTransactionId = "0000000011600594";
        parseAndAssertSourceTransactionId(sourceTransactionId, sourceTransactionId);
    }

    @Test
    public void shouldSetToNotDefinedIfSourceTransactionIdIsMissing() {
        parseAndAssertSourceTransactionId(null, STRING_NOT_DEFINED);
    }

    @Test
    public void shouldSetSourceTransactionIdToNotDefinedIfIntegrationExtensionIsMissing() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();

        sapMessage.getHeader().setIntegrationExtension(null);

        List<Product> products = i0016UpdateParser.parseMessage(sapMessage);

        assertEquals(1, products.size());
        assertEquals(STRING_NOT_DEFINED, products.get(0).getSourceTransactionId());
    }

    private void parseAndAssertSourceTransactionId(String receivedValue, String parsedValue) {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();

        sapMessage.getHeader().getIntegrationExtension().setiDocNum(receivedValue);

        List<Product> products = i0016UpdateParser.parseMessage(sapMessage);

        assertEquals(1, products.size());
        assertEquals(parsedValue, products.get(0).getSourceTransactionId());
    }

    @Test
    public void shouldNotSetLastUpdated() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();

        List<Product> products = i0016UpdateParser.parseMessage(sapMessage);

        assertEquals(1, products.size());
        assertNull(products.get(0).getLastUpdated());
    }

    @Test
    public void shouldSetLastUpdatedSource() {
        String lastUpdatedSource = "2017-03-15T13:23:03";
        Instant parsedLastUpdatedSource = Instant.parse(lastUpdatedSource + "Z");
        parseAndAssertLastUpdatedSource(lastUpdatedSource, parsedLastUpdatedSource);
    }

    @Test
    public void shouldSetToNotDefinedIfLastUpdatedSourceIsMissing() {
        parseAndAssertLastUpdatedSource(null, INSTANT_NOT_DEFINED);
    }

    private void parseAndAssertLastUpdatedSource(String receivedValue, Instant parsedValue) {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();

        sapMessage.getHeader().setCreatedAt(receivedValue);

        List<Product> products = i0016UpdateParser.parseMessage(sapMessage);

        assertEquals(1, products.size());
        assertEquals(parsedValue, products.get(0).getLastUpdatedSource());
    }

    @Test
    public void shouldSetCreatedOn() {
        String createdOn = "20110218";
        LocalDate parsedCreatedOn = LocalDate.of(2011, 2, 18);
        parseAndAssertCreatedOn(createdOn, parsedCreatedOn);
    }

    @Test
    public void shouldSetToNotDefinedIfCreatedOnIsMissing() {
        parseAndAssertCreatedOn(null, LOCAL_DATE_NOT_DEFINED);
    }

    private void parseAndAssertCreatedOn(String receivedValue, LocalDate parsedValue) {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();

        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setCreatedOn(receivedValue);

        List<Product> products = i0016UpdateParser.parseMessage(sapMessage);

        assertEquals(1, products.size());
        assertEquals(parsedValue, products.get(0).getCreatedOn());
    }

    private void validateCatchweightTypeEquals(final String posUnitType, final ProductEnums.CatchweightType expectedCatchweightType) {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<I0016Message.Pos> posList = new ArrayList<I0016Message.Pos>();
        I0016Message.Pos pos = new I0016Message.Pos();
        pos.setUnitType(posUnitType);
        pos.setSalesOrg(ProductConstants.SALES_ORG_UK);
        pos.setDistrributionChannel(ProductConstants.WHOLESALE_DISTRIBUTION_CHANNEL);
        posList.add(pos);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setPosList(posList);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertEquals(expectedCatchweightType, resultProductList.get(0).getFreshChilled().getCatchweightType());
    }

    @Test
    public void shouldSetCustomsCommodityCode() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setCommodityCode("1904101000");
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertThat(resultProductList.get(0).getCustoms().getCommodityCode(), is("1904101000"));
    }

    @Test
    public void shouldSetCustomsNullForEmptyCommodityCode() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setCommodityCode(null);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertEquals(resultProductList.get(0).getCustoms(), null);
    }

    @Test
    public void shouldSetCouponAcceptedTrueForValidCouponAcceptInd() {
        validateCouponAccepted(ProductConstants.COUPON_ACCEPTED, true);
        validateCouponAccepted(" 00 ", true);

    }

    @Test
    public void shouldSetCouponAcceptedFalseForInvalidCouponAcceptInd() {
        validateCouponAccepted(COUPON_NOT_ACCEPTED, false);
        validateCouponAccepted(null, false);
        validateCouponAccepted(EMPTY_STRING, false);
    }

    public void validateCouponAccepted(final String couponAcceptInd, final boolean expectedCouponAccepted) {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setDisplayMethod("S");
        final List<I0016Message.Pos> posList = new ArrayList<I0016Message.Pos>();
        I0016Message.Pos pos = new I0016Message.Pos();
        pos.setCouponAcceptInd(couponAcceptInd);
        pos.setSalesOrg(ProductConstants.SALES_ORG_UK);
        pos.setDistrributionChannel(ProductConstants.WHOLESALE_DISTRIBUTION_CHANNEL);
        posList.add(pos);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setPosList(posList);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertThat(resultProductList.get(0).getStoreDisplaySales().isCouponAccepted(), is(expectedCouponAccepted));
    }

    @Test
    public void shouldSetServiceWarrantyTrueForValidServiceWarranty() {
        validateServiceWarranty(ProductConstants.SERVICE_WARRANTY_APPLICABLE, true);
        validateServiceWarranty(" 01 ", true);
    }

    @Test
    public void shouldSetServiceWarrantyFalseForInValidServiceWarranty() {
        validateServiceWarranty(SERVICE_WARRANTY_NOT_APPLICABLE, false);
        validateServiceWarranty(null, false);
        validateServiceWarranty(EMPTY_STRING, false);
    }

    public void validateServiceWarranty(final String serviceWarranty, final boolean expectedServiceWarranty) {
        final I0016Message message = I0016MessageCreator.createBareMinimumI0016Message();
        message.getPayload().getArticleHeader().getArticles().get(0).setDisplayMethod("U");
        final List<I0016Message.Pos> posList = new ArrayList<I0016Message.Pos>();
        I0016Message.Pos pos = new I0016Message.Pos();
        pos.setServiceWarranty(serviceWarranty);
        pos.setSalesOrg(ProductConstants.SALES_ORG_UK);
        pos.setDistrributionChannel(ProductConstants.WHOLESALE_DISTRIBUTION_CHANNEL);
        posList.add(pos);
        message.getPayload().getArticleHeader().getArticles().get(0).setPosList(posList);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(message);
        assertThat(resultProductList.get(0).getStoreDisplaySales().isServiceWarranty(), is(expectedServiceWarranty));
    }

    @Test
    public void shouldNotSetColourDescriptionsIfColourCodeNotAvailable() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final I0016Message.Article article = sapMessage.getPayload().getArticleHeader().getArticles().get(0);
        article.setColourCode(EMPTY_STRING);
        article.setColourDesc((COLOUR_DESC_1));

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertNull(resultProductList.get(0).getColours());

    }

    @Test
    public void shouldSetColourDescriptionsIfColourCodeAvailable() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final I0016Message.Article article = sapMessage.getPayload().getArticleHeader().getArticles().get(0);
        article.setColourCode(COLOUR_CODE);

        ColourDescription colourDescription1 = new ColourDescription(LANGUAGE_EN, COLOUR_DESC_1, COLOUR_ID1);
        ColourDescription colourDescription2 = new ColourDescription(LANGUAGE_FR, COLOUR_DESC_2, COLOUR_ID2);
        final com.marksandspencer.extractor.domain.persistence.referencedata.Colour colourRef = new com.marksandspencer.extractor.domain.persistence.referencedata.Colour(COLOUR_CODE, asList(colourDescription1, colourDescription2));
        when(referenceDataService.getColour(anyString())).thenReturn(colourRef);

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        final Colour colour = resultProductList.get(0).getColours().get(0);

        assertThat(colour.getChart(), is(ProductEnums.ColourChart.MANDS));
        assertThat(colour.getCode(), is(COLOUR_CODE));
        assertThat(colour.getDescriptions().size(), is(2));
        assertThat(colour.getDescriptions().get(0).getDescription(), is(COLOUR_DESC_1));
        assertThat(colour.getDescriptions().get(0).getLanguage(), is(LANGUAGE_EN));
        assertThat(colour.getDescriptions().get(1).getDescription(), is(COLOUR_DESC_2));
        assertThat(colour.getDescriptions().get(1).getLanguage(), is(LANGUAGE_FR));
    }

    /**
     * It is required to set the color code in the colour attribute even if there is no related color description.
     * This is used e.g. by reference data bulk update when missing reference data for colour code becomes available.
     */
    @Test
    public void shouldSetColourCodeEvenIfNoDescriptionFound() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final I0016Message.Article article = sapMessage.getPayload().getArticleHeader().getArticles().get(0);
        article.setColourCode(COLOUR_CODE);

        when(referenceDataService.getColour(anyString())).thenReturn(null);

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        final Colour colour = resultProductList.get(0).getColours().get(0);

        assertThat(colour.getChart(), is(ProductEnums.ColourChart.MANDS));
        assertThat(colour.getCode(), is(COLOUR_CODE));
        assertThat(colour.getDescriptions().size(), is(1));
        assertThat(colour.getDescriptions().get(0).getDescription(), is(STRING_NOT_DEFINED));
        assertThat(colour.getDescriptions().get(0).getLanguage(), is(LANGUAGE_EN));
    }

    @Test
    public void shouldNotSetLegacySizeIfAllAttributesNotAvailable() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertNull(resultProductList.get(0).getLegacySize());

    }

    @Test
    public void shouldSetLegacySize() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final I0016Message.Article article = sapMessage.getPayload().getArticleHeader().getArticles().get(0);

        article.setPrimSizeRange(PRIMARY_SIZE_RANGE_CODE);
        article.setPrimarySizeIndex(SIZE_INDEX);
        article.setSecSizeRange(SECONDARY_SIZE_RANGE_CODE);
        article.setSecondarySizeIndex(SIZE_INDEX);

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        final LegacySize legacySize = resultProductList.get(0).getLegacySize();

        assertThat(legacySize.getPrimarySizeRange(), is(PRIMARY_SIZE_RANGE_CODE));
        assertThat(legacySize.getPrimarySizeIndex(), is(5));
        assertThat(legacySize.getSecondarySizeRange(), is(SECONDARY_SIZE_RANGE_CODE));
        assertThat(legacySize.getSecondarySizeIndex(), is(5));
    }

    @Test
    public void shouldSetLegacySizeIfPrimarySizeAndRangeIsEmpty() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final I0016Message.Article article = sapMessage.getPayload().getArticleHeader().getArticles().get(0);

        article.setPrimSizeRange(EMPTY_STRING);
        article.setPrimarySizeIndex(EMPTY_STRING);
        article.setSecSizeRange(SECONDARY_SIZE_RANGE_CODE);
        article.setSecondarySizeIndex(SIZE_INDEX);

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        final LegacySize legacySize = resultProductList.get(0).getLegacySize();

        assertThat(legacySize.getPrimarySizeRange(), is(STRING_NOT_DEFINED));
        assertThat(legacySize.getPrimarySizeIndex(), is(LoggingConstants.INT_NOT_DEFINED));
        assertThat(legacySize.getSecondarySizeRange(), is(SECONDARY_SIZE_RANGE_CODE));
        assertThat(legacySize.getSecondarySizeIndex(), is(5));
    }

    @Test
    public void shouldSetLegacySizeIfSecondarySizeAndRangeIsEmpty() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final I0016Message.Article article = sapMessage.getPayload().getArticleHeader().getArticles().get(0);

        article.setPrimSizeRange(PRIMARY_SIZE_RANGE_CODE);
        article.setPrimarySizeIndex(SIZE_INDEX);
        article.setSecSizeRange(EMPTY_STRING);
        article.setSecondarySizeIndex(EMPTY_STRING);

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        final LegacySize legacySize = resultProductList.get(0).getLegacySize();

        assertThat(legacySize.getPrimarySizeRange(), is(PRIMARY_SIZE_RANGE_CODE));
        assertThat(legacySize.getPrimarySizeIndex(), is(5));
        assertNull(legacySize.getSecondarySizeRange());
        assertNull(legacySize.getSecondarySizeIndex());
    }

    private I0016Message createSapMessageForPack(final String uomName) {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<I0016Message.Uom> list = I0016MessageCreator.createUomListForPack(uomName);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setBaseUoM(DIS);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setPoUoM(DIS);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setUomList(list);
        final List<I0016Message.FoodsTrayWeight> foodsTrayWeight = I0016MessageCreator.createFoodTrayWeight();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setFoodsTrayWeight(foodsTrayWeight);
        return sapMessage;
    }

    @Test
    public void shouldSetSuppliers() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<I0016Message.Vendor> vendorList = I0016MessageCreator.createValidVendorList();
        //this will set 5 valid vendors and expecting 5 suppliers as output
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setVendorList(vendorList);

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);

        assertEquals(5, resultProductList.get(0).getSuppliers().size());
    }

    @Test
    public void shouldNotSetSupplierWithOutRequiredFields() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<I0016Message.Vendor> vendorList = I0016MessageCreator.createInValidVendorList();
        //this will set invalid valid vendor details and expecting empty supplier list as output
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setVendorList(vendorList);

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);

        assertNull(resultProductList.get(0).getSuppliers());
    }

    @Test
    public void shouldSetPrimaryFactoryFalse() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final I0016Message.Article article = I0016MessageCreator.createBareMinimumArticle();
        final List<I0016Message.Vendor> vendorList = I0016MessageCreator.createFactoryListSetFalse();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setVendorList(vendorList);

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        resultProductList.stream()
                .map(product -> product.getSuppliers().get(0).getFactories().get(0).isPrimaryFactory())
                .forEach(org.junit.jupiter.api.Assertions::assertFalse);
    }

    @Test
    public void shouldSetPrimaryFactoryTrue() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final I0016Message.Article article = I0016MessageCreator.createBareMinimumArticle();
        final List<I0016Message.Vendor> vendorList = I0016MessageCreator.createFactoryListSetTrue();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setVendorList(vendorList);

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        resultProductList.stream()
                .map(product -> product.getSuppliers().get(0).getFactories().get(0).isPrimaryFactory())
                .forEach(org.junit.jupiter.api.Assertions::assertTrue);
    }

    @Test
    public void shouldSetSuppliersFromParentArticleVendorListForVariantArticle() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        //Creating Parent Article
        final I0016Message.Article parentArticle = I0016MessageCreator.createBareMinimumArticle("000000000021200085");
        parentArticle.setArticleCategory("00");
        //Setting vendor list for the parent article
        final List<I0016Message.Vendor> vendorListParentArticle = I0016MessageCreator.createValidVendorList();
        parentArticle.setVendorList(vendorListParentArticle);
        sapMessage.getPayload().getArticleHeader().getArticles().add(parentArticle);
        //Setting vendor list for the variant article
        final List<I0016Message.Vendor> vendorListVariantArticle = I0016MessageCreator.createFactoryListSetTrue();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setVendorList(vendorListVariantArticle);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        //Assert suppliers for a variant product is the union of the generic article suppliers and any variant one.
        assertEquals(6, resultProductList.get(0).getSuppliers().size());
    }


    @Test
    public void shouldSetPackIdForProduct() {
        final I0016Message sapMessage = createSapMessageForPack(ProductConstants.UoM_DIS);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        validateProductPackId(resultProductList.get(0).getPack());
    }

    @Test
    public void shouldNotSetPackIdForProductWhereUoMIsKG() {
        final I0016Message sapMessage = createSapMessageForPack(ProductConstants.UoM_KG);
        final List<Product> resultProducts = i0016UpdateParser.parseMessage(sapMessage);
        assertThat(resultProducts.get(0).getPack(), IsEmptyCollection.empty());
    }

    @Test
    public void shouldNotSetPackIdForProductWhereUoMIsEA() {
        final I0016Message sapMessage = createSapMessageForPack(ProductConstants.UoM_EA);
        final List<Product> resultProducts = i0016UpdateParser.parseMessage(sapMessage);
        assertThat(resultProducts.get(0).getPack(), IsEmptyCollection.empty());
    }

    @Test
    public void shouldNotSetPackIdForProductWhereUoMIsPOR() {
        final I0016Message sapMessage = createSapMessageForPack(ProductConstants.UoM_POR);
        final List<Product> resultProducts = i0016UpdateParser.parseMessage(sapMessage);
        assertThat(resultProducts.get(0).getPack(), IsEmptyCollection.empty());
    }

    private void validateProductPackId(final List<Product.Pack> resultProductPackList) {
        assertEquals(PACK_ID, resultProductPackList.get(0).getPackID());
    }

    @Test
    public void shouldCorrectlySetProductProperties() {
        validateProductProperties("Z001", "X", ProductEnums.BoxedHanging.BOXED, true, HAZARDOUS_MATERIAL_NO, HazardousMaterialDescriptionEnum.HIGHLY_FLAMMABLE);
        validateProductProperties(" Z002", "x", ProductEnums.BoxedHanging.HANGING, true, HAZARDOUS_MATERIAL_NO, HazardousMaterialDescriptionEnum.HIGHLY_FLAMMABLE);
        validateProductProperties("Z003 ", " X ", ProductEnums.BoxedHanging.FREIGHT_BOX_STANDARD_HANGING, true, HAZARDOUS_MATERIAL_NO, HazardousMaterialDescriptionEnum.HIGHLY_FLAMMABLE);
        validateProductProperties(" Z004 ", "", ProductEnums.BoxedHanging.STANDARD_BOX_DISPLAY_HANGING, false, HAZARDOUS_MATERIAL_NO, HazardousMaterialDescriptionEnum.HIGHLY_FLAMMABLE);
        validateProductProperties("Z005 ", " ", ProductEnums.BoxedHanging.FOODS, false, HAZARDOUS_MATERIAL_NO, HazardousMaterialDescriptionEnum.HIGHLY_FLAMMABLE);
        validateProductProperties("Z006", " Z ", ProductEnums.BoxedHanging.NOT_DEFINED, false, HAZARDOUS_MATERIAL_NO, HazardousMaterialDescriptionEnum.HIGHLY_FLAMMABLE);
        validateProductProperties(null, null, null, false, HAZARDOUS_MATERIAL_NO, HazardousMaterialDescriptionEnum.HIGHLY_FLAMMABLE);
        validateProductProperties(null, null, null, false, HAZARDOUS_MATERIAL_NO, HazardousMaterialDescriptionEnum.HIGHLY_FLAMMABLE);

    }

    private void validateProductProperties(String transportationGroup, String customMadeInd, ProductEnums.BoxedHanging expectedBoxedHanging, boolean expectedCustomMade, String hazardousMaterialNumber, HazardousMaterialDescriptionEnum hazardousMaterialDescription) {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setTransportationGroup(transportationGroup);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setCustomMadeInd(customMadeInd);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setSupplyChainType(SUPPLYCHAIN_TYPE);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertEquals(expectedBoxedHanging, resultProductList.get(0).getProperties().getBoxedHanging());
        assertEquals(expectedCustomMade, resultProductList.get(0).getProperties().getCustomMade());
        assertEquals(SUPPLYCHAIN_TYPE, resultProductList.get(0).getProperties().getSupplyChainType());
        assertEquals(hazardousMaterialNumber, resultProductList.get(0).getProperties().getHazardousMaterialNumber());
        assertEquals(hazardousMaterialDescription, resultProductList.get(0).getProperties().getHazardousMaterialDescription());
    }

    @Test
    public void shouldSetProductForValidHierarchyIDAndHierarchyLevel() {
        validateProduct(HIERARCHY_ID, HIERARCHY_LEVEL, EXPECTED_HIERARCHIES_PRODUCT);
        validateProduct(" MS ", " 08 ", EXPECTED_HIERARCHIES_PRODUCT);

    }

    @Test
    public void shouldNotSetProductForInValidHierarchyIDAndHierarchyLevel() {
        validateProduct("MS", "05", STRING_NOT_DEFINED);
        validateProduct("AA", "08", STRING_NOT_DEFINED);
    }

    public void validateProduct(final String hierarchyID, final String hierarchyLevel, final String expectedProduct) {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();

        List<I0016Message.HierarchyLevel> hierarchyLevels = sapMessage.getPayload().getArticleHeader().getArticles().get(0).getHierarchyLevel();
        hierarchyLevels.get(0).setHierarchyID(hierarchyID);
        hierarchyLevels.get(0).setHierarchyLevel(hierarchyLevel);
        hierarchyLevels.get(0).setHierarchyNode(HIERARCHY_NODE);

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);

        assertThat(resultProductList.get(0).getHierarchies().getProduct(), is(expectedProduct));

    }

    @Test()
    public void shouldSetBillOfMaterials() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertThat(resultProductList.get(0).getBoms().get(0).getUnitQuantity(), is(BomUnitQuantityEnum.POR));
        assertThat(resultProductList.get(0).getBoms().get(1).getUnitQuantity(), is(BomUnitQuantityEnum.GR));
        assertThat(resultProductList.get(0).getBoms().get(2).getUnitQuantity(), is(BomUnitQuantityEnum.P1));
        assertThat(resultProductList.get(0).getBoms().get(3).getUnitQuantity(), is(BomUnitQuantityEnum.EA));
        assertThat(resultProductList.get(0).getBoms().get(4).getUnitQuantity(), is(BomUnitQuantityEnum.ML));
        assertThat(resultProductList.get(0).getBoms().get(5).getUnitQuantity(), is(BomUnitQuantityEnum.ND));
        assertThat(resultProductList.get(0).getBoms().get(6).getUnitQuantity(), is(BomUnitQuantityEnum.EA));
        assertThat(resultProductList.get(0).getBoms().get(7).getUnitQuantity(), is(BomUnitQuantityEnum.EA));
    }

    @Test()
    public void shouldNotSetBillOfMaterialsForEmptyBomComponentArtNoAndEmptyComponentQty() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertEquals(8, resultProductList.get(0).getBoms().size());
    }

    @Test
    public void shouldThrowNumberFormatExceptionForInvalidComponentQty() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setBomList(Arrays.asList(new I0016Message.Bom("000000000060064573", "8W", "GR")));
        assertThrows(NumberFormatException.class, () -> i0016UpdateParser.parseMessage(sapMessage));
    }

    @Test
    public void setHospGroupIdInGroups() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().setHospOrderingGrpID("1122334");

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertEquals("1122334", resultProductList.get(0).getGroups().getHospOrderingGrpID());
    }

    @Test
    public void setValidHospStkMoveInStoreDispSales() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().setHospStkMovementType(ProductConstants.HOSP_STK_MOVE_TYPE_CODE_AUTOMATIC);

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertEquals(StoreDisplaySales.HospStkMoveType.AUTOMATIC, resultProductList.get(0).getStoreDisplaySales().getHospStkMovementType());
    }

    @Test
    public void setNonValidHospStkMoveInStoreDispSales() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().setHospStkMovementType("faulty");

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertNull(resultProductList.get(0).getStoreDisplaySales().getHospStkMovementType());
    }

    @Test
    public void setNoneHospStkMoveInStoreDispSales() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setDisplayMethod("S");

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertNotNull(resultProductList.get(0).getStoreDisplaySales());
        assertNull(resultProductList.get(0).getStoreDisplaySales().getHospStkMovementType());
    }

    @Test
    public void shouldSetPrimarySizeDescAsOneSize() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        addSizeParameters(sapMessage);
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setArticleCategory("00");
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setAssortmentListType("A");
        com.marksandspencer.extractor.domain.persistence.referencedata.Size size = getDefaultSize();
        when(referenceDataService.getPrimarySize(PRIMARY_SIZE_RANGE_CODE, PRIMARY_SIZE_DESC_ID)).thenReturn(size);
        List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertThat(resultProductList.get(0).getSize().getPrimarySizeDesc(), is(ProductConstants.ONE_SIZE));
        assertThat(resultProductList.get(0).getSize().getPrimarySizePosition(), is(1));
    }

    @Test()
    public void shouldSetProductHierarchies() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        List<ProductHierarchy> productHierarchies = resultProductList.get(0).getProductHierarchies();
        assertThat(productHierarchies.size(), is(8));
        assertProductHierarchyValues(productHierarchies.get(0), "G8-T0441V", HIERARCHY_LEVEL, "PANASONIC");
        assertProductHierarchyValues(productHierarchies.get(1), "G7-T0456", "07", "HOME THEATRE");
        assertProductHierarchyValues(productHierarchies.get(2), "G6-T048", "06", "HOME VIDEO");
        assertProductHierarchyValues(productHierarchies.get(3), "G5-T04", "05", "TECHNOLOGY");
        assertProductHierarchyValues(productHierarchies.get(4), "G4-30", "04", "Gifting");
        assertProductHierarchyValues(productHierarchies.get(5), "G3-05", "03", "HOME FURNISHINGS");
        assertProductHierarchyValues(productHierarchies.get(6), "G2-GM", "02", "GM1");
        assertProductHierarchyValues(productHierarchies.get(7), "MS", "01", "M&S Active Hierarchy");
    }

    private void assertProductHierarchyValues(ProductHierarchy productHierarchy, String nodeId, String level, String nodeDescription) {
        assertThat(productHierarchy.getNodeId(), is(nodeId));
        assertThat(productHierarchy.getLevel(), is(level));
        assertThat(productHierarchy.getNodeDescription(), is(nodeDescription));
    }

    @Test()
    public void shouldNotSetProductHierarchiesIfEmpty() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setHierarchyLevel(null);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertNull(resultProductList.get(0).getProductHierarchies());
    }

    @Test
    public void shouldNotSetProductHierarchiesIfHierarchyIdIsNotMS() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setHierarchyLevel(null);
        final List<I0016Message.HierarchyLevel> hierarchyLevels = new ArrayList<>();
        I0016Message.HierarchyLevel hierarchyLevel8 = new I0016Message.HierarchyLevel();
        hierarchyLevel8.setHierarchyNode("G8-T0441V");
        hierarchyLevel8.setHierarchyLevel(HIERARCHY_LEVEL);
        hierarchyLevel8.setHierarchyID("MS1");
        hierarchyLevel8.setHierarchyNodeDesc("PANASONIC");
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setHierarchyLevel(asList(hierarchyLevel8));
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertNull(resultProductList.get(0).getProductHierarchies());
    }

    private void setUomList(I0016Message.Uom uom) {

        uom.setUomName(EA);
        uom.setLength("20");
        uom.setHeight(TWO_AS_STRING);
        uom.setWidth("5");
        uom.setUoDiso("uoDiso");
        uom.setVolume("0.001");
        uom.setVolumeUoMiso("DMQ");
        uom.setGrossWeight("0.000");
        uom.setWeightUoMiso("KGN");

    }

    private void setFoodUnitList(List<I0016Message.FoodsUnitWeight> foodsUnitWeights) {
        final I0016Message.FoodsUnitWeight foodsUnitWeight = new I0016Message.FoodsUnitWeight();
        foodsUnitWeight.setPackNetContent("12");
        foodsUnitWeight.setUnitNetWeight(TWO_AS_STRING);
        foodsUnitWeight.setSite(SITE);
        foodsUnitWeight.setStartDate(START_DATE);
        foodsUnitWeight.setEndDate(END_DATE);

        final I0016Message.FoodsUnitWeight foodsUnitWeight1 = new I0016Message.FoodsUnitWeight();
        foodsUnitWeight1.setPackNetContent("13");
        foodsUnitWeight1.setUnitNetWeight(TWO_AS_STRING);
        foodsUnitWeight1.setSite("");
        foodsUnitWeight1.setStartDate(START_DATE1);
        foodsUnitWeight1.setEndDate(END_DATE);

        final I0016Message.FoodsUnitWeight foodsUnitWeight2 = new I0016Message.FoodsUnitWeight();
        foodsUnitWeight2.setPackNetContent("13");
        foodsUnitWeight2.setUnitNetWeight(TWO_AS_STRING);
        foodsUnitWeight2.setSite("");
        foodsUnitWeight2.setStartDate(START_DATE2);
        foodsUnitWeight2.setEndDate(END_DATE1);

        final I0016Message.FoodsUnitWeight foodsUnitWeight3 = new I0016Message.FoodsUnitWeight();
        foodsUnitWeight3.setPackNetContent("13");
        foodsUnitWeight3.setUnitNetWeight(TWO_AS_STRING);
        foodsUnitWeight3.setSite("");
        foodsUnitWeight3.setStartDate(FUTURE_START_DATE);
        foodsUnitWeight3.setEndDate(FUTURE_END_DATE);

        foodsUnitWeights.add(foodsUnitWeight);
        foodsUnitWeights.add(foodsUnitWeight1);
        foodsUnitWeights.add(foodsUnitWeight2);
        foodsUnitWeights.add(foodsUnitWeight3);
    }

    @Test
    public void shouldSetDemandPlanningWithOrderStartAndEndDate() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<I0016Message.Site> demandPlanningList = new ArrayList<>();
        final I0016Message.Site demandPlanning = new I0016Message.Site("Z106", "INACTIVE", "20171111", null, null, "20101123", "99991130");
        demandPlanningList.add(demandPlanning);

        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setSite(demandPlanningList);

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);

        assertEquals(1, resultProductList.get(0).getDemandPlanning().size());
        assertThat(resultProductList.get(0).getDemandPlanning().get(0).getActiveForOrderingStart(), is(LocalDate.of(2010, Month.NOVEMBER, 23)));
        assertThat(resultProductList.get(0).getDemandPlanning().get(0).getActiveForOrderingEnd(), is(LocalDate.of(9999, Month.NOVEMBER, 30)));
    }

    @Test
    public void shouldSetDemandPlanningWithNullOrderStartAndEndDate() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<I0016Message.Site> demandPlanningList = new ArrayList<>();
        final I0016Message.Site demandPlanning = new I0016Message.Site("Z106", "INACTIVE", "20171111", null, null, "", "");
        demandPlanningList.add(demandPlanning);

        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setSite(demandPlanningList);

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);

        assertEquals(1, resultProductList.get(0).getDemandPlanning().size());
        assertNull(resultProductList.get(0).getDemandPlanning().get(0).getActiveForOrderingStart());
        assertNull(resultProductList.get(0).getDemandPlanning().get(0).getActiveForOrderingEnd());

    }

    @Test
    public void shouldSetBrandIdAndBrandDesc() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setBrandId("001");
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setBrandDesc("M&S Brand");

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);

        assertThat(resultProductList.get(0).getBrandId(), is("001"));
        assertThat(resultProductList.get(0).getBrandDesc(), is("M&S Brand"));
    }

    @Test
    public void shouldNotSetBrandIdAndBrandDescIfNull() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);

        assertNull(resultProductList.get(0).getBrandId());
        assertNull(resultProductList.get(0).getBrandDesc());
    }

    @Test
    public void shouldSetCustomsTariffs() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016WithTariffType();

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);

        List<Tariffs>  tariffs = resultProductList.get(0).getCustoms().getTariffs();

        assertThat(tariffs.get(0).getFunction(), is("005"));
        assertThat(tariffs.get(0).getCountryCode(), is("GB"));
        assertThat(tariffs.get(0).getRecordType(), is(RecordTypeEnum.TARIFF_01));
        assertThat(tariffs.get(0).getRecordTypeDescription(), is(RecordTypeDescriptionEnum.COMMODITY_CODE));

        assertThat(tariffs.get(0).getTariff().get(0).getStartDate(), is(LocalDate.parse("2018-01-01")));
        assertThat(tariffs.get(0).getTariff().get(0).getEndDate(), is(LocalDate.parse("2019-01-01")));
        assertThat(tariffs.get(0).getTariff().get(0).getTariffCode(), is("XX"));

        assertThat(tariffs.get(1).getRecordType(), is(RecordTypeEnum.TARIFF_02));
        assertThat(tariffs.get(1).getRecordTypeDescription(), is(RecordTypeDescriptionEnum.MEURSING_CODE));

        assertThat(tariffs.get(2).getRecordType(), is(RecordTypeEnum.TARIFF_03));
        assertThat(tariffs.get(2).getRecordTypeDescription(), is(RecordTypeDescriptionEnum.EXCISE_DUTY));

        assertThat(tariffs.get(3).getRecordType(), is(RecordTypeEnum.NOT_DEFINED));
        assertThat(tariffs.get(3).getRecordTypeDescription(), is(RecordTypeDescriptionEnum.NOT_DEFINED));

    }

    @Test
    public void shouldNotSetCustomTariffsIfNull() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);

        assertNull(resultProductList.get(0).getCustoms().getTariffs());
    }

    @Test
    public void shouldSetProductTypeConsignment() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().setArticleType("Z025");
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertEquals(resultProductList.get(0).getProductType(), ProductEnums.ProductType.CONSIGNMENT);
    }

    @Test
    public void shouldSetProductTypeCustomFurnitureArticles() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().setArticleType("Z024");
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertEquals(resultProductList.get(0).getProductType(), ProductEnums.ProductType.CUSTOM_FURNITURE_ARTICLES);
    }

    @Test
    public void shouldSetBomProductUpc() {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).getBomList().get(0).setBomCompIntlArtNo("0012345");
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertEquals("0012345", resultProductList.get(0).getBoms().get(0).getUpc());
    }

    @Test
    public void testLoggerMessageForInvalidStatus() {
        ListAppender<ILoggingEvent> listAppender = startAppender();

        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setCreationStatus(ZERO_TWO_AS_STRING);
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertEquals(0, resultProductList.size());

        List<ILoggingEvent> logsList = listAppender.list;

        assertEquals(Level.INFO, logsList.get(0).getLevel());
        assertEquals("Product not saved due to status 02", logsList.get(0).getMessage());
    }

    @Test
    public void testLoggerMessageForInvalidArticleNumber() {
        ListAppender<ILoggingEvent> listAppender = startAppender();

        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setArticleNo("A23R");
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertEquals(0, resultProductList.size());

        List<ILoggingEvent> logsList = listAppender.list;

        assertEquals(Level.INFO, logsList.get(0).getLevel());
        assertEquals("Product not saved due to invalid article number.", logsList.get(0).getMessage());
    }

    @Test
    public void testLoggerMessageForInvalidArticleCategory() {
        ListAppender<ILoggingEvent> listAppender = startAppender();

        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setArticleCategory("03");
        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertEquals(0, resultProductList.size());

        List<ILoggingEvent> logsList = listAppender.list;

        assertEquals(Level.INFO, logsList.get(0).getLevel());
        assertEquals("Product not saved due to article category 03", logsList.get(0).getMessage());
    }

    @Test
    public void testLoggerMessageForInvalidStatusChangingFromActive() {
        ProductFactory productFactory = new ProductFactory();
        final ListAppender<ILoggingEvent> listAppender = startAppender();

        when(productRepository.findByProductId(productFactory.getProduct_005().getProductId())).thenReturn(productFactory.getProduct_005());

        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setCreationStatus(ZERO_TWO_AS_STRING);

        final List<Product> resultProductList = i0016UpdateParser.parseMessage(sapMessage);
        assertEquals(0, resultProductList.size());

        List<ILoggingEvent> logsList = listAppender.list;

        //asserting log level as WARN to alert SAP team if status changes to 01/02 from 03-07
        assertEquals(Level.WARN, logsList.get(0).getLevel());
        assertEquals("Product: 000000000021200085 not saved due to status change from 05 to 02", logsList.get(0).getMessage());
    }

    ListAppender<ILoggingEvent> startAppender() {
        Logger logger = (Logger) LoggerFactory.getLogger(I0016UpdateParser.class);
        ListAppender<ILoggingEvent> listAppender = new ListAppender<>();
        listAppender.start();
        logger.addAppender(listAppender);
        return listAppender;
    }
}