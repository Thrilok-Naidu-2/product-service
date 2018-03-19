package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.extractor.domain.persistence.ProductEnums.TextDescType;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder( {
        "productId",
        "messageId",
        "sourceTransactionId",
        "lastUpdated",
        "lastUpdatedSource",
        "createdOn",
        "productCategory",
        "parentProductId",
        "merchandiseCat",
        "barcodes",
        "status",
        "assortmentListType",
        "productType",
        "strokeNumber",
        "hierarchyLevel8",
        "colourCode",
        "colourDesc",
        "outletProduct",
        "customs",
        "productDescriptions",
        "size",
        "legacySize",
        "colour",
        "isEcomExclusive",
        "season",
        "baseTradeItemFormat",
        "demandPlanning",
        "version",
        "tax",
        "groups",
        "strokeDesc",
        "storeDisplaySales",
        "freshChilled",
        "suspendedDate"
        })
// This is the annotation for MongoDB
@Document(collection = "#{applicationConfig.getCollectionName()}")
@CompoundIndexes( {
        @CompoundIndex(def = "{'colourCode':1, 'strokeNumber':1}", name = "colourCode_1_strokeNumber_1"),
        @CompoundIndex(def = "{'colourCode':1, 'outletProduct':1, 'strokeNumber':1}", name = "colourCode_1_outletProduct_1_strokeNumber_1"),
        @CompoundIndex(def = "{'hierarchyLevel8':1, 'outletProduct':1, 'strokeNumber':1}", name = "hierarchyLevel8_1_outletProduct_1_strokeNumber_1")
        })
public class Product {

    /**
     * Please note the attributes below are currently not comprehensive of
     * the entire product object.
     */
    @JsonProperty
    @Id
    private String productId;

    @JsonProperty
    private String messageId;

    @JsonProperty
    private String sourceTransactionId;

    @LastModifiedDate
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    private Instant lastUpdated;

    @JsonProperty
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    private Instant lastUpdatedSource;

    @JsonProperty
    private LocalDate createdOn;

    @JsonProperty
    private String parentProductId;

    @JsonProperty
    private ProductEnums.ProductType productType;

    @JsonProperty
    private String merchandiseCat;

    @JsonProperty
    private ProductEnums.ProductCategory productCategory;

    @JsonProperty
    @Indexed(name = "barcode_1")
    private Map<ProductEnums.BarcodeType, String> barcodes;

    @JsonProperty
    private String status;

    @JsonProperty
    @Indexed(name = "assortmentListType_1")
    private ProductEnums.AssortmentListType assortmentListType;

    @JsonProperty
    private boolean barcodeIndicator;

    @JsonProperty
    @Indexed(name = "strokeNumber_1")
    private String strokeNumber;

    @JsonProperty
    private String hierarchyLevel8;

    @JsonProperty
    private String colourDesc;

    @JsonProperty
    @Indexed(name = "colourCode_1")
    private String colourCode;

    @JsonProperty
    private LocalDate suspendedDate;

    /**
     * Will set the default as 'N', aka products are not outlet unless they have any value in this SAP field.
     */
    @JsonProperty
    private String outletProduct;

    @JsonProperty
    private Customs customs;

    @JsonProperty
    @Indexed(name = "productDescription_1")
    private List<Product.Description> productDescriptions;

    @JsonProperty
    private ConsumerInformation consumerInformation;

    @JsonProperty
    private ProductRestrictions productRestrictions;

    private Size size;

    @JsonProperty
    private List<Colour> colour;

    @JsonProperty
    private LegacySize legacySize;

    @JsonProperty
    private boolean isEcomExclusive;

    @JsonProperty
    private ProductSeason season;

    @JsonProperty
    private ProductEnums.BaseTradeItemFormat baseTradeItemFormat;

    @JsonProperty
    private List<Version> version;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<DemandPlanning> demandPlanning;

    private ProductLife productLife;

    @JsonProperty
    private ProductGroups groups;

    @JsonProperty
    private List<Tax> tax;

    @JsonProperty
    private List<StrokeDescription> strokeDesc;

    @JsonProperty
    private StoreDisplaySales storeDisplaySales;

    @JsonProperty
    private FreshChilled freshChilled;

    public String getProductId() {
        return productId;
    }

    public void setProductId(final String productId) {
        this.productId = productId;
    }

    public LocalDate getCreatedOn() {
        return createdOn;
    }

    public void setCreatedOn(final LocalDate createdOn) {
        this.createdOn = createdOn;
    }

