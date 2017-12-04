package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonValue;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import org.apache.commons.lang.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.javers.core.metamodel.annotation.DiffIgnore;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import javax.xml.bind.annotation.XmlEnum;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashMap;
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
        "productCustomTax",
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
        "storeDisplaySales"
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
        "productCustomTax",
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
        "storeDisplaySales"
        })
@XmlRootElement(name = "Article")
// This is the annotation for MongoDB
// XStream annotations are for convenience of mapping understanding
@Document(collection = "#{applicationConfig.getCollectionName()}")
public class Product {

    public static final String NOT_DEFINED = "NotDefined";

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
    private ProductType productType;

    @JsonProperty
    @XStreamAlias("MerchandiseCat")
    private String merchandiseCat;

    @JsonProperty
    @XStreamAlias("ArticleCategory")
    private ProductCategory productCategory;

    @JsonProperty
    @XStreamAlias("CreatedTimestamp")
    @DiffIgnore
    private Instant createdTimestamp;

    @JsonProperty
    @XStreamAlias("Barcode")
    private Map<BarcodeType, String> barcodes;

    @JsonProperty
    @XStreamAlias("Status")
    private String status;

    @JsonProperty
    @XStreamAlias("AssortmentListType")
    private AssortmentListType assortmentListType;

    @JsonProperty
    @XStreamAlias("BarcodeReqInd")
    private boolean barcodeIndicator;

    @JsonProperty
    @XStreamAlias("Stroke")
    private String strokeNumber;

    @JsonProperty
    @XStreamAlias("HierarchyLevel8")
    private String hierarchyLevel8;

    @JsonProperty
    @XStreamAlias("ColourDesc")
    private String colourDesc;

    @JsonProperty
    @XStreamAlias("ColourCode")
    private String colourCode;

    /**
     * Will set the default as 'N', aka products are not outlet unless they have any value in this SAP field.
     */
    @JsonProperty
    @XStreamAlias("ARMethodOutlets")
    private String outletProduct;

    @JsonProperty
    private ProductCustomTax productCustomTax;

    @JsonProperty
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
    private BaseTradeItemFormat baseTradeItemFormat;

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

    public ProductType getProductType() {
        return productType;
    }

    public void setProductType(final ProductType productType) {
        this.productType = productType;
    }

    public String getMerchandiseCat() {
        return merchandiseCat;
    }

    public void setMerchandiseCat(final String merchandiseCat) {
        this.merchandiseCat = merchandiseCat;
    }

    public ProductCategory getProductCategory() {
        return productCategory;
    }

    public void setProductCategory(final ProductCategory productCategory) {
        this.productCategory = productCategory;
    }

    public Instant getCreatedTimestamp() {
        return createdTimestamp;
    }

    public void setCreatedTimestamp(final Instant createdTimestamp) {
        this.createdTimestamp = createdTimestamp;
    }

    public Map<BarcodeType, String> getBarcodes() {
        return barcodes;
    }

