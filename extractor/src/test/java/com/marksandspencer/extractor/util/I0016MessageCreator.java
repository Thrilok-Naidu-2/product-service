package com.marksandspencer.extractor.util;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.kafka.ProductConstants;
import com.marksandspencer.extractor.domain.persistence.ProductEnums;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class I0016MessageCreator {
    private static final String BARCODE_SHORT = "12345";

    private static final String BARCODE_MED = "12345678";

    private static final String BARCODE_LONG = "1231231231231";

    private static final String BARCODE_UPCA = "182289010021";

    private static final String CREATED_ON = "20110217";

    private static final String CREATED_AT = "2017-03-14T13:23:03";

    private static final String MESSAGE_ID = "58C5FE66B1B62510E10080000A9020E8";

    private static final String IDOC_NUM = "0000000011600593";

    private static final String DEMAND_PLANNING_COUNTRY_VALID = "Z102";

    private static final String ONE_POINT_ZERO = "1.000";

    private static final String FOUR_HUNDRED_POINT_ZERO = "400.0000";

    private static final String UoDISO = "CMT";

    private static final String WEIGHT_UoM_ISO = "KGM";

    private static final String VOLUME_UoM_ISO = "CMQ";

    private static final String DIS = "DIS";

    private static final String VENDOR_NO = "M00092";

    private static final String FACTORY_NO = "1000004092";

    private static final String BLANK = "";

    private static final String WHITE_SPACE = "  ";

    private static final String REG_VENDOR_FLAG_TRUE_1 = "X";

    private static final String REG_VENDOR_FLAG_TRUE_2 = "x";

    private static final String EA = "EA";

    private static final String ND = "ND";

    private static final String HIERARCHY_ID = "MS";

    private static final String ARTICLE_NO = "000000000021200085";

    public static I0016Message createBareMinimumI0016Message() {
        return createBareMinimumI0016MessageWithGivenArticleNumber("000000898");
    }

    public static I0016Message createBareMinimumI0016WithTariffType() {
        I0016Message i0016Message = createBareMinimumI0016Message();
        i0016Message.getPayload().getArticleHeader().getArticles().get(0).setTariffTypes(createTariffType());
        return i0016Message;
    }

    public static List<I0016Message.TariffType> createTariffType() {
        final List<I0016Message.TariffType> tariffTypes = new ArrayList<>();

        I0016Message.TariffType tariffType = new I0016Message.TariffType();
        tariffType.setFunction("005");
        tariffType.setCountryCode("GB");
        tariffType.setRecordType("TARIFF01");
        tariffType.setRecordTypeDescription("COMMODITY CODE");
        tariffType.setTariffCodes(createTariffCode());

        I0016Message.TariffType tariffType1 = new I0016Message.TariffType();
        tariffType1.setFunction("006");
        tariffType1.setCountryCode("EB");
        tariffType1.setRecordType("TARIFF02");
        tariffType1.setRecordTypeDescription("MEURSING CODE");
        tariffType1.setTariffCodes(createTariffCode());

        I0016Message.TariffType tariffType2 = new I0016Message.TariffType();
        tariffType2.setFunction("007");
        tariffType2.setCountryCode("SA");
        tariffType2.setRecordType("TARIFF03");
        tariffType2.setRecordTypeDescription("EXCISE DUTY CODE");
        tariffType2.setTariffCodes(createTariffCode());

        I0016Message.TariffType tariffType3 = new I0016Message.TariffType();
        tariffType3.setFunction("009");
        tariffType3.setCountryCode("USA");
        tariffType3.setRecordType("TARIFF04");
        tariffType3.setRecordTypeDescription("DUTY DUTY");
        tariffType3.setTariffCodes(createTariffCode());

        tariffTypes.add(tariffType);
        tariffTypes.add(tariffType1);
        tariffTypes.add(tariffType2);
        tariffTypes.add(tariffType3);
        return tariffTypes;
    }

    public static List<I0016Message.TariffCode> createTariffCode() {
        final List<I0016Message.TariffCode> tariffCodes = new ArrayList<>();
        I0016Message.TariffCode tariffCode = new I0016Message.TariffCode();
        tariffCode.setStartDate("20180101");
        tariffCode.setEndDate("20190101");
        tariffCode.setTariffCode("XX");
        tariffCodes.add(tariffCode);
        return tariffCodes;
    }

    public static I0016Message createBareMinimumI0016MessageForReconciliation() {
        I0016Message i0016Message = createBareMinimumI0016MessageWithGivenArticleNumber(ARTICLE_NO);
        i0016Message.getPayload().getArticleHeader().getArticles().get(0).setArticleCategory("01");
        return i0016Message;
    }

    public static I0016Message createBareMinimumI0016MessageForReconciliationWithNewIdoc() {
        I0016Message i0016Message = createBareMinimumI0016MessageWithGivenArticleNumber(ARTICLE_NO);
        i0016Message.getHeader().setMessageId("58C5FE66B1B62510E10080000A9020UPDATED");
        i0016Message.getHeader().getIntegrationExtension().setiDocNum("0000000011600596");
        i0016Message.getPayload().getArticleHeader().getArticles().get(0).setArticleNo("000000000021200086");
        i0016Message.getPayload().getArticleHeader().getArticles().get(0).setArticleCategory("02");

        return i0016Message;
    }

    public static I0016Message createBareMinimumMessageForReconciliationWithMessageIdUpdated() {
        I0016Message i0016Message = createBareMinimumI0016MessageWithGivenArticleNumber(ARTICLE_NO);
        i0016Message.getHeader().setMessageId("58C5FE66B1B62510E1008000UPDATED");
        return i0016Message;
    }

    public static I0016Message createBareMinimumI0016MessageWithGivenArticleNumber(String articleNo) {
        final I0016Message message = new I0016Message();

        final I0016Message.Header header = new I0016Message.Header();
        header.setMessageId(MESSAGE_ID);
        header.setCreatedAt(CREATED_AT);
        message.setHeader(header);

        final I0016Message.IntegrationExtension integrationExtension = new I0016Message.IntegrationExtension();
        integrationExtension.setiDocNum(IDOC_NUM);
        header.setIntegrationExtension(integrationExtension);

        final I0016Message.Payload payload = new I0016Message.Payload();
        message.setPayload(payload);

        final I0016Message.ArticleHeader articleHeader = new I0016Message.ArticleHeader();
        payload.setArticleHeader(articleHeader);

        final List<I0016Message.Article> articleList = new ArrayList<>(1);
        final I0016Message.Article article = createBareMinimumArticle(articleNo);
        articleList.add(article);
        articleHeader.setArticles(articleList);
        articleHeader.setParentArticleNo("000000000021200085");
        articleHeader.setMerchandiseCat("A51020102");
        articleHeader.setArticleType("Z001");

        return message;
    }

    public static I0016Message.Article createBareMinimumArticle() {
        return createBareMinimumArticle("000000898");
    }

    public static I0016Message.Article createBareMinimumArticle(String articleNo) {
        final I0016Message.Article article = new I0016Message.Article();
        article.setArticleCategory("02");
        article.setCreationStatus("05");
        article.setBarcodeIndicator("X");
        article.setArticleNo(articleNo);
        article.setAssortmentListType("A");
        article.setPriceBandCategoryDesc("Good");
        final List<I0016Message.Tax> taxList = new ArrayList<>();
        I0016Message.Tax tax = new I0016Message.Tax();
        tax.setOutputTaxCat1("1");
        tax.setOutputTaxClass1("1");
        tax.setDepCtryISO("GB");
        taxList.add(tax);
        article.setTax(taxList);

        List<I0016Message.ArticleDescription> articleDescriptionList = new ArrayList<>();
        I0016Message.ArticleDescription articleDescription = new I0016Message.ArticleDescription();
        articleDescription.setArticleDesc("s");
        articleDescriptionList.add(articleDescription);
        article.setArticleDescription(articleDescriptionList);
        article.setUomList(createMinimumUomList());

        List<I0016Message.HierarchyLevel> hierarchyLevels = createDefaultProductHierarchies();
        article.setHierarchyLevel(hierarchyLevels);
        article.setSeason(createSeasons());
        article.setPeriodIndicator("M");
        article.setTotalShelfLife("10");
        article.setSite(createValidDemandPlanningList());
        article.setCommodityCode("1904101000");
        article.setCreatedOn(CREATED_ON);
        article.setBomList(createBomList());
        article.setStorageConditions("A");
        article.setDeliveryMethod("B");
        article.setDeliveryMethodStartDate("99991231");
        article.setHazardousMaterialNo("000000000000003164");
        return article;
    }

    private static List<I0016Message.HierarchyLevel> createDefaultProductHierarchies() {

        final List<I0016Message.HierarchyLevel> hierarchyLevels = new ArrayList<>();

        I0016Message.HierarchyLevel hierarchyLevel8 = new I0016Message.HierarchyLevel();
        hierarchyLevel8.setHierarchyNode("G8-T0441V");
        hierarchyLevel8.setHierarchyLevel("08");
        hierarchyLevel8.setHierarchyID(HIERARCHY_ID);
        hierarchyLevel8.setHierarchyNodeDesc("PANASONIC");

        I0016Message.HierarchyLevel hierarchyLevel7 = new I0016Message.HierarchyLevel();
        hierarchyLevel7.setHierarchyNode("G7-T0456");
        hierarchyLevel7.setHierarchyLevel("07");
        hierarchyLevel7.setHierarchyID(HIERARCHY_ID);
        hierarchyLevel7.setHierarchyNodeDesc("HOME THEATRE");

        I0016Message.HierarchyLevel hierarchyLevel6 = new I0016Message.HierarchyLevel();
        hierarchyLevel6.setHierarchyNode("G6-T048");
        hierarchyLevel6.setHierarchyLevel("06");
        hierarchyLevel6.setHierarchyID(HIERARCHY_ID);
        hierarchyLevel6.setHierarchyNodeDesc("HOME VIDEO");

        I0016Message.HierarchyLevel hierarchyLevel5 = new I0016Message.HierarchyLevel();
        hierarchyLevel5.setHierarchyNode("G5-T04");
        hierarchyLevel5.setHierarchyLevel("05");
        hierarchyLevel5.setHierarchyID(HIERARCHY_ID);
        hierarchyLevel5.setHierarchyNodeDesc("TECHNOLOGY");

        I0016Message.HierarchyLevel hierarchyLevel4 = new I0016Message.HierarchyLevel();
        hierarchyLevel4.setHierarchyNode("G4-30");
        hierarchyLevel4.setHierarchyLevel("04");
        hierarchyLevel4.setHierarchyID(HIERARCHY_ID);
        hierarchyLevel4.setHierarchyNodeDesc("Gifting");

        I0016Message.HierarchyLevel hierarchyLevel3 = new I0016Message.HierarchyLevel();
        hierarchyLevel3.setHierarchyNode("G3-05");
        hierarchyLevel3.setHierarchyLevel("03");
        hierarchyLevel3.setHierarchyID(HIERARCHY_ID);
        hierarchyLevel3.setHierarchyNodeDesc("HOME FURNISHINGS");

        I0016Message.HierarchyLevel hierarchyLevel2 = new I0016Message.HierarchyLevel();
        hierarchyLevel2.setHierarchyNode("G2-GM");
        hierarchyLevel2.setHierarchyLevel("02");
        hierarchyLevel2.setHierarchyID(HIERARCHY_ID);
        hierarchyLevel2.setHierarchyNodeDesc("GM1");

        I0016Message.HierarchyLevel hierarchyLevel1 = new I0016Message.HierarchyLevel();
        hierarchyLevel1.setHierarchyNode("MS");
        hierarchyLevel1.setHierarchyLevel("01");
        hierarchyLevel1.setHierarchyID(HIERARCHY_ID);
        hierarchyLevel1.setHierarchyNodeDesc("M&S Active Hierarchy");

        hierarchyLevels.addAll(Arrays.asList(hierarchyLevel8, hierarchyLevel7, hierarchyLevel6, hierarchyLevel5, hierarchyLevel4, hierarchyLevel3, hierarchyLevel2, hierarchyLevel1));

        return hierarchyLevels;
    }

    public static List<I0016Message.Uom> createMinimumUomList() {
        final List<I0016Message.Uom> uomList = new ArrayList<>();
        final I0016Message.Uom uom = new I0016Message.Uom();
        final I0016Message.Ean ean = new I0016Message.Ean();
        ean.setIntlArticleNo(BARCODE_MED);
        ean.setIntlArticleNoCat("Z1");
        uom.setEan(Collections.singletonList(ean));
        uom.setMainIntlArticleNo(BARCODE_MED);
        uomList.add(uom);
        return uomList;
    }

    public static List<I0016Message.Season> createSeasons() {
        List<I0016Message.Season> seasons = new ArrayList<>(5);
        seasons.add(new I0016Message.Season(ProductEnums.SeasonCode.WI.name(), "2016"));
        seasons.add(new I0016Message.Season(ProductEnums.SeasonCode.SP.name(), "2017"));
        seasons.add(new I0016Message.Season(ProductEnums.SeasonCode.SU.name(), "2017"));
        seasons.add(new I0016Message.Season(ProductEnums.SeasonCode.AU.name(), "2017"));
        seasons.add(new I0016Message.Season(ProductEnums.SeasonCode.WI.name(), "2017"));
        return seasons;
    }

    public static List<I0016Message.Site> createDemandPlanning() {
        List<I0016Message.Site> demandPlanning = new ArrayList<>(3);
        demandPlanning.add(new I0016Message.Site("Z100", ND, "20161114", "2517", "STANDARD TRADE", "20100430", "20300521"));
        demandPlanning.add(new I0016Message.Site("Z101", ND, "20161114", "2520", "TO GO", "20110430", "99991230"));
        demandPlanning.add(new I0016Message.Site("Z100", ND, "00000000", "2590", "MEALS", "20110430", "99991230"));
        return demandPlanning;
    }

    // TODO - should createDemandPlanning() above be return valid demand planning sites?
    // ie. demand planning sites that will be parsed by the parser
    public static List<I0016Message.Site> createValidDemandPlanningList() {
        final List<I0016Message.Site> demandPlanningList = new ArrayList<>();

        demandPlanningList.add(createValidDemandPlanning());

        return demandPlanningList;
    }

    public static List<I0016Message.Uom> createUomList() {
        final List<I0016Message.Uom> uomList = new ArrayList<>(1);
        final I0016Message.Uom uom = new I0016Message.Uom();
        final I0016Message.Ean ean = new I0016Message.Ean();
        final I0016Message.Ean ean2 = new I0016Message.Ean();
        final I0016Message.Ean ean3 = new I0016Message.Ean();
        final I0016Message.Ean ean4 = new I0016Message.Ean();
        final I0016Message.Ean ean5 = new I0016Message.Ean();
        uom.setUomName(EA);
        ean.setIntlArticleNo(BARCODE_MED);
        ean.setIntlArticleNoCat("Z1");
        ean2.setIntlArticleNo(BARCODE_LONG);
        ean2.setIntlArticleNoCat("Z4");
        ean3.setIntlArticleNo(BARCODE_MED);
        ean3.setIntlArticleNoCat("ZB");
        ean4.setIntlArticleNo(BARCODE_SHORT);
        ean4.setIntlArticleNoCat("Z3");
        ean5.setIntlArticleNo(BARCODE_UPCA);
        ean5.setIntlArticleNoCat("ZD");
        uom.setEan(Arrays.asList(ean, ean2, ean3, ean4, ean5));
        uom.setMainIntlArticleNo(BARCODE_MED);
        uomList.add(uom);
        return uomList;
    }

    public static List<I0016Message.Uom> createUomListWithMainIntlArticleNo() {
        final List<I0016Message.Uom> uomList = new ArrayList<>();
        final I0016Message.Uom uom = new I0016Message.Uom();
        uom.setUomName(EA);
        uom.setMainIntlArticleNo("06478636");
        uomList.add(uom);
        return uomList;
    }


    public static List<I0016Message.Uom> createUomListForPack(final String uomName) {
        final List<I0016Message.Uom> uomList = new ArrayList<>(1);
        final I0016Message.Uom uom = new I0016Message.Uom();
        final I0016Message.Ean ean = new I0016Message.Ean();
        uom.setUomName(uomName);
        uom.setUomToBaseUoMNumerator("1");
        uom.setLength(ONE_POINT_ZERO);
        uom.setWidth(ONE_POINT_ZERO);
        uom.setHeight(ONE_POINT_ZERO);
        uom.setVolume(ONE_POINT_ZERO);
        uom.setGrossWeight(FOUR_HUNDRED_POINT_ZERO);
        uom.setUoDiso(UoDISO);
        uom.setWeightUoMiso(WEIGHT_UoM_ISO);
        uom.setVolumeUoMiso(VOLUME_UoM_ISO);
        ean.setIntlArticleNo(BARCODE_MED);
        ean.setIntlArticleNoCat("Z1");
        uom.setEan(Arrays.asList(ean));
        uomList.add(uom);
        return uomList;
    }

    public static List<I0016Message.FoodsTrayWeight> createFoodTrayWeight() {
        final List<I0016Message.FoodsTrayWeight> foodsTrayWeightList = new ArrayList<I0016Message.FoodsTrayWeight>();
        I0016Message.FoodsTrayWeight foodsTrayWeight1 = new I0016Message.FoodsTrayWeight();
        foodsTrayWeight1.setVendorNetWeight(ONE_POINT_ZERO);
        foodsTrayWeight1.setStartDate("20121010");
        foodsTrayWeight1.setEndDate("20180407");
        I0016Message.FoodsTrayWeight foodsTrayWeight2 = new I0016Message.FoodsTrayWeight();
        foodsTrayWeight2.setVendorNetWeight(FOUR_HUNDRED_POINT_ZERO);
        foodsTrayWeight2.setStartDate("20180408");
        foodsTrayWeight2.setEndDate("99991231");
        foodsTrayWeightList.add(foodsTrayWeight1);
        foodsTrayWeightList.add(foodsTrayWeight2);
        return foodsTrayWeightList;
    }

    public static List<I0016Message.ArticleDescription> createArticleDescription() {
        final List<I0016Message.ArticleDescription> articleDescriptionList = new ArrayList<>(1);
        final I0016Message.ArticleDescription articleDescription = new I0016Message.ArticleDescription();
        articleDescription.setArticleDesc("Chocolate Cake");
        articleDescription.setLangKeyIso("EN");
        articleDescriptionList.add(articleDescription);
        return articleDescriptionList;
    }

    public static I0016Message createBareMinimumI0016MessageWithNumberOfServing(String baseUoMNumerator, String baseUoMDenominator) {
        final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
        final List<I0016Message.Uom> uomList = new ArrayList<>();

        I0016Message.Uom uom = new I0016Message.Uom();

        uom.setUomName(ProductConstants.UoM_POR);
        uom.setUomToBaseUoMNumerator(baseUoMNumerator);
        uom.setUoMToBaseUoMDenominator(baseUoMDenominator);
        uomList.add(uom);

        uom = new I0016Message.Uom();
        uom.setUomName(EA);

        List<I0016Message.Ean> eanList = new ArrayList<>();
        uom.setEan(eanList);

        I0016Message.Ean ean = new I0016Message.Ean();
        ean.setIntlArticleNo("UPC-ZZ");
        ean.setIntlArticleNoCat("ZZ");
        eanList.add(ean);

        uomList.add(uom);

        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setUomList(uomList);

        sapMessage.getPayload().getArticleHeader().getArticles().get(0).setBaseUoM(EA);

        return sapMessage;
    }

    private static I0016Message.Site createValidDemandPlanning() {
        return new I0016Message.Site(DEMAND_PLANNING_COUNTRY_VALID, ND, "20161114", "2519", "WINES & DRINKS", "20180213", "99991230");
    }

    public static List<I0016Message.Vendor> createValidVendorList() {
        List<I0016Message.Vendor> vendorList = new ArrayList<>(5);
        vendorList.add(new I0016Message.Vendor("M00091", "1000004092", REG_VENDOR_FLAG_TRUE_1));
        vendorList.add(new I0016Message.Vendor("M02319", "1000009115", REG_VENDOR_FLAG_TRUE_2));
        vendorList.add(new I0016Message.Vendor("M09664", "1000003478", null));
        vendorList.add(new I0016Message.Vendor("M09662", BLANK, null));
        vendorList.add(new I0016Message.Vendor("M09663", null, null));
        return vendorList;
    }

    public static List<I0016Message.Vendor> createInValidVendorList() {
        List<I0016Message.Vendor> vendorList = Arrays.asList(
                new I0016Message.Vendor(BLANK, FACTORY_NO, REG_VENDOR_FLAG_TRUE_1),
                new I0016Message.Vendor(WHITE_SPACE, FACTORY_NO, REG_VENDOR_FLAG_TRUE_1),
                new I0016Message.Vendor(null, FACTORY_NO, REG_VENDOR_FLAG_TRUE_1),
                new I0016Message.Vendor(BLANK, BLANK, null),
                new I0016Message.Vendor(null, null, null),
                new I0016Message.Vendor(null, null, REG_VENDOR_FLAG_TRUE_1));
        return vendorList;
    }

    public static List<I0016Message.Vendor> createFactoryListSetFalse() {
        //True if value is 'X' or'x' else false
        final List<I0016Message.Vendor> vendorList = new ArrayList<>(4);
        vendorList.add(new I0016Message.Vendor(VENDOR_NO, FACTORY_NO, WHITE_SPACE));
        vendorList.add(new I0016Message.Vendor(VENDOR_NO, FACTORY_NO, BLANK));
        vendorList.add(new I0016Message.Vendor(VENDOR_NO, FACTORY_NO, "Z"));
        vendorList.add(new I0016Message.Vendor(VENDOR_NO, FACTORY_NO, null));
        return vendorList;
    }

    public static List<I0016Message.Vendor> createFactoryListSetTrue() {
        //True if value is 'X' or'x' else false
        final List<I0016Message.Vendor> vendorList = new ArrayList<>(4);
        vendorList.add(new I0016Message.Vendor(VENDOR_NO, FACTORY_NO, REG_VENDOR_FLAG_TRUE_1));
        vendorList.add(new I0016Message.Vendor(VENDOR_NO, FACTORY_NO, REG_VENDOR_FLAG_TRUE_1 + WHITE_SPACE));
        vendorList.add(new I0016Message.Vendor(VENDOR_NO, FACTORY_NO, REG_VENDOR_FLAG_TRUE_2));
        vendorList.add(new I0016Message.Vendor(VENDOR_NO, FACTORY_NO, REG_VENDOR_FLAG_TRUE_2 + WHITE_SPACE));
        return vendorList;
    }

    public static List<I0016Message.Bom> createBomList() {
        final List<I0016Message.Bom> bomList = new ArrayList<>(10);
        bomList.add(new I0016Message.Bom("000000000060064565", "1.000", "POR"));
        bomList.add(new I0016Message.Bom("000000000060064566", "2.000", "GR"));
        bomList.add(new I0016Message.Bom("000000000060064567", "3.000", "P1"));
        bomList.add(new I0016Message.Bom("000000000060064568", "4.000", EA));
        bomList.add(new I0016Message.Bom("000000000060064569", "5.000", "ML"));
        bomList.add(new I0016Message.Bom("000000000060064570", "6.000", ND));
        bomList.add(new I0016Message.Bom("000000000060064571", "7.000", "TEST"));
        bomList.add(new I0016Message.Bom("000000000060064572", "8.000", ""));
        bomList.add(new I0016Message.Bom("", "9.000", ""));
        bomList.add(new I0016Message.Bom("000000000060064573", "", ""));
        bomList.add(new I0016Message.Bom("", "", ""));
        return bomList;
    }
}
