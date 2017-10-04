package com.marksandspencer.extractor.domain.kafka;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import com.thoughtworks.xstream.annotations.XStreamImplicit;

import java.util.List;

@XStreamAlias("MnSDocument")
public class I0016Message {

    @XStreamAlias("Header")
    private Header header;

    @XStreamAlias("Payload")
    private Payload payload;

    public static class Header {
        @XStreamAlias("CreatedTimestamp")
        private String createdAt;

        @XStreamAlias("MessageId")
        private String messageId;

        public String getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(final String createdAt) {
            this.createdAt = createdAt;
        }

        public String getMessageId() {
            return messageId;
        }

        public void setMessageId(String messageId) {
            this.messageId = messageId;
        }
    }

    public static class Payload {
        @XStreamAlias("ArticleHeader")
        private ArticleHeader articleHeader;


        public ArticleHeader getArticleHeader() {
            return articleHeader;
        }

        public void setArticleHeader(final ArticleHeader articleHeader) {
            this.articleHeader = articleHeader;
        }
    }

    public static class ArticleHeader {
        @XStreamAlias("ParentArticleNo")
        private String parentArticleNo;

        @XStreamAlias("ArticleType")
        private String articleType;

        @XStreamAlias("ArticleCategory")
        private String articleCategory;

        @XStreamAlias("MerchandiseCat")
        private String merchandiseCat;

        @XStreamImplicit(itemFieldName = "Article")
        private List<Article> article;


        public String getParentArticleNo() {
            return parentArticleNo;
        }

        public void setParentArticleNo(final String parentArticleNo) {
            this.parentArticleNo = parentArticleNo;
        }

        public String getArticleType() {
            return articleType;
        }

        public void setArticleType(final String articleType) {
            this.articleType = articleType;
        }

        public String getArticleCategory() {
            return articleCategory;
        }

        public void setArticleCategory(final String articleCategory) {
            this.articleCategory = articleCategory;
        }

        public String getMerchandiseCat() {
            return merchandiseCat;
        }

        public void setMerchandiseCat(final String merchandiseCat) {
            this.merchandiseCat = merchandiseCat;
        }

        public List<Article> getArticle() {
            return article;
        }

        public void setArticle(final List<Article> article) {
            this.article = article;
        }
    }

    public static class Article {

        @XStreamAlias("ArticleNo")
        private String articleNo;

        @XStreamAlias("ArticleCategory")
        private String articleCategory;

        @XStreamAlias("NetWeight")
        private String netWeight;

        @XStreamAlias("CreationStatus")
        private String creationStatus;

        @XStreamAlias("ArticleDescription")
        private ArticleDescription articleDescription;

        @XStreamImplicit(itemFieldName = "UOM")
        private List<Uom> uomList;

        @XStreamAlias("Stroke")
        private String strokeNumber;

        @XStreamImplicit(itemFieldName = "HierarchyLevel")
        private List<HierarchyLevel> hierarchyLevel;

        @XStreamAlias("ColourCode")
        private String colourCode;

        @XStreamAlias("ColourDesc")
        private String colourDesc;

        @XStreamAlias("ARMethodOutlets")
        private String aRMethodOutlets;

        @XStreamAlias("CommodityCode")
        private String commodityCode;

        @XStreamAlias("BaseUoM")
        private String baseUoM;

        @XStreamAlias("AssortmentListType")
        private String assortmentListType;

        @XStreamAlias("AlcoholPercentage")
        private String alcoholPercentage;

        @XStreamAlias("PrimSizeDesc")
        private String primarySizeDesc;

        @XStreamAlias("SecSizeDesc")
        private String secondarySizeDesc;

        @XStreamAlias("PrimSizeIndex")
        private String primarySizeIndex;

        @XStreamAlias("SecSizeIndex")
        private String secondarySizeIndex;

        @XStreamAlias("EcomExclDesc")
        private String ecomExclusiveIndicator;



//Potentially useful later
//        @XStreamImplicit(itemFieldName = "Characteristic")
//        private List<Characteristic> characteristics;

//        @XStreamAlias("Site")
//        private List<Site> site;

        public String getArticleNo() {
            return articleNo;
        }

