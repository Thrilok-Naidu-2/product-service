package com.marksandspencer.extractor.util;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.ProductEnums;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class I0016MessageCreatorHelper {
    private static final String BARCODE_SHORT = "12345";

    private static final String BARCODE_MED = "12345678";

    private static final String BARCODE_LONG = "1231231231231";

    public static I0016Message createBareMinimumI0016Message() {
        return createBareMinimumI0016MessageWithGivenArticleNumber("000000898");
    }

    public static I0016Message createBareMinimumI0016MessageWithGivenArticleNumber(String articleNo) {
        final I0016Message message = new I0016Message();
        final I0016Message.Payload payload = new I0016Message.Payload();
        final I0016Message.ArticleHeader articleHeader = new I0016Message.ArticleHeader();
        final List<I0016Message.Article> articleList = new ArrayList<>();
        final I0016Message.Article article = createBareMinimumArticle(articleNo);
        articleList.add(article);
        articleHeader.setArticle(articleList);
        payload.setArticleHeader(articleHeader);
        message.setPayload(payload);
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
        article.setUomList(createMimimumUomList());
        article.setHierarchyLevel(new ArrayList<>());
        article.setSeason(createSeasons());
        article.setPeriodIndicator("M");
        article.setTotalShelfLife("10");
        article.setDemandPlanning(createDemandPlanning());
        return article;
    }

    public static List<I0016Message.Uom> createMimimumUomList() {
        final List<I0016Message.Uom> uomList = new ArrayList<>();
        final I0016Message.Uom uom = new I0016Message.Uom();
        final I0016Message.Ean ean = new I0016Message.Ean();
        ean.setIntlArticleNo(BARCODE_MED);
        ean.setIntlArticleNoCat("Z4");
        uom.setEan(Arrays.asList(ean));
        uomList.add(uom);
        return uomList;
    }

    public static List<I0016Message.Season> createSeasons() {
        List<I0016Message.Season> seasons = new ArrayList();
        seasons.add(new I0016Message.Season(ProductEnums.SeasonCode.WI.name(), "2016"));
        seasons.add(new I0016Message.Season(ProductEnums.SeasonCode.SP.name(), "2017"));
        seasons.add(new I0016Message.Season(ProductEnums.SeasonCode.SU.name(), "2017"));
        seasons.add(new I0016Message.Season(ProductEnums.SeasonCode.AU.name(), "2017"));
        seasons.add(new I0016Message.Season(ProductEnums.SeasonCode.WI.name(), "2017"));
        return seasons;
    }

    public static List<I0016Message.DemandPlanning> createDemandPlanning() {
        List<I0016Message.DemandPlanning> demandPlanning = new ArrayList();
        demandPlanning.add(new I0016Message.DemandPlanning("Z100", "ND", "20161114"));
        demandPlanning.add(new I0016Message.DemandPlanning("Z101", "ND", "20161114"));
        demandPlanning.add(new I0016Message.DemandPlanning("Z100", "ND", "00000000"));
        return demandPlanning;
    }

    public static List<I0016Message.Uom> createUomList() {
        final List<I0016Message.Uom> uomList = new ArrayList<>();
        final I0016Message.Uom uom = new I0016Message.Uom();
        final I0016Message.Ean ean = new I0016Message.Ean();
        final I0016Message.Ean ean2 = new I0016Message.Ean();
        final I0016Message.Ean ean3 = new I0016Message.Ean();
        final I0016Message.Ean ean4 = new I0016Message.Ean();
        ean.setIntlArticleNo(BARCODE_MED);
        ean.setIntlArticleNoCat("Z1");
        ean2.setIntlArticleNo(BARCODE_LONG);
        ean2.setIntlArticleNoCat("Z4");
        ean3.setIntlArticleNo(BARCODE_SHORT);
        ean3.setIntlArticleNoCat("Z3");
        ean4.setIntlArticleNo(BARCODE_SHORT);
        ean4.setIntlArticleNoCat("ZB");
        uom.setEan(Arrays.asList(ean, ean2, ean3, ean4));
        uomList.add(uom);
        return uomList;
    }
}