    public Instant getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(final Instant lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public Instant getLastUpdatedSource() {
        return lastUpdatedSource;
    }

    public void setLastUpdatedSource(final Instant lastUpdatedSource) {
        this.lastUpdatedSource = lastUpdatedSource;
    }

    public String getSourceTransactionId() {
        return sourceTransactionId;
    }

    public void setSourceTransactionId(final String sourceTransactionId) {
        this.sourceTransactionId = sourceTransactionId;
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(final String messageId) {
        this.messageId = messageId;
    }

    public String getParentProductId() {
        return parentProductId;
    }

    public void setParentProductId(final String parentProductId) {
        this.parentProductId = parentProductId;
    }

    public ProductEnums.ProductType getProductType() {
        return productType;
    }

    public void setProductType(final ProductEnums.ProductType productType) {
        this.productType = productType;
    }

    public String getMerchandiseCat() {
        return merchandiseCat;
    }

    public void setMerchandiseCat(final String merchandiseCat) {
        this.merchandiseCat = merchandiseCat;
    }

    public ProductEnums.ProductCategory getProductCategory() {
        return productCategory;
    }

    public void setProductCategory(final ProductEnums.ProductCategory productCategory) {
        this.productCategory = productCategory;
    }

    public Map<ProductEnums.BarcodeType, String> getBarcodes() {
        return barcodes;
    }

    public void setBarcodes(final Map<ProductEnums.BarcodeType, String> barcode) {
        this.barcodes = barcode;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(final String status) {
        this.status = status;
    }

    public String getStrokeNumber() {
        return strokeNumber;
    }

    public void setStrokeNumber(final String strokeNumber) {
        this.strokeNumber = strokeNumber;
    }

    public String getHierarchyLevel8() {
        return hierarchyLevel8;
    }

    public void setHierarchyLevel8(final String hierarchyLevel8) {
        this.hierarchyLevel8 = hierarchyLevel8;
    }

    public String getColourCode() {
        return colourCode;
    }

    public void setColourCode(final String colourCode) {
        this.colourCode = colourCode;
    }

    public String getOutletProduct() {
        return outletProduct;
    }

    public void setOutletProduct(final String outletProduct) {
        this.outletProduct = outletProduct;
    }

    public Customs getCustoms() {
        return customs;
    }

    public void setCustoms(final Customs customs) {
        this.customs = customs;
    }

    public List<Description> getProductDescriptions() {
        return productDescriptions;
    }

    public void setProductDescriptions(final List<Description> productDescriptions) {
        this.productDescriptions = productDescriptions;
    }

    public ConsumerInformation getConsumerInformation() {
        return consumerInformation;
    }

    public void setConsumerInformation(final ConsumerInformation consumerInformation) {
        this.consumerInformation = consumerInformation;
    }

    public ProductRestrictions getProductRestrictions() {
        return productRestrictions;
    }

    public void setProductRestrictions(final ProductRestrictions productRestrictions) {
        this.productRestrictions = productRestrictions;
    }

    public Size getSize() {
        return size;
    }

    public void setSize(final Size size) {
        this.size = size;
    }

    public String getColourDesc() {
        return colourDesc;
    }

    public void setColourDesc(final String colourDesc) {
        this.colourDesc = colourDesc;
    }

    public ProductEnums.AssortmentListType getAssortmentListType() {
        return assortmentListType;
    }

    public void setAssortmentListType(final ProductEnums.AssortmentListType assortmentListType) {
        this.assortmentListType = assortmentListType;
    }

    public boolean isEcomExclusive() {
        return isEcomExclusive;
    }

    public void setEcomExclusive(final boolean isEcomExclusive) {
        this.isEcomExclusive = isEcomExclusive;
    }

    public boolean isBarcodeIndicator() {
        return barcodeIndicator;
    }

    public void setBarcodeIndicator(final boolean barcodeIndicator) {
        this.barcodeIndicator = barcodeIndicator;
    }

    public ProductLife getProductLife() {
        return productLife;
    }

    public void setProductLife(final ProductLife productLife) {
        this.productLife = productLife;
    }

    public List<DemandPlanning> getDemandPlanning() {
        return demandPlanning;
    }

    public void setDemandPlanning(List<DemandPlanning> demandPlanning) {
        this.demandPlanning = demandPlanning;
    }

    public List<Version> getVersion() {
        return version;
    }

    public void setVersion(List<Version> version) {
        this.version = version;
    }

    public ProductGroups getGroups() {
        return groups;
    }

    public void setGroups(ProductGroups groups) {
        this.groups = groups;
    }

    public List<Tax> getTax() {
        return tax;
    }

    public void setTax(List<Tax> tax) {
        this.tax = tax;
    }

    public List<StrokeDescription> getStrokeDesc() {
        return strokeDesc;
    }

    public void setStrokeDesc(List<StrokeDescription> strokeDesc) {
        this.strokeDesc = strokeDesc;
    }

    public StoreDisplaySales getStoreDisplaySales() {
        return storeDisplaySales;
    }

    public void setStoreDisplaySales(StoreDisplaySales storeDisplaySales) {
        this.storeDisplaySales = storeDisplaySales;
    }

    public FreshChilled getFreshChilled() {
        return freshChilled;
    }

    public void setFreshChilled(final FreshChilled freshChilled) {
        this.freshChilled = freshChilled;
    }

    public LocalDate getSuspendedDate() {
        return suspendedDate;
    }

    public void setSuspendedDate(final LocalDate suspendedDate) {
        this.suspendedDate = suspendedDate;
    }

    public ProductSeason getSeason() {
        return season;
    }

    public void setSeason(final ProductSeason season) {
        this.season = season;
    }

    public ProductEnums.BaseTradeItemFormat getBaseTradeItemFormat() {
        return baseTradeItemFormat;
    }

    public void setBaseTradeItemFormat(final ProductEnums.BaseTradeItemFormat baseTradeItemFormat) {
        this.baseTradeItemFormat = baseTradeItemFormat;
    }

    public List<Colour> getColour() {
        return colour;
    }

    public void setColour(List<Colour> colour) {
        this.colour = colour;
    }

    public LegacySize getLegacySize() {
        return legacySize;
    }

    public void setLegacySize(LegacySize legacySize) {
        this.legacySize = legacySize;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final Product product = (Product) o;

        return new EqualsBuilder()
                .append(barcodeIndicator, product.barcodeIndicator)
                .append(isEcomExclusive, product.isEcomExclusive)
                .append(productId, product.productId)
                .append(messageId, product.messageId)
                .append(sourceTransactionId, product.sourceTransactionId)
                .append(lastUpdatedSource, product.lastUpdatedSource)
                .append(createdOn, product.createdOn)
                .append(parentProductId, product.parentProductId)
                .append(productType, product.productType)
                .append(merchandiseCat, product.merchandiseCat)
                .append(productCategory, product.productCategory)
                .append(barcodes, product.barcodes)
                .append(status, product.status)
                .append(assortmentListType, product.assortmentListType)
                .append(strokeNumber, product.strokeNumber)
                .append(hierarchyLevel8, product.hierarchyLevel8)
                .append(colourDesc, product.colourDesc)
                .append(colourCode, product.colourCode)
                .append(suspendedDate, product.suspendedDate)
                .append(outletProduct, product.outletProduct)
                .append(customs, product.customs)
                .append(productDescriptions, product.productDescriptions)
                .append(consumerInformation, product.consumerInformation)
                .append(productRestrictions, product.productRestrictions)
                .append(size, product.size)
                .append(season, product.season)
                .append(baseTradeItemFormat, product.baseTradeItemFormat)
                .append(version, product.version)
                .append(demandPlanning, product.demandPlanning)
                .append(productLife, product.productLife)
                .append(groups, product.groups)
                .append(tax, product.tax)
                .append(strokeDesc, product.strokeDesc)
                .append(storeDisplaySales, product.storeDisplaySales)
                .append(freshChilled, product.freshChilled)
                .append(colour, product.colour)
                .append(legacySize, product.legacySize)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(productId)
                .append(messageId)
                .append(sourceTransactionId)
                .append(lastUpdatedSource)
                .append(createdOn)
                .append(parentProductId)
                .append(productType)
                .append(merchandiseCat)
                .append(productCategory)
                .append(barcodes)
                .append(status)
                .append(assortmentListType)
                .append(barcodeIndicator)
                .append(strokeNumber)
                .append(hierarchyLevel8)
                .append(colourDesc)
                .append(colourCode)
                .append(suspendedDate)
                .append(outletProduct)
                .append(customs)
                .append(productDescriptions)
                .append(consumerInformation)
                .append(productRestrictions)
                .append(size)
                .append(isEcomExclusive)
                .append(season)
                .append(baseTradeItemFormat)
                .append(version)
                .append(demandPlanning)
                .append(productLife)
                .append(groups)
                .append(tax)
                .append(strokeDesc)
                .append(storeDisplaySales)
                .append(freshChilled)
                .append(colour)
                .append(legacySize)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("productId", productId)
                .append("messageId", messageId)
                .append("sourceTransactionId", sourceTransactionId)
                .append("lastUpdated", lastUpdated)
                .append("lastUpdatedSource", lastUpdatedSource)
                .append("createdOn", createdOn)
                .append("parentProductId", parentProductId)
                .append("productType", productType)
                .append("merchandiseCat", merchandiseCat)
                .append("productCategory", productCategory)
                .append("barcodes", barcodes)
                .append("status", status)
                .append("assortmentListType", assortmentListType)
                .append("barcodeIndicator", barcodeIndicator)
                .append("strokeNumber", strokeNumber)
                .append("hierarchyLevel8", hierarchyLevel8)
                .append("colourDesc", colourDesc)
                .append("colourCode", colourCode)
                .append("suspendedDate", suspendedDate)
                .append("outletProduct", outletProduct)
                .append("customs", customs)
                .append("productDescriptions", productDescriptions)
                .append("consumerInformation", consumerInformation)
                .append("productRestrictions", productRestrictions)
                .append("size", size)
                .append("isEcomExclusive", isEcomExclusive)
                .append("season", season)
                .append("baseTradeItemFormat", baseTradeItemFormat)
                .append("version", version)
                .append("demandPlanning", demandPlanning)
                .append("productLife", productLife)
                .append("groups", groups)
                .append("tax", tax)
                .append("strokeDesc", strokeDesc)
                .append("storeDisplaySales", storeDisplaySales)
                .append("colour", colour)
                .append("legacySize", legacySize)
                .toString();
    }

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public static class DemandPlanning {

        @JsonProperty
        private String country;

        @JsonProperty
        private ProductEnums.DemandPlanningStatus demandPlanningStatus;

        @JsonProperty
        private LocalDate activationDate;

        @JsonProperty
        private String salesProfile;

        @JsonProperty
        private String salesProfileDesc;

        public String getCountry() {
            return country;
        }

        public void setCountry(String country) {
            this.country = country;
        }

        public ProductEnums.DemandPlanningStatus getDemandPlanningStatus() {
            return demandPlanningStatus;
        }

        public void setDemandPlanningStatus(ProductEnums.DemandPlanningStatus demandPlanningStatus) {
            this.demandPlanningStatus = demandPlanningStatus;
        }

        public LocalDate getActivationDate() {
            return activationDate;
        }

        public void setActivationDate(LocalDate activationDate) {
            this.activationDate = activationDate;
        }

        public String getSalesProfile() {
            return salesProfile; }

        public void setSalesProfile(String salesProfile) {
            this.salesProfile = salesProfile; }

        public String getSalesProfileDesc() {
            return salesProfileDesc; }

        public void setSalesProfileDesc(String salesProfileDesc) {
            this.salesProfileDesc = salesProfileDesc; }

        @Override
        public String toString() {
            final StringBuffer sb = new StringBuffer("DemandPlanning{");
            sb.append("country='").append(country).append('\'');
            sb.append(", demandPlanningStatus=").append(demandPlanningStatus);
            sb.append(", activationDate=").append(activationDate);
            sb.append(", salesProfile='").append(salesProfile).append('\'');
            sb.append(", salesProfileDesc='").append(salesProfileDesc).append('\'');
            sb.append('}');
            return sb.toString();
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Description {

        private TextDescType textDescType;

        private String textDesc;

        private String textLanguage;

        public TextDescType getTextDescType() {
            return textDescType;
        }

        public void setTextDescType(final TextDescType textDescType) {
            this.textDescType = textDescType;
        }

        public String getTextDesc() {
            return textDesc;
        }

        public void setTextDesc(final String textDesc) {
            this.textDesc = textDesc;
        }

        public String getTextLanguage() {
            return textLanguage;
        }

        public void setTextLanguage(final String textLanguage) {
            this.textLanguage = textLanguage;
        }

        @Override
        public boolean equals(final Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof Description)) {
                return false;
            }

            final Description that = (Description) o;

            if (getTextDescType() != that.getTextDescType()) {
                return false;
            }
            if (!getTextDesc().equals(that.getTextDesc())) {
                return false;
            }
            return getTextLanguage().equals(that.getTextLanguage());
        }

        @Override
        public int hashCode() {
            int result = getTextDescType().hashCode();
            result = 31 * result + getTextDesc().hashCode();
            result = 31 * result + getTextLanguage().hashCode();
            return result;
        }

        @Override
        public String toString() {
            return "Description{"
                    + "textDescType="
                    + textDescType
                    + ", textDesc='" + textDesc + '\''
                    + ", textLanguage='" + textLanguage + '\''
                    + '}';
        }
    }

    public static class ProductLife {

        private ProductEnums.PeriodIndicatorEnum periodIndicator;

        private String totalShelfLife;

        public ProductEnums.PeriodIndicatorEnum getPeriodIndicator() {
            return periodIndicator;
        }

        public void setPeriodIndicator(final ProductEnums.PeriodIndicatorEnum periodIndicator) {
            this.periodIndicator = periodIndicator;
        }

        public String getTotalShelfLife() {
            return totalShelfLife;
        }

        public void setTotalShelfLife(final String totalShelfLife) {
            this.totalShelfLife = totalShelfLife;
        }

        @Override
        public boolean equals(final Object o) {
            if (this == o) {
                return true;
            }

            if (o == null || getClass() != o.getClass()) {
                return false;
            }

            final ProductLife that = (ProductLife) o;

            return new EqualsBuilder()
                    .append(periodIndicator, that.periodIndicator)
                    .append(totalShelfLife, that.totalShelfLife)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(periodIndicator)
                    .append(totalShelfLife)
                    .toHashCode();
        }


        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("periodIndicator", periodIndicator)
                    .append("totalShelfLife", totalShelfLife)
                    .toString();
        }
    }

    public static class Size {

        private String primarySizeDesc;

        private String secondarySizeDesc;

        private int primarySizePosition;

        private int secondarySizePosition;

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

        public int getPrimarySizePosition() {
            return primarySizePosition;
        }

        public void setPrimarySizePosition(final int primarySizePosition) {
            this.primarySizePosition = primarySizePosition;
        }

        public int getSecondarySizePosition() {
            return secondarySizePosition;
        }

        public void setSecondarySizePosition(final int secondarySizePosition) {
            this.secondarySizePosition = secondarySizePosition;
        }
    }

    public static class LegacySize {

        private String primarySizeRange;

        private int primarySizeIndex;

        private String secondarySizeRange;

        private int secondarySizeIndex;

        public String getPrimarySizeRange() {
            return primarySizeRange;
        }

        public void setPrimarySizeRange(String primarySizeRange) {
            this.primarySizeRange = primarySizeRange;
        }

        public int getPrimarySizeIndex() {
            return primarySizeIndex;
        }

        public void setPrimarySizeIndex(int primarySizeIndex) {
            this.primarySizeIndex = primarySizeIndex;
        }

        public String getSecondarySizeRange() {
            return secondarySizeRange;
        }

        public void setSecondarySizeRange(String secondarySizeRange) {
            this.secondarySizeRange = secondarySizeRange;
        }

        public int getSecondarySizeIndex() {
            return secondarySizeIndex;
        }

        public void setSecondarySizeIndex(int secondarySizeIndex) {
            this.secondarySizeIndex = secondarySizeIndex;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;

            if (o == null || getClass() != o.getClass()) return false;

            LegacySize that = (LegacySize) o;

            return new EqualsBuilder()
                    .append(primarySizeIndex, that.primarySizeIndex)
                    .append(secondarySizeIndex, that.secondarySizeIndex)
                    .append(primarySizeRange, that.primarySizeRange)
                    .append(secondarySizeRange, that.secondarySizeRange)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(primarySizeRange)
                    .append(primarySizeIndex)
                    .append(secondarySizeRange)
                    .append(secondarySizeIndex)
                    .toHashCode();
        }

        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("primarySizeRange", primarySizeRange)
                    .append("primarySizeIndex", primarySizeIndex)
                    .append("secondarySizeRange", secondarySizeRange)
                    .append("secondarySizeIndex", secondarySizeIndex)
                    .toString();
        }
    }

    public static class ConsumerInformation {

        @JsonProperty
        private double alcoholPercentage;

        public double getAlcoholPercentage() {
            return alcoholPercentage;
        }

        public void setAlcoholPercentage(final double alcoholPercentage) {
            this.alcoholPercentage = alcoholPercentage;
        }

        @Override
        public String toString() {
            return "ConsumerInformation{"
                    + "alcoholPercentage=" + alcoholPercentage
                    + '}';
        }

        @Override
        public boolean equals(final Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }

            final ConsumerInformation that = (ConsumerInformation) o;

            return Double.compare(that.alcoholPercentage, alcoholPercentage) == 0;
        }

        @Override
        public int hashCode() {
            final long temp = Double.doubleToLongBits(alcoholPercentage);
            return (int) (temp ^ (temp >>> 32));
        }
    }
}
