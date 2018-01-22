package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.extractor.domain.persistence.ProductEnums.TextDescType;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.javers.core.metamodel.annotation.DiffIgnore;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder(
        {
                "productId",
                "productCategory",
                "parentProductId",
                "merchandiseCat",
                "barcodes",
                "status",
                "assortmentListType",
                "productType",
                "createdTimestamp",
                "strokeNumber",
                "hierarchyLevel8",
                "colourCode",
                "colourDesc",
                "outletProduct",
                "customs",
                "productDescriptions",
                "size",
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
@XmlType(propOrder =
        {
                "productId",
                "productCategory",
                "parentProductId",
                "merchandiseCat",
                "barcodes",
                "status",
                "assortmentListType",
                "productType",
                "createdTimestamp",
                "strokeNumber",
                "hierarchyLevel8",
                "colourCode",
                "colourDesc",
                "outletProduct",
                "customs",
                "productDescriptions",
                "size",
                "isEcomExclusive",
                "season",
                "baseTradeItemFormat",
                "demandPlanning",
                "version",
                "tax",
                "groups",
                "strokeDesc",
                "storeDisplaySales",
                "freshChilled"
        })
@XmlRootElement(name = "Article")
// This is the annotation for MongoDB
// XStream annotations are for convenience of mapping understanding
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
    @XStreamAlias("ArticleNo")
    @Id
    private String productId;

    @JsonProperty
    @XStreamAlias("ParentArticleNo")
    private String parentProductId;

    @JsonProperty
    @XStreamAlias("ArticleType")
    private ProductEnums.ProductType productType;

    @JsonProperty
    @XStreamAlias("MerchandiseCat")
    private String merchandiseCat;

    @JsonProperty
    @XStreamAlias("ArticleCategory")
    private ProductEnums.ProductCategory productCategory;

    @JsonProperty
    @XStreamAlias("CreatedTimestamp")
    @DiffIgnore
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    private Instant createdTimestamp;

    @JsonProperty
    @XStreamAlias("Barcode")
    @Indexed(name = "barcode_1")
    private Map<ProductEnums.BarcodeType, String> barcodes;

    @JsonProperty
    @XStreamAlias("Status")
    private String status;

    @JsonProperty
    @XStreamAlias("AssortmentListType")
    @Indexed(name = "assortmentListType_1")
    private ProductEnums.AssortmentListType assortmentListType;

    @JsonProperty
    @XStreamAlias("BarcodeReqInd")
    private boolean barcodeIndicator;

    @JsonProperty
    @XStreamAlias("Stroke")
    @Indexed(name = "strokeNumber_1")
    private String strokeNumber;

    @JsonProperty
    @XStreamAlias("HierarchyLevel8")
    private String hierarchyLevel8;

    @JsonProperty
    @XStreamAlias("ColourDesc")
    private String colourDesc;

    @JsonProperty
    @XStreamAlias("ColourCode")
    @Indexed(name = "colourCode_1")
    private String colourCode;

    @JsonProperty
    private LocalDate suspendedDate;

    /**
     * Will set the default as 'N', aka products are not outlet unless they have any value in this SAP field.
     */
    @JsonProperty
    @XStreamAlias("ARMethodOutlets")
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

    @XStreamAlias("Size")
    private Size size;

    @JsonProperty
    @XStreamAlias("EcomExclusive")
    private boolean isEcomExclusive;

    @JsonProperty
    @XStreamAlias("Season")
    private ProductSeason season;

    @JsonProperty
    @XStreamAlias("BaseUoM")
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

    public Instant getCreatedTimestamp() {
        return createdTimestamp;
    }

    public void setCreatedTimestamp(final Instant createdTimestamp) {
        this.createdTimestamp = createdTimestamp;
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
                .append(productId, product.productId)
                .append(parentProductId, product.parentProductId)
                .append(productType, product.productType)
                .append(assortmentListType, product.assortmentListType)
                .append(merchandiseCat, product.merchandiseCat)
                .append(productCategory, product.productCategory)
                .append(createdTimestamp, product.createdTimestamp)
                .append(barcodes, product.barcodes)
                .append(status, product.status)
                .append(strokeNumber, product.strokeNumber)
                .append(barcodeIndicator, product.barcodeIndicator)
                .append(hierarchyLevel8, product.hierarchyLevel8)
                .append(colourCode, product.colourCode)
                .append(outletProduct, product.outletProduct)
                .append(customs, product.customs)
                .append(productDescriptions, product.productDescriptions)
                .append(consumerInformation, product.consumerInformation)
                .append(productRestrictions, product.productRestrictions)
                .append(size, product.size)
                .append(colourDesc, product.colourDesc)
                .append(isEcomExclusive, product.isEcomExclusive)
                .append(baseTradeItemFormat, product.baseTradeItemFormat)
                .append(productLife, product.productLife)
                .append(demandPlanning, product.demandPlanning)
                .append(version, product.version)
                .append(groups, product.groups)
                .append(tax, product.tax)
                .append(strokeDesc, product.strokeDesc)
                .append(storeDisplaySales, product.storeDisplaySales)
                .append(freshChilled, product.freshChilled)
                .append(suspendedDate, product.suspendedDate)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(productId)
                .append(parentProductId)
                .append(productType)
                .append(assortmentListType)
                .append(merchandiseCat)
                .append(productCategory)
                .append(createdTimestamp)
                .append(barcodes)
                .append(status)
                .append(strokeNumber)
                .append(barcodeIndicator)
                .append(hierarchyLevel8)
                .append(colourCode)
                .append(outletProduct)
                .append(customs)
                .append(productDescriptions)
                .append(consumerInformation)
                .append(productRestrictions)
                .append(size)
                .append(colourDesc)
                .append(isEcomExclusive)
                .append(season)
                .append(baseTradeItemFormat)
                .append(productLife)
                .append(demandPlanning)
                .append(version)
                .append(groups)
                .append(tax)
                .append(strokeDesc)
                .append(storeDisplaySales)
                .append(freshChilled)
                .append(suspendedDate)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "Product{"
                + "productId='" + productId + '\''
                + ", parentProductId='" + parentProductId + '\''
                + ", productType='" + productType + '\''
                + ", assortmentListType='" + assortmentListType + '\''
                + ", merchandiseCat='" + merchandiseCat + '\''
                + ", productCategory='" + productCategory + '\''
                + ", createdTimestamp=" + createdTimestamp
                + ", barcodes='" + barcodes + '\''
                + ", status='" + status + '\''
                + ", strokeNumber='" + strokeNumber + '\''
                + ", barcodeIndicator='" + barcodeIndicator + '\''
                + ", hierarchyLevel8='" + hierarchyLevel8 + '\''
                + ", colourCode='" + colourCode + '\''
                + ", colourDesc='" + colourDesc + '\''
                + ", outletProduct='" + outletProduct + '\''
                + ", customs='" + customs + '\''
                + ", productDescriptions='" + productDescriptions.toString() + '\''
                + ", consumerInformation='" + consumerInformation + '\''
                + ", productRestrictions='" + productRestrictions + '\''
                + ", size='" + size + '\''
                + ", ecomExclusive='" + isEcomExclusive + '\''
                + ", season='" + season + '\''
                + ", baseTradeItemFormat='" + baseTradeItemFormat + '\''
                + ", productLife='" + productLife + '\''
                + ", version='" + version + '\''
                + ", tax='" + tax + '\''
                + ", groups='" + groups + '\''
                + ", strokeDesc='" + strokeDesc + '\''
                + ", storeDisplaySales='" + storeDisplaySales + '\''
                + ", freshChilled='" + freshChilled + '\''
                + ", suspendedDate='" + suspendedDate + '\''
                + '}';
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

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public static class DemandPlanning {

        @JsonProperty
        private String country;

        @JsonProperty
        private ProductEnums.DemandPlanningStatus demandPlanningStatus;

        @JsonProperty
        private LocalDate activationDate;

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

        @Override
        public String toString() {
            final StringBuffer sb = new StringBuffer("DemandPlanning{");
            sb.append("country='").append(country).append('\'');
            sb.append(", demandPlanningStatus=").append(demandPlanningStatus);
            sb.append(", activationDate=").append(activationDate);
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

    public static class ConsumerInformation {

        @JsonProperty
        @XStreamAlias("AlcoholPercentage")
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