    public void setBarcodes(final Map<BarcodeType, String> barcode) {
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

    public ProductCustomTax getProductCustomTax() {
        return productCustomTax;
    }

    public void setProductCustomTax(final ProductCustomTax productCustomTax) {
        this.productCustomTax = productCustomTax;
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

    public AssortmentListType getAssortmentListType() {
        return assortmentListType;
    }

    public void setAssortmentListType(final AssortmentListType assortmentListType) {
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
                .append(productCustomTax, product.productCustomTax)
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
                .append(productCustomTax)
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
                + ", barcodes='" + barcodes.toString() + '\''
                + ", status='" + status + '\''
                + ", strokeNumber='" + strokeNumber + '\''
                + ", barcodeIndicator='" + barcodeIndicator + '\''
                + ", hierarchyLevel8='" + hierarchyLevel8 + '\''
                + ", colourCode='" + colourCode + '\''
                + ", colourDesc='" + colourDesc + '\''
                + ", outletProduct='" + outletProduct + '\''
                + ", productCustomTax='" + productCustomTax + '\''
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
                + '}';
    }

    public ProductSeason getSeason() {
        return season;
    }

    public void setSeason(final ProductSeason season) {
        this.season = season;
    }

    public BaseTradeItemFormat getBaseTradeItemFormat() {
        return baseTradeItemFormat;
    }

    public void setBaseTradeItemFormat(final BaseTradeItemFormat baseTradeItemFormat) {
        this.baseTradeItemFormat = baseTradeItemFormat;
    }

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public static class DemandPlanning {

        public enum Status {
            ACTIVE("Active"),
            INACTIVE("Inactive"),
            NOT_PLANNED("NotPlanned"),
            NOT_DEFINED(Product.NOT_DEFINED);

            private String value;

            Status(final String value) {
                this.value = value;
            }

            public String getValue() {
                return value;
            }
        }

        @JsonProperty
        private String country;

        @JsonProperty
        private Status status;

        @JsonProperty
        private LocalDate activationDate;

        public String getCountry() {
            return country;
        }

        public void setCountry(String country) {
            this.country = country;
        }

        public Status getStatus() {
            return status;
        }

        public void setStatus(Status status) {
            this.status = status;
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
            sb.append(", status=").append(status);
            sb.append(", activationDate=").append(activationDate);
            sb.append('}');
            return sb.toString();
        }
    }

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

    public enum BaseTradeItemFormat {
        EA("EA"), KGM("KGM"), UNKNOWN(""), NOT_DEFINED(Product.NOT_DEFINED);

        private String value;

        private static final Map<String, BaseTradeItemFormat> CONSTANTS = new HashMap<String, BaseTradeItemFormat>();

        static {
            for (BaseTradeItemFormat c : values()) {
                CONSTANTS.put(c.value, c);
            }
        }

        BaseTradeItemFormat(final String value) {
            this.value = value.toUpperCase();
        }

        /**
         * Map the string values of Base Trade Item Format to the enum.
         *
         * @param value
         * 		string name of the base trade item format type
         * @return State enum matching the base trade item format type
         */
        @JsonCreator
        public static BaseTradeItemFormat fromValue(final String value) {
            if (value == null) {
                return UNKNOWN;
            }
            final BaseTradeItemFormat constant = CONSTANTS.get(value.toUpperCase().trim());
            if (constant == null) {
                return UNKNOWN;
            } else {
                return constant;
            }
        }
    }

    public enum TextDescType {
        TILL,
        LONG,
        NotDefined;
    }

    public static class ProductLife {

        private String periodIndicator;

        private String totalShelfLife;

        public String getPeriodIndicator() {
            return periodIndicator;
        }

        public void setPeriodIndicator(final String periodIndicator) {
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
            if (this == o) return true;

            if (o == null || getClass() != o.getClass()) return false;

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

    public enum ProductCategory {
        SINGLE_ART("SingleArticle"),
        SALES_SET("SalesSet"),
        VARIANT_ART("VariantArticle"),
        NOT_DEFINED(Product.NOT_DEFINED);

        private String value;

        private static final Map<String, Product.ProductCategory> CONSTANTS = new HashMap<String, Product.ProductCategory>();

        static {
            for (Product.ProductCategory c : values()) {
                CONSTANTS.put(c.value, c);
            }
        }

        ProductCategory(final String value) {
            this.value = value;
        }

        /**
         * Map the string values of ProductType types to the enum.
         *
         * @param value
         * 		string name of the state
         * @return State enum matching the ProductType type
         */
        @JsonCreator
        public static Product.ProductCategory fromValue(final String value) {
            final Product.ProductCategory constant = CONSTANTS.get(value);
            if (constant == null) {
                throw new IllegalArgumentException(value);
            } else {
                return constant;
            }
        }

        public String getValue() {
            return value;
        }
    }

    public enum PeriodIndicatorEnum {
        H("Hour"),
        D("Day"),
        W("Week"),
        M("Month"),
        Y("Year"),
        NOT_DEFINED(Product.NOT_DEFINED);
        private String value;

        PeriodIndicatorEnum(final String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    public enum BarcodeType {
        UPC("UPC"),
        EAN13("EAN13"),
        EAN8("EAN8"),
        SHORTCODE("SHORTCODE"),
        NOT_DEFINED(Product.NOT_DEFINED),
        NOTDEFINED("NOTDEFINED");

        private String value;

        private static final Map<String, BarcodeType> CONSTANTS = new HashMap<String, BarcodeType>();

        static {
            for (BarcodeType c : values()) {
                CONSTANTS.put(c.value, c);
            }
        }

        BarcodeType(final String value) {
            this.value = value.toUpperCase();
        }

        /**
         * Map the string values of Barcode type to the enum.
         *
         * @param value
         * 		string name of the barcode type
         * @return State enum matching the barcode type
         */
        @JsonCreator
        public static BarcodeType fromValue(final String value) {
            final BarcodeType constant = CONSTANTS.get(value.toUpperCase());
            if (constant == null) {
                throw new IllegalArgumentException(value);
            } else {
                return constant;
            }
        }

        @Override
        public String toString() {
            return this.value.toUpperCase();
        }

        @JsonValue
        public String value() {
            return this.value.toUpperCase();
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

    @XmlEnum
    public enum SeasonCode {
        SP {
            @Override
            public String toString() {
                return "Spring";
            }

        },
        SU {
            @Override
            public String toString() {
                return "Summer";
            }
        },
        AU {
            @Override
            public String toString() {
                return "Autumn";
            }
        },
        WI {
            @Override
            public String toString() {
                return "Winter";
            }

        },
        NOT_DEFINED {
            @Override
            public String toString() {
                return Product.NOT_DEFINED;
            }

        }
    }


    @XmlEnum
    public enum ProductType {
        FASHION("Fashion"),
        HARD_GOODS("HardGoods"),
        GIFT_CARDS("GiftCards"),
        PERISHABLES("Perishables"),
        FOODS_NON_PERISHABLES("FoodsNonPerishables"),
        HOUSEHOLD_GOODS("HouseholdGoods"),
        PICK_AND_MIX("PickAndMix"),
        RAW_MATERIALS("RawMaterials"),
        MADE_IN_STORE("MadeInStore"),
        FOOD_COUPONS("FoodCoupons"),
        GM_DEPT_BUCKET_CODES("GMDeptBucketCodes"),
        FOOD_NON_STORK("FoodNonStock"),
        LAUNCH_PACK("LaunchPack"),
        GIFT_VOUCHERS("GiftVouchers"),
        TOP_UP_FOR_MOBILE("TopupForMobile"),
        I_TUNES("iTunes"),
        NATIONAL_LOTTERY("NationalLottery"),
        GM_COUPONS("GMCoupons"),
        FOOD_BUCKET_CODES("FoodBucketCodes"),
        GM_SERVICE_ARTICLES("GMServiceArticles"),
        HOSPITALITY_DUMMY_COUPON("HospitalityDummyCoupon"),
        DUMMY_ART_FOR_ART_HIERAR("DummyProductForProductHierarchy"),
        FURNITURE_SUNDRY_ARTICLES("FurnitureSundryProducts"),
        SERVICE("Service"),
        NON_MERCHANDISE_STOCKED("NonMerchandiseStocked"),
        EMPTIES("Empties"),
        CARTON_IDS_PACKAGING("CartonIDsPackaging"),
        PACKAGING_MAT_FOR_EDC_OR_NDC("PackagingMatForEDC"),
        CONSUMABLES("Consumables"),
        REFERENCE_ARTICLE("ReferenceProduct"),
        OTHER("Other"),
        NOT_DEFINED(Product.NOT_DEFINED);

        private String value;

        private static final Map<String, Product.ProductType> CONSTANTS = new HashMap<String, Product.ProductType>();

        static {
            for (Product.ProductType c : values()) {
                CONSTANTS.put(c.value, c);
            }
        }

        ProductType(final String value) {
            this.value = value;
        }

        /**
         * Map the string values of ProductType types to the enum.
         *
         * @param value
         * 		string name of the state
         * @return State enum matching the ProductType type
         */
        @JsonCreator
        public static Product.ProductType fromValue(final String value) {
            final Product.ProductType constant = CONSTANTS.get(value);
            if (constant == null) {
                throw new IllegalArgumentException(value);
            } else {
                return constant;
            }
        }

        @Override
        public String toString() {
            return this.value;
        }

        @JsonValue
        public String value() {
            return this.value;
        }
    }

    @XmlEnum
    public enum AssortmentListType {
        C_AND_H("ClothingAndHome"),
        FOODS("Foods"),
        OUTLET("Outlet"),
        NOT_DEFINED(Product.NOT_DEFINED);

        private String value;

        private static final Map<String, Product.AssortmentListType> CONSTANTS = new HashMap<String, Product.AssortmentListType>();

        static {
            for (Product.AssortmentListType c : values()) {
                CONSTANTS.put(c.value, c);
            }
        }

        AssortmentListType(final String value) {
            this.value = value;
        }

        /**
         * Map the string values of ProductType types to the enum.
         *
         * @param value
         * 		string name of the state
         * @return State enum matching the ProductType type
         */
        @JsonCreator
        public static Product.AssortmentListType fromValue(final String value) {
            final Product.AssortmentListType constant = CONSTANTS.get(value);
            if (constant == null) {
                throw new IllegalArgumentException(value);
            } else {
                return constant;
            }
        }

        @Override
        public String toString() {
            return this.value;
        }

        @JsonValue
        public String value() {
            return this.value;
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
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;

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