        public void setArticleNo(final String articleNo) {
            this.articleNo = articleNo;
        }

        public String getArticleCategory() {
            return articleCategory;
        }

        public void setArticleCategory(final String articleCategory) {
            this.articleCategory = articleCategory;
        }

        public String getNetWeight() {
            return netWeight;
        }

        public void setNetWeight(final String netWeight) {
            this.netWeight = netWeight;
        }

        public String getCreationStatus() {
            return creationStatus;
        }

        public void setCreationStatus(final String creationStatus) {
            this.creationStatus = creationStatus;
        }

        public ArticleDescription getArticleDescription() {
            return articleDescription;
        }

        public void setArticleDescription(final ArticleDescription articleDescription) {
            this.articleDescription = articleDescription;
        }

        public List<Uom> getUomList() {
            return uomList;
        }

        public void setUomList(final List<Uom> uomList) {
            this.uomList = uomList;
        }

        public String getStrokeNumber() {
            return strokeNumber;
        }

        public void setStrokeNumber(final String strokeNumber) {
            this.strokeNumber = strokeNumber;
        }

        public List<HierarchyLevel> getHierarchyLevel() {
            return hierarchyLevel;
        }

        public void setHierarchyLevel(final List<HierarchyLevel> hierarchyLevel) {
            this.hierarchyLevel = hierarchyLevel;
        }

        public String getColourCode() {
            return colourCode;
        }

        public void setColourCode(final String colourCode) {
            this.colourCode = colourCode;
        }

        public String getaRMethodOutlets() {
            return aRMethodOutlets;
        }

        public void setaRMethodOutlets(final String aRMethodOutlets) {
            this.aRMethodOutlets = aRMethodOutlets;
        }

        public String getCommodityCode() {
            return commodityCode;
        }

        public void setCommodityCode(final String commodityCode) {
            this.commodityCode = commodityCode;
        }

        public String getBaseUoM() {
            return baseUoM;
        }

        public void setBaseUoM(final String baseUoM) {
            this.baseUoM = baseUoM;
        }

        public String getAlcoholPercentage() {
            return alcoholPercentage;
        }

        public void setAlcoholPercentage(final String alcoholPercentage) {
            this.alcoholPercentage = alcoholPercentage;
        }

        public String getPrimarySizeDesc() {
            return primarySizeDesc;
        }

        public void setPrimarySizeDesc(String primarySizeDesc) {
            this.primarySizeDesc = primarySizeDesc;
        }

        public String getSecondarySizeDesc() {
            return secondarySizeDesc;
        }

        public void setSecondarySizeDesc(String secondarySizeDesc) {
            this.secondarySizeDesc = secondarySizeDesc;
        }

        public String getPrimarySizeIndex() {
            return primarySizeIndex;
        }

        public void setPrimarySizeIndex(String primarySizeIndex) {
            this.primarySizeIndex = primarySizeIndex;
        }

        public String getSecondarySizeIndex() {
            return secondarySizeIndex;
        }

        public void setSecondarySizeIndex(String secondarySizeIndex) {
            this.secondarySizeIndex = secondarySizeIndex;
        }

        public String getColourDesc() {
            return colourDesc;
        }

        public void setColourDesc(String colourDesc) {
            this.colourDesc = colourDesc;
        }

        public String getEcomExclusiveIndicator() {
            return ecomExclusiveIndicator;
        }

        public void setEcomExclusiveIndicator(String ecomExclusiveIndicator) {
            this.ecomExclusiveIndicator = ecomExclusiveIndicator;
        }

        public String getAssortmentListType() {
            return assortmentListType;
        }

        public void setAssortmentListType(String assortmentListType) {
            this.assortmentListType = assortmentListType;
        }


        //        public List<Site> getSite() {
//            return site;
//        }
//
//        public void setSite(final List<Site> site) {
//            this.site = site;
//        }

        public Boolean containsAlcohol() {
            try {
                return alcoholPercentage == null ? null : Double.parseDouble(alcoholPercentage) > 0;
            } catch (NumberFormatException e) {
                return null;
            }
        }
//potentially useful later
//        public List<Characteristic> getCharacteristics() {
//            return characteristics;
//        }
//
//        public void setCharacteristics(List<Characteristic>  characteristics) {
//            this.characteristics = characteristics;
//        }
    }

