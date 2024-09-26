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

        @XStreamAlias("IntegrationExtension")
        private IntegrationExtension integrationExtension;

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

        public IntegrationExtension getIntegrationExtension() {
            return integrationExtension;
        }

        public void setIntegrationExtension(final IntegrationExtension integrationExtension) {
            this.integrationExtension = integrationExtension;
        }
    }

    public static class IntegrationExtension {

        @XStreamAlias("IDocNum")
        private String iDocNum;

        public String getiDocNum() {
            return iDocNum;
        }

        public void setiDocNum(final String iDocNum) {
            this.iDocNum = iDocNum;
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
        private List<Article> articles;

        @XStreamAlias("HospOrderingGrpID")
        private String hospOrderingGrpID;

        @XStreamAlias("HospStkMovementType")
        private String hospStkMovementType;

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

        public List<Article> getArticles() {
            return articles;
        }

        public void setArticles(final List<Article> articles) {
            this.articles = articles;
        }

        public String getHospOrderingGrpID() {
            return hospOrderingGrpID;
        }

        public void setHospOrderingGrpID(final String hospOrderingGrpID) {
            this.hospOrderingGrpID = hospOrderingGrpID;
        }

        public String getHospStkMovementType() {
            return hospStkMovementType;
        }

        public void setHospStkMovementType(final String hospStkMovementType) {
            this.hospStkMovementType = hospStkMovementType;
        }
    }

    public static class Article {

        @XStreamAlias("ArticleNo")
        private String articleNo;

        @XStreamAlias("StorageConditions")
        private String storageConditions;

        @XStreamAlias("DeliveryMethod")
        private String deliveryMethod;

        @XStreamAlias("DeliveryMethodStartDate")
        private String deliveryMethodStartDate;

        @XStreamAlias("ArticleCategory")
        private String articleCategory;

        @XStreamAlias("CreatedOn")
        private String createdOn;

        @XStreamAlias("NetWeight")
        private String netWeight;

        @XStreamAlias("CreationStatus")
        private String creationStatus;

        @XStreamAlias("BrandId")
        private String brandId;

        @XStreamAlias("BrandDesc")
        private String brandDesc;

        @XStreamImplicit(itemFieldName = "ArticleDescription")
        private List<ArticleDescription> articleDescription;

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

        @XStreamImplicit(itemFieldName = "TariffType")
        private List<TariffType> tariffTypes;

        @XStreamAlias("BaseUoM")
        private String baseUoM;

        @XStreamAlias("POUoM")
        private String poUoM;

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

        @XStreamAlias("PrimSizeRange")
        private String primSizeRange;

        @XStreamAlias("SecSizeRange")
        private String secSizeRange;

        @XStreamImplicit(itemFieldName = "Season")
        private List<Season> season;

        @XStreamAlias("PriceBandCatDesc")
        private String priceBandCategoryDesc;

        @XStreamAlias("EcomExclDesc")
        private String ecomExclusiveIndicator;

        @XStreamAlias("BarcodeReqInd")
        private String barcodeIndicator;

        @XStreamAlias("TotalShelfLife")
        private String totalShelfLife;

        @XStreamAlias("SLEDPeriodInd")
        private String periodIndicator;

        @XStreamImplicit(itemFieldName = "Site")
        private List<Site> site;

        @XStreamAlias("ContentUnitISO")
        private String contentUnitISO;

        @XStreamAlias("OrderType")
        private String orderType;

        @XStreamImplicit(itemFieldName = "Tax")
        private List<Tax> tax;

        @XStreamAlias("DisplayMethod")
        private String displayMethod;

        @XStreamImplicit(itemFieldName = "POS")
        private List<Pos> posList;

        @XStreamImplicit(itemFieldName = "FoodsTrayWeight")
        private List<FoodsTrayWeight> foodsTrayWeight;

        @XStreamImplicit(itemFieldName = "FoodsUnitWeight")
        private List<FoodsUnitWeight> foodsUnitWeight;

        @XStreamAlias("TillCardInd")
        private String tillCardInd;

        @XStreamAlias("SuspendedDate")
        private String suspendedDate;

        @XStreamImplicit(itemFieldName = "Vendor")
        private List<Vendor> vendorList;

        @XStreamAlias("TransportationGroup")
        private String transportationGroup;

        @XStreamAlias("CustomMadeInd")
        private String customMadeInd;

        @XStreamImplicit(itemFieldName = "BOM")
        private List<Bom> bomList;

        @XStreamAlias("CompPriceUnit")
        private String compPriceUnit;

        @XStreamAlias("SupplyChainType")
        private String supplyChainType;

        @XStreamAlias("HazardArticleNo")
        private String hazardousMaterialNo;

        public String getDeliveryMethodStartDate() {
            return deliveryMethodStartDate;
        }

        public void setDeliveryMethodStartDate(String deliveryMethodStartDate) {
            this.deliveryMethodStartDate = deliveryMethodStartDate;
        }

        public List<FoodsUnitWeight> getFoodsUnitWeight() {
            return foodsUnitWeight;
        }

        public void setFoodsUnitWeight(List<FoodsUnitWeight> foodsUnitWeight) {
            this.foodsUnitWeight = foodsUnitWeight;
        }

        public String getStorageConditions() {
            return storageConditions;
        }

        public void setStorageConditions(String storageConditions) {
            this.storageConditions = storageConditions;
        }

        public String getDeliveryMethod() {
            return deliveryMethod;
        }

        public void setDeliveryMethod(String deliveryMethod) {
            this.deliveryMethod = deliveryMethod;
        }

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

        public String getCreatedOn() {
            return createdOn;
        }

        public void setCreatedOn(final String createdOn) {
            this.createdOn = createdOn;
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

        public List<ArticleDescription> getArticleDescription() {
            return articleDescription;
        }

        public void setArticleDescription(List<ArticleDescription> articleDescription) {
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

        public String getPoUoM() {
            return poUoM;
        }

        public void setPoUoM(final String poUoM) {
            this.poUoM = poUoM;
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

        public String getPriceBandCategoryDesc() {

            return priceBandCategoryDesc;
        }

        public void setPriceBandCategoryDesc(final String priceBandCategoryDesc) {
            this.priceBandCategoryDesc = priceBandCategoryDesc;
        }

        public List<Bom> getBomList() {
            return bomList;
        }

        public void setBomList(final List<Bom> bomList) {
            this.bomList = bomList;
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

        public List<Site> getSite() {
            return site;
        }

        public void setSite(List<Site> site) {
            this.site = site;
        }

        public String getContentUnitISO() {
            return contentUnitISO;
        }

        public void setContentUnitISO(String contentUnitISO) {
            this.contentUnitISO = contentUnitISO;
        }

        public List<Tax> getTax() {
            return tax;
        }

        public void setTax(List<Tax> tax) {
            this.tax = tax;
        }

        public String getDisplayMethod() {
            return displayMethod;
        }

        public void setDisplayMethod(String displayMethod) {
            this.displayMethod = displayMethod;
        }

        public List<Pos> getPosList() {
            return posList;
        }

        public void setPosList(final List<Pos> posList) {
            this.posList = posList;
        }

        public String getTillCardInd() {
            return tillCardInd;
        }

        public void setTillCardInd(final String tillCardInd) {
            this.tillCardInd = tillCardInd;
        }

        public String getSuspendedDate() {
            return suspendedDate;
        }

        public void setSuspendedDate(final String suspendedDate) {
            this.suspendedDate = suspendedDate;
        }

        public String getPrimSizeRange() {
            return primSizeRange;
        }

        public void setPrimSizeRange(String primSizeRange) {
            this.primSizeRange = primSizeRange;
        }

        public String getSecSizeRange() {
            return secSizeRange;
        }

        public void setSecSizeRange(String secSizeRange) {
            this.secSizeRange = secSizeRange;
        }

        public List<FoodsTrayWeight> getFoodsTrayWeight() {
            return foodsTrayWeight;
        }

        public void setFoodsTrayWeight(final List<FoodsTrayWeight> foodsTrayWeight) {
            this.foodsTrayWeight = foodsTrayWeight;
        }

        public List<Vendor> getVendorList() {
            return vendorList;
        }

        public void setVendorList(final List<Vendor> vendorList) {
            this.vendorList = vendorList;
        }

        public String getTransportationGroup() {
            return transportationGroup;
        }

        public void setTransportationGroup(String transportationGroup) {
            this.transportationGroup = transportationGroup;
        }

        public String getCustomMadeInd() {
            return customMadeInd;
        }

        public void setCustomMadeInd(String customMadeInd) {
            this.customMadeInd = customMadeInd;
        }

        public String getCompPriceUnit() {
            return compPriceUnit;
        }

        public void setCompPriceUnit(String compPriceUnit) {
            this.compPriceUnit = compPriceUnit;
        }

        public String getSupplyChainType() {
            return supplyChainType;
        }

        public void setSupplyChainType(String supplyChainType) {
            this.supplyChainType = supplyChainType;
        }

        public String getHazardousMaterialNo() {
            return hazardousMaterialNo;
        }

        public void setHazardousMaterialNo(String hazardousMaterialNo) {
            this.hazardousMaterialNo = hazardousMaterialNo;
        }

        public List<TariffType> getTariffTypes() {
            return tariffTypes;
        }

        public void setTariffTypes(final List<TariffType> tariffTypes) {
            this.tariffTypes = tariffTypes;
        }

        public String getBrandId() {
            return brandId;
        }

        public void setBrandId(final String brandId) {
            this.brandId = brandId;
        }

        public String getBrandDesc() {
            return brandDesc;
        }

        public void setBrandDesc(final String brandDesc) {
            this.brandDesc = brandDesc;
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

        @XStreamAlias("TextID")
        private String textId;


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

        public String getTextId() {
            return textId;
        }

        public void setTextId(String textId) {
            this.textId = textId;
        }
    }

    public static class Uom {

        @XStreamImplicit(itemFieldName = "EAN")
        private List<Ean> ean;

        @XStreamAlias("UoM")
        private String uomName;

        @XStreamImplicit(itemFieldName = "UoMArtText")
        private List<UoMArtText> uoMArtTextList;

        @XStreamAlias("Length")
        private String length;

        @XStreamAlias("Height")
        private String height;

        @XStreamAlias("Width")
        private String width;

        @XStreamAlias("UoDISO")
        private String uoDiso;

        @XStreamAlias("Volume")
        private String volume;

        @XStreamAlias("VolumeUOMISO")
        private String volumeUoMiso;

        @XStreamAlias("GrossWeight")
        private String grossWeight;

        @XStreamAlias("FoodsUnitWeight")
        private FoodsUnitWeight foodsUnitWeight;

        @XStreamAlias("WeightUoMISO")
        private String weightUoMiso;

        @XStreamAlias("UoMToBaseUoMNumerator")
        private String uomToBaseUoMNumerator;

        @XStreamAlias("UoMToBaseUoMDenominator")
        private String uoMToBaseUoMDenominator;

        @XStreamAlias("MainIntlArticleNo")
        private String mainIntlArticleNo;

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

        public List<UoMArtText> getUoMArtTextList() {
            return uoMArtTextList;
        }

        public void setUoMArtTextList(final List<UoMArtText> uoMArtTextList) {
            this.uoMArtTextList = uoMArtTextList;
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

        public String getUomToBaseUoMNumerator() {
            return uomToBaseUoMNumerator;
        }

        public void setUomToBaseUoMNumerator(final String uomToBaseUoMNumerator) {
            this.uomToBaseUoMNumerator = uomToBaseUoMNumerator;
        }

        public String getUoMToBaseUoMDenominator() {
            return uoMToBaseUoMDenominator;
        }

        public void setUoMToBaseUoMDenominator(String uoMToBaseUoMDenominator) {
            this.uoMToBaseUoMDenominator = uoMToBaseUoMDenominator;
        }

        public String getMainIntlArticleNo() {
            return mainIntlArticleNo;
        }

        public void setMainIntlArticleNo(final String mainIntlArticleNo) {
            this.mainIntlArticleNo = mainIntlArticleNo;
        }
    }

    public static class FoodsTrayWeight {

        @XStreamAlias("VendorNetWeight")
        private String vendorNetWeight;

        @XStreamAlias("VendorGrossWeight")
        private String vendorGrossWeight;

        @XStreamAlias("StartDate")
        private String startDate;

        @XStreamAlias("EndDate")
        private String endDate;

        public String getVendorNetWeight() {
            return vendorNetWeight;
        }

        public void setVendorNetWeight(final String vendorNetWeight) {
            this.vendorNetWeight = vendorNetWeight;
        }

        public String getVendorGrossWeight() {
            return vendorGrossWeight;
        }

        public void setVendorGrossWeight(final String vendorGrossWeight) {
            this.vendorGrossWeight = vendorGrossWeight;
        }

        public String getStartDate() {
            return startDate;
        }

        public void setStartDate(final String startDate) {
            this.startDate = startDate;
        }

        public String getEndDate() {
            return endDate;
        }

        public void setEndDate(final String endDate) {
            this.endDate = endDate;
        }
    }

    public static class Tax {

        @XStreamAlias("DepCtryISO")
        private String depCtryISO;

        @XStreamImplicit(itemFieldName = "SplitRateTax")
        private List<SplitRateTax> splitRateTax;

        @XStreamAlias("InputTaxInd")
        private String inputTaxInd;

        @XStreamAlias("OutputTaxCat1")
        private String outputTaxCat1;

        @XStreamAlias("OutputTaxClass1")
        private String outputTaxClass1;

        @XStreamAlias("OutputTaxCat2")
        private String outputTaxCat2;

        @XStreamAlias("OutputTaxClass2")
        private String outputTaxClass2;

        @XStreamAlias("OutputTaxCat3")
        private String outputTaxCat3;

        @XStreamAlias("OutputTaxClass3")
        private String outputTaxClass3;

        @XStreamAlias("OutputTaxCat4")
        private String outputTaxCat4;

        @XStreamAlias("OutputTaxClass4")
        private String outputTaxClass4;

        @XStreamAlias("OutputTaxCat5")
        private String outputTaxCat5;

        @XStreamAlias("OutputTaxClass5")
        private String outputTaxClass5;

        @XStreamAlias("OutputTaxCat6")
        private String outputTaxCat6;

        @XStreamAlias("OutputTaxClass6")
        private String outputTaxClass6;

        @XStreamAlias("OutputTaxCat7")
        private String outputTaxCat7;

        @XStreamAlias("OutputTaxClass7")
        private String outputTaxClass7;

        public String getDepCtryISO() {
            return depCtryISO;
        }

        public void setDepCtryISO(String depCtryISO) {
            this.depCtryISO = depCtryISO;
        }

        public List<SplitRateTax> getSplitRateTax() {
            return splitRateTax;
        }

        public void setSplitRateTax(List<SplitRateTax> splitRateTax) {
            this.splitRateTax = splitRateTax;
        }

        public String getInputTaxInd() {
            return inputTaxInd;
        }

        public void setInputTaxInd(String inputTaxInd) {
            this.inputTaxInd = inputTaxInd;
        }

        public String getOutputTaxCat1() {
            return outputTaxCat1;
        }

        public void setOutputTaxCat1(String outputTaxCat1) {
            this.outputTaxCat1 = outputTaxCat1;
        }

        public String getOutputTaxClass1() {
            return outputTaxClass1;
        }

        public void setOutputTaxClass1(String outputTaxClass1) {
            this.outputTaxClass1 = outputTaxClass1;
        }

        public String getOutputTaxCat2() {
            return outputTaxCat2;
        }

        public void setOutputTaxCat2(String outputTaxCat2) {
            this.outputTaxCat2 = outputTaxCat2;
        }

        public String getOutputTaxClass2() {
            return outputTaxClass2;
        }

        public void setOutputTaxClass2(String outputTaxClass2) {
            this.outputTaxClass2 = outputTaxClass2;
        }

        public String getOutputTaxCat3() {
            return outputTaxCat3;
        }

        public void setOutputTaxCat3(String outputTaxCat3) {
            this.outputTaxCat3 = outputTaxCat3;
        }

        public String getOutputTaxClass3() {
            return outputTaxClass3;
        }

        public void setOutputTaxClass3(String outputTaxClass3) {
            this.outputTaxClass3 = outputTaxClass3;
        }

        public String getOutputTaxCat4() {
            return outputTaxCat4;
        }

        public void setOutputTaxCat4(String outputTaxCat4) {
            this.outputTaxCat4 = outputTaxCat4;
        }

        public String getOutputTaxClass4() {
            return outputTaxClass4;
        }

        public void setOutputTaxClass4(String outputTaxClass4) {
            this.outputTaxClass4 = outputTaxClass4;
        }

        public String getOutputTaxCat5() {
            return outputTaxCat5;
        }

        public void setOutputTaxCat5(String outputTaxCat5) {
            this.outputTaxCat5 = outputTaxCat5;
        }

        public String getOutputTaxClass5() {
            return outputTaxClass5;
        }

        public void setOutputTaxClass5(String outputTaxClass5) {
            this.outputTaxClass5 = outputTaxClass5;
        }

        public String getOutputTaxCat6() {
            return outputTaxCat6;
        }

        public void setOutputTaxCat6(String outputTaxCat6) {
            this.outputTaxCat6 = outputTaxCat6;
        }

        public String getOutputTaxClass6() {
            return outputTaxClass6;
        }

        public void setOutputTaxClass6(String outputTaxClass6) {
            this.outputTaxClass6 = outputTaxClass6;
        }

        public String getOutputTaxCat7() {
            return outputTaxCat7;
        }

        public void setOutputTaxCat7(String outputTaxCat7) {
            this.outputTaxCat7 = outputTaxCat7;
        }

        public String getOutputTaxClass7() {
            return outputTaxClass7;
        }

        public void setOutputTaxClass7(String outputTaxClass7) {
            this.outputTaxClass7 = outputTaxClass7;
        }
    }

    public static class SplitRateTax {

        @XStreamAlias("TaxCategory")
        private String taxCategory;

        @XStreamAlias("TaxClassification")
        private String taxClassification;

        @XStreamAlias("ProductPercentage")
        private String productPercentage;

        public String getTaxCategory() {
            return taxCategory;
        }

        public void setTaxCategory(String taxCategory) {
            this.taxCategory = taxCategory;
        }

        public String getTaxClassification() {
            return taxClassification;
        }

        public void setTaxClassification(String taxClassification) {
            this.taxClassification = taxClassification;
        }

        public String getProductPercentage() {
            return productPercentage;
        }

        public void setProductPercentage(String productPercentage) {
            this.productPercentage = productPercentage;
        }
    }

    public static class FoodsUnitWeight {
        @XStreamAlias("UnitNetWeight")
        private String unitNetWeight;

        @XStreamAlias("PackNetContent")
        private String packNetContent;

        @XStreamAlias("StartDate")
        private String startDate;

        @XStreamAlias("EndDate")
        private String endDate;

        @XStreamAlias("Site")
        private String site;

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

        public String getStartDate() {
            return startDate;
        }

        public void setStartDate(String startDate) {
            this.startDate = startDate;
        }

        public String getEndDate() {
            return endDate;
        }

        public void setEndDate(String endDate) {
            this.endDate = endDate;
        }

        public String getSite() {
            return site;
        }

        public void setSite(String site) {
            this.site = site;
        }
    }

    public static class HierarchyLevel {
        @XStreamAlias("HierarchyLevel")
        private String hierarchyLevel;

        @XStreamAlias("HierarchyNode")
        private String hierarchyNode;

        @XStreamAlias("HierarchyID")
        private String hierarchyID;

        @XStreamAlias("HierarchyNodeDesc")
        private String hierarchyNodeDesc;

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

        public String getHierarchyID() {
            return hierarchyID;
        }

        public void setHierarchyID(String hierarchyID) {
            this.hierarchyID = hierarchyID;
        }

        public String getHierarchyNodeDesc() {
            return hierarchyNodeDesc;
        }

        public void setHierarchyNodeDesc(String hierarchyNodeDesc) {
            this.hierarchyNodeDesc = hierarchyNodeDesc;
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
            return getSeason() + getSeasonYear();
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

    public static class Site {
        @XStreamAlias("Site")
        private String country;

        @XStreamAlias("RPType")
        private String status;

        @XStreamAlias("EstimationDate")
        private String activationDate;

        @XStreamAlias("AgeRestrictionCode")
        private String ageRestrictionCode;

        @XStreamAlias("SalesProfile")
        private String salesProfile;

        @XStreamAlias("SalesProfileDesc")
        private String salesProfileDesc;

        @XStreamAlias("OrderStartDate")
        private String orderStartDate;

        @XStreamAlias("OrderEndDate")
        private String orderEndDate;

        public Site(final String country, final String status, final String activationDate, final String salesProfile, final String salesProfileDesc, final String orderStartDate, final String orderEndDate) {
            this.setCountry(country);
            this.setStatus(status);
            this.setActivationDate(activationDate);
            this.setSalesProfile(salesProfile);
            this.setSalesProfileDesc(salesProfileDesc);
            this.setOrderStartDate(orderStartDate);
            this.setOrderEndDate(orderEndDate);
        }

        public Site() {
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

        public String getAgeRestrictionCode() {
            return ageRestrictionCode;
        }

        public void setAgeRestrictionCode(String ageRestrictionCode) {
            this.ageRestrictionCode = ageRestrictionCode;
        }

        public String getSalesProfile() {
            return salesProfile;
        }

        public void setSalesProfile(String salesProfile) {
            this.salesProfile = salesProfile;
        }

        public String getSalesProfileDesc() {
            return salesProfileDesc;
        }

        public void setSalesProfileDesc(String salesProfileDesc) {
            this.salesProfileDesc = salesProfileDesc;
        }

        public String getOrderStartDate() {
            return orderStartDate;
        }

        public void setOrderStartDate(final String orderStartDate) {
            this.orderStartDate = orderStartDate;
        }

        public String getOrderEndDate() {
            return orderEndDate;
        }

        public void setOrderEndDate(final String orderEndDate) {
            this.orderEndDate = orderEndDate;
        }
    }

    public static class Pos {

        @XStreamAlias("SalesOrg")
        private String salesOrg;

        @XStreamAlias("ScalesGroup")
        private String scalesGroup;

        @XStreamAlias("UnitType")
        private String unitType;

        @XStreamAlias("DistrributionChannel")
        private String distrributionChannel;

        @XStreamAlias("CouponAcceptInd")
        private String couponAcceptInd;

        @XStreamAlias("ServiceWarranty")
        private String serviceWarranty;

        public String getSalesOrg() {
            return salesOrg;
        }

        public void setSalesOrg(final String salesOrg) {
            this.salesOrg = salesOrg;
        }

        public String getScalesGroup() {
            return scalesGroup;
        }

        public void setScalesGroup(final String scalesGroup) {
            this.scalesGroup = scalesGroup;
        }

        public String getUnitType() {
            return unitType;
        }

        public void setUnitType(final String unitType) {
            this.unitType = unitType;
        }

        public String getDistrributionChannel() {
            return distrributionChannel;
        }

        public void setDistrributionChannel(final String distrributionChannel) {
            this.distrributionChannel = distrributionChannel;
        }

        public String getCouponAcceptInd() {
            return couponAcceptInd;
        }

        public void setCouponAcceptInd(String couponAcceptInd) {
            this.couponAcceptInd = couponAcceptInd;
        }

        public String getServiceWarranty() {
            return serviceWarranty;
        }

        public void setServiceWarranty(String serviceWarranty) {
            this.serviceWarranty = serviceWarranty;
        }
    }

    public static class Vendor {

        @XStreamAlias("VendorNo")
        private String vendorNo;

        @XStreamAlias("Factory")
        private String factoryNo;

        @XStreamAlias("RegVendorFlag")
        private String regVendorFlag;

        public Vendor() {
        }

        public Vendor(final String vendorNo, final String factoryNo, final String regVendorFlag) {
            this.vendorNo = vendorNo;
            this.factoryNo = factoryNo;
            this.regVendorFlag = regVendorFlag;
        }

        public String getVendorNo() {
            return vendorNo;
        }

        public void setVendorNo(final String vendorNo) {
            this.vendorNo = vendorNo;
        }

        public String getFactoryNo() {
            return factoryNo;
        }

        public void setFactoryNo(final String factoryNo) {
            this.factoryNo = factoryNo;
        }

        public String getRegVendorFlag() {
            return regVendorFlag;
        }

        public void setRegVendorFlag(final String regVendorFlag) {
            this.regVendorFlag = regVendorFlag;
        }
    }

    public static class Bom {

        @XStreamAlias("BOMComponentArtNo")
        private String bOMComponentArtNo;

        @XStreamAlias("BOMCompIntlArtNo")
        private String bomCompIntlArtNo;

        @XStreamAlias("ComponentQty")
        private String componentQty;

        @XStreamAlias("ComponentUOM")
        private String componentUOM;

        public Bom() {
        }

        public Bom(final String bOMComponentArtNo, final String componentQty, final String componentUOM) {
            this.bOMComponentArtNo = bOMComponentArtNo;
            this.componentQty = componentQty;
            this.componentUOM = componentUOM;
        }

        public String getBomComponentArtNo() {
            return bOMComponentArtNo;
        }

        public void setbOMComponentArtNo(final String bomComponentArtNo) {
            this.bOMComponentArtNo = bomComponentArtNo;
        }

        public String getBomCompIntlArtNo() {
            return bomCompIntlArtNo;
        }

        public void setBomCompIntlArtNo(String bomCompIntlArtNo) {
            this.bomCompIntlArtNo = bomCompIntlArtNo;
        }

        public String getComponentQty() {
            return componentQty;
        }

        public void setComponentQty(final String componentQty) {
            this.componentQty = componentQty;
        }

        public String getComponentUOM() {
            return componentUOM;
        }

        public void setComponentUOM(final String componentUOM) {
            this.componentUOM = componentUOM;
        }

    }

    public static class TariffType {

        @XStreamAlias("Function")
        private String function;

        @XStreamAlias("CountryCode")
        private String countryCode;

        @XStreamAlias("RecordType")
        private String recordType;

        @XStreamAlias("RecordTypeDescription")
        private String recordTypeDescription;

        @XStreamImplicit(itemFieldName = "TariffCode")
        private List<TariffCode> tariffCodes;

        public String getFunction() {
            return function;
        }

        public void setFunction(final String function) {
            this.function = function;
        }

        public String getCountryCode() {
            return countryCode;
        }

        public void setCountryCode(final String countryCode) {
            this.countryCode = countryCode;
        }

        public String getRecordType() {
            return recordType;
        }

        public void setRecordType(final String recordType) {
            this.recordType = recordType;
        }

        public String getRecordTypeDescription() {
            return recordTypeDescription;
        }

        public void setRecordTypeDescription(final String recordTypeDescription) {
            this.recordTypeDescription = recordTypeDescription;
        }

        public List<TariffCode> getTariffCodes() {
            return tariffCodes;
        }

        public void setTariffCodes(final List<TariffCode> tariffCodes) {
            this.tariffCodes = tariffCodes;
        }
    }

    public static class TariffCode {

        @XStreamAlias("StartDate")
        private String startDate;

        @XStreamAlias("EndDate")
        private String endDate;

        @XStreamAlias("TariffCode")
        private String tariffCode;

        public String getStartDate() {
            return startDate;
        }

        public void setStartDate(final String startDate) {
            this.startDate = startDate;
        }

        public String getEndDate() {
            return endDate;
        }

        public void setEndDate(final String endDate) {
            this.endDate = endDate;
        }

        public String getTariffCode() {
            return tariffCode;
        }

        public void setTariffCode(final String tariffCode) {
            this.tariffCode = tariffCode;
        }
    }
}
