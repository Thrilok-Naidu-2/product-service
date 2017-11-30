package com.marksandspencer.extractor.domain.kafka;

import com.fasterxml.jackson.annotation.JsonProperty;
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

        public void setMessageId(final String messageId) {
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

        @XStreamImplicit(itemFieldName = "Season")
        private List<Season> season;

        @XStreamAlias("EcomExclDesc")
        private String ecomExclusiveIndicator;


        @XStreamAlias("BarcodeReqInd")
        private String barcodeIndicator;

        @XStreamAlias("TotalShelfLife")
        private String totalShelfLife;

        @XStreamAlias("SLEDPeriodInd")
        private String periodIndicator;

        @XStreamImplicit(itemFieldName = "Site")
        private List<DemandPlanning> demandPlanning;

        @XStreamAlias("NetContents")
        private String netContents;

        @XStreamAlias("ContentUnitISO")
        private String contentUnitISO;

        @XStreamAlias("OrderType")
        private String orderType;

        @XStreamAlias("DisplayMethod")
        private String displayMethod;

        public String getOrderType() {
            return orderType;
        }

        public void setOrderType(String orderType) {
            this.orderType = orderType;
        }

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

        public void setPrimarySizeDesc(final String primarySizeDesc) {
            this.primarySizeDesc = primarySizeDesc;
        }

        public String getSecondarySizeDesc() {
            return secondarySizeDesc;
        }

        public void setSecondarySizeDesc(final String secondarySizeDesc) {
            this.secondarySizeDesc = secondarySizeDesc;
        }

        public String getPrimarySizeIndex() {
            return primarySizeIndex;
        }

        public void setPrimarySizeIndex(final String primarySizeIndex) {
            this.primarySizeIndex = primarySizeIndex;
        }

        public String getSecondarySizeIndex() {
            return secondarySizeIndex;
        }

        public void setSecondarySizeIndex(final String secondarySizeIndex) {
            this.secondarySizeIndex = secondarySizeIndex;
        }

        public String getColourDesc() {
            return colourDesc;
        }

        public void setColourDesc(final String colourDesc) {
            this.colourDesc = colourDesc;
        }

        public String getEcomExclusiveIndicator() {
            return ecomExclusiveIndicator;
        }

        public void setEcomExclusiveIndicator(final String ecomExclusiveIndicator) {
            this.ecomExclusiveIndicator = ecomExclusiveIndicator;
        }

        public String getAssortmentListType() {
            return assortmentListType;
        }

        public void setAssortmentListType(final String assortmentListType) {
            this.assortmentListType = assortmentListType;
        }

        public Boolean containsAlcohol() {
            try {
                return alcoholPercentage == null ? null : Double.parseDouble(alcoholPercentage) > 0;
            } catch (NumberFormatException e) {
                return null;
            }
        }

        public List<Season> getSeasonList() {
            return getSeason();
        }

        public void setSeasonList(final List<Season> seasonList) {
            this.setSeason(seasonList);
        }

        public List<Season> getSeason() {
            return season;
        }

        public void setSeason(final List<Season> seasons) {
            this.season = seasons;
        }

        public String getBarcodeIndicator() {
            return barcodeIndicator;
        }

        public void setBarcodeIndicator(final String barcodeIndicator) {
            this.barcodeIndicator = barcodeIndicator;
        }


        public String getTotalShelfLife() {
            return totalShelfLife;
        }

        public void setTotalShelfLife(final String totalShelfLife) {
            this.totalShelfLife = totalShelfLife;
        }

        public String getPeriodIndicator() {
            return periodIndicator;
        }

        public void setPeriodIndicator(final String periodIndicator) {
            this.periodIndicator = periodIndicator;
        }

        public List<DemandPlanning> getDemandPlanning() {
            return demandPlanning;
        }

        public void setDemandPlanning(List<DemandPlanning> demandPlanning) {
            this.demandPlanning = demandPlanning;
        }

        public String getNetContents() {
            return netContents;
        }

        public void setNetContents(String netContents) {
            this.netContents = netContents;
        }

        public String getContentUnitISO() {
            return contentUnitISO;
        }

        public void setContentUnitISO(String contentUnitISO) {
            this.contentUnitISO = contentUnitISO;
        }

        public String getDisplayMethod() {
            return displayMethod;
        }

        public void setDisplayMethod(String displayMethod) {
            this.displayMethod = displayMethod;
        }
    }

    public static class Ean {
        @XStreamAlias("IntlArticleNo")
        private String intlArticleNo;

        @XStreamAlias("IntlArticleNoCat")
        private String intlArticleNoCat;

        public String getIntlArticleNo() {
            return intlArticleNo;
        }

        public void setIntlArticleNo(final String intlArticleNo) {
            this.intlArticleNo = intlArticleNo;
        }

        public String getIntlArticleNoCat() {
            return intlArticleNoCat;
        }

        public void setIntlArticleNoCat(final String intlArticleNoCat) {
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

        public void setLangKeyIso(final String langKeyIso) {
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

        @XStreamAlias("Length")
        private String length;

        @XStreamAlias("Height")
        private String height;

        @XStreamAlias("Width")
        private String width;

        @XStreamAlias("UoDISO")
        private String uoDiso;

        @XStreamAlias("volume")
        private String volume;

        @XStreamAlias("VolumeUoMISO")
        private String volumeUoMiso;

        @XStreamAlias("GrossWeight")
        private String grossWeight;

        @XStreamAlias("FoodsUnitWeight")
        private FoodsUnitWeight foodsUnitWeight;

        @XStreamAlias("WeightUoMISO")
        private String weightUoMiso;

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

        public String getLength() {
            return length;
        }

        public void setLength(String length) {
            this.length = length;
        }

        public String getHeight() {
            return height;
        }

        public void setHeight(String height) {
            this.height = height;
        }

        public String getWidth() {
            return width;
        }

        public void setWidth(String width) {
            this.width = width;
        }

        public String getUoDiso() {
            return uoDiso;
        }

        public void setUoDiso(String uoDiso) {
            this.uoDiso = uoDiso;
        }

        public String getVolume() {
            return volume;
        }

        public void setVolume(String volume) {
            this.volume = volume;
        }

        public String getVolumeUoMiso() {
            return volumeUoMiso;
        }

        public void setVolumeUoMiso(String volumeUoMiso) {
            this.volumeUoMiso = volumeUoMiso;
        }

        public String getGrossWeight() {
            return grossWeight;
        }

        public void setGrossWeight(String grossWeight) {
            this.grossWeight = grossWeight;
        }

        public FoodsUnitWeight getFoodsUnitWeight() {
            return foodsUnitWeight;
        }

        public void setFoodsUnitWeight(FoodsUnitWeight foodsUnitWeight) {
            this.foodsUnitWeight = foodsUnitWeight;
        }

        public String getWeightUoMiso() {
            return weightUoMiso;
        }

        public void setWeightUoMiso(String weightUoMiso) {
            this.weightUoMiso = weightUoMiso;
        }
    }

    public static class FoodsUnitWeight {
        @XStreamAlias("UnitNetWeight")
        private String unitNetWeight;

        @XStreamAlias("PackNetContent")
        private String packNetContent;

        public String getUnitNetWeight() {
            return unitNetWeight;
        }

        public void setUnitNetWeight(String unitNetWeight) {
            this.unitNetWeight = unitNetWeight;
        }

        public String getPackNetContent() {
            return packNetContent;
        }

        public void setPackNetContent(String packNetContent) {
            this.packNetContent = packNetContent;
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

    public static class Season {
		@XStreamAlias("Season")
		private String season;

		@JsonProperty
		@XStreamAlias("SeasonYear")
		private String seasonYear;

		public Season(final String season, final String year) {
			this.setSeason(season);
			this.setSeasonYear(year);

		}

		public String toString() {
			return  getSeason() + getSeasonYear();
		}

        public String getSeason() {
            return season;
        }

        public void setSeason(final String season) {
            this.season = season;
        }

        public String getSeasonYear() {
            return seasonYear;
        }

        public void setSeasonYear(final String seasonYear) {
            this.seasonYear = seasonYear;
        }

    }

    public static class DemandPlanning {
        @XStreamAlias("Site")
        private String country;

        @XStreamAlias("RPType")
        private String status;

        @XStreamAlias("EstimationDate")
        private String activationDate;

        public DemandPlanning(final String country, final String status, final String activationDate) {
            this.setCountry(country);
            this.setStatus(status);
            this.setActivationDate(activationDate);
        }

        public String getCountry() {
            return country;
        }

        public void setCountry(String country) {
            this.country = country;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getActivationDate() {
            return activationDate;
        }

        public void setActivationDate(String activationDate) {
            this.activationDate = activationDate;
        }

    }
}