    public static class Ean {
        @XStreamAlias("IntlArticleNo")
        private String intlArticleNo;

        public String getIntlArticleNo() {
            return intlArticleNo;
        }

        public void setIntlArticleNo(final String intlArticleNo) {
            this.intlArticleNo = intlArticleNo;
        }

        @XStreamAlias("IntlArticleNoCat")
        private String intlArticleNoCat;

        public String getIntlArticleNoCat() {
            return intlArticleNoCat;
        }

        public void setIntlArticleNoCat(String intlArticleNoCat) {
            this.intlArticleNoCat = intlArticleNoCat;
        }
    }

    public static class UoMArtText {

        @XStreamAlias("UoMArticleDesc")
        private String uoMArticleDesc;

        @XStreamAlias("LangKeyISO")
        private String langKeyIso;



        public String getUoMArticleDesc() {
            return uoMArticleDesc;
        }

        public void setUoMArticleDesc(final String uoMArticleDesc) {
            this.uoMArticleDesc = uoMArticleDesc;
        }

        public String getLangKeyIso() {
            return langKeyIso;
        }

        public void setLangKeyIso(String langKeyIso) {
            this.langKeyIso = langKeyIso;
        }
    }

    public static class Uom {

        @XStreamImplicit(itemFieldName = "EAN")
        private List<Ean> ean;

        @XStreamAlias("UoM")
        private String uomName;

        @XStreamAlias("UoMArtText")
        private UoMArtText uoMArtText;

        public List<Ean> getEan() {
            return ean;
        }

        public void setEan(final List<Ean> ean) {
            this.ean = ean;
        }

        public String getUomName() {
            return uomName;
        }

        public void setUomName(final String uomName) {
            this.uomName = uomName;
        }

        public UoMArtText getUoMArtText() {
            return uoMArtText;
        }

        public void setUoMArtText(final UoMArtText uoMArtText) {
            this.uoMArtText = uoMArtText;
        }
    }

    public static class HierarchyLevel {
        @XStreamAlias("HierarchyLevel")
        private String hierarchyLevel;

        @XStreamAlias("HierarchyNode")
        private String hierarchyNode;

        public String getHierarchyLevel() {
            return hierarchyLevel;
        }

        public void setHierarchyLevel(final String hierarchyLevel) {
            this.hierarchyLevel = hierarchyLevel;
        }

        public String getHierarchyNode() {
            return hierarchyNode;
        }

        public void setHierarchyNode(final String hierarchyNode) {
            this.hierarchyNode = hierarchyNode;
        }
    }

    public static class ArticleDescription {
        @XStreamAlias("ArticleDesc")
        private String articleDesc;

        public String getLangKeyIso() {
            return langKeyIso;
        }

        public void setLangKeyIso(final String langKeyIso) {
            this.langKeyIso = langKeyIso;
        }

        @XStreamAlias("LangKeyISO")
        private String langKeyIso;

        public String getArticleDesc() {
            return articleDesc;
        }

        public void setArticleDesc(final String articleDesc) {
            this.articleDesc = articleDesc;
        }
    }

//    public static class Site {
//        @XStreamAlias("AgeRestrictionCode")
//        private String ageRestrictionCode;
//
//        public String getAgeRestrictionCode() {
//            return ageRestrictionCode;
//        }
//
//        public void setAgeRestrictionCode(final String ageRestrictionCode) {
//            this.ageRestrictionCode = ageRestrictionCode;
//        }
//    }

// Potentially useful later
//    public static class Characteristic {
//        @XStreamAlias("CharacteristicName")
//        private String name;
//
//        @XStreamAlias("CharacteristicValue")
//        private String value;
//
//        public String getName() {
//            return name;
//        }
//
//        public void setName(String name) {
//            this.name = name;
//        }
//
//        public String getValue() {
//            return value;
//        }
//
//        public void setValue(String value) {
//            this.value = value;
//        }
//    }



    public Header getHeader() {
        return header;
    }

    public void setHeader(final Header header) {
        this.header = header;
    }

    public Payload getPayload() {
        return payload;
    }

    public void setPayload(final Payload payload) {
        this.payload = payload;
    }
}
