package com.marksandspencer.dataextract.domain;


import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonValue;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import org.apache.commons.lang.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import javax.xml.bind.annotation.XmlEnum;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "productId",
        "productDescriptions",
        "productCategory",
        "parentProductId",
        "merchandiseCat",
        "barcodes",
        "status",
        "assortmentListType",
        "productType",
        "createdTimestamp",
        "strokeNumber",
        "barcodeIndicator",
        "hierarchyLevel8",
        "colourCode",
        "colourDesc",
        "alcoholPercentage",
        "productRestrictions",
        "productCustomTax",
        "size",
        "ecomExclusive",
        "season",
        "baseTradeItemFormat",
        "version",
        "tax",
        "groups",
        "strokeDesc",
        "storeDisplaySales"
        })
@Document(collection = "#{applicationConfig.getCollectionName()}")
public class Product {

    /**
     * Please note the attributes below are currently not comprehensive of
     * the entire product object.
     */
    @JsonProperty
    @Id
    private String productId;

    @JsonProperty
    private String parentProductId;

    @JsonProperty
    private ProductType productType;

    @JsonProperty
    private String merchandiseCat;

    @JsonProperty
    private String productCategory;

    @JsonProperty
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant createdTimestamp;

    @JsonProperty
    private Barcodes barcodes;

    @JsonProperty
    private String status;

    @JsonProperty
    private AssortmentListType assortmentListType;

    @JsonProperty
    private String strokeNumber;

    @JsonProperty
    private String hierarchyLevel8;

    @JsonProperty
    private String colourCode;

    @JsonProperty
    private boolean barcodeIndicator;

    @JsonProperty
    private String colourDesc;

    @JsonProperty
    private ProductCustomTax productCustomTax;

    @JsonProperty
    private List<Product.Description> productDescriptions;

    @JsonProperty
    private ConsumerInformation consumerInformation;

    @JsonProperty
    private ProductRestrictions productRestrictions;

    @JsonProperty
    private Size size;

    @JsonProperty
    private Season season;

    @JsonProperty
    private boolean ecomExclusive;

    @JsonProperty
    private ProductLife productLife;

    @JsonProperty
    private BaseTradeItemFormat baseTradeItemFormat;

    @JsonProperty
    private List<Product.DemandPlanning> demandPlanning;

    @JsonProperty
    private List<Version> version;

    public List<Version> getVersion() {
        return version;
    }

    public void setVersion(List<Version> version) {
        this.version = version;
    }

    @JsonProperty
    private ProductGroups groups;

    @JsonProperty
    private List<Tax> tax;

    @JsonProperty
    private List<StrokeDescription> strokeDesc;

    @JsonProperty
    private StoreDisplaySales storeDisplaySales;

    public BaseTradeItemFormat getBaseTradeItemFormat() {
        return baseTradeItemFormat;
    }

    public void setBaseTradeItemFormat(final BaseTradeItemFormat baseTradeItemFormat) {
        this.baseTradeItemFormat = baseTradeItemFormat;
    }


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

    public String getProductCategory() {
        return productCategory;
    }

    public void setProductCategory(final String productCategory) {
        this.productCategory = productCategory;
    }

    public Instant getCreatedTimestamp() {
        return createdTimestamp;
    }

    public void setCreatedTimestamp(final Instant createdTimestamp) {
        this.createdTimestamp = createdTimestamp;
    }

    public List<Description> getProductDescriptions() {
        return productDescriptions;
    }

    public void setProductDescriptions(final List<Description> productDescriptions) {
        this.productDescriptions = productDescriptions;
    }

    public Barcodes getBarcodes() {
        return barcodes;
    }

    public void setBarcodes(final Barcodes barcodes) {
        this.barcodes = barcodes;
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

    public ProductCustomTax getProductCustomTax() {
        return productCustomTax;
    }

    public void setProductCustomTax(final ProductCustomTax productCustomTax) {
        this.productCustomTax = productCustomTax;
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

    public boolean isBarcodeIndicator() {
        return barcodeIndicator;
    }

    public void setBarcodeIndicator(final boolean barcodeIndicator) {
        this.barcodeIndicator = barcodeIndicator;
    }

    public Season getSeason() {
        return season;
    }

    public void setSeason(final Season season) {
        this.season = season;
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
                .append(colourDesc, product.colourDesc)
                .append(productCustomTax, product.productCustomTax)
                .append(productDescriptions, product.productDescriptions)
                .append(consumerInformation, product.consumerInformation)
                .append(productRestrictions, product.productRestrictions)
                .append(size, product.size)
                .append(season, product.season)
                .append(productLife, product.productLife)
                .append(baseTradeItemFormat, product.getBaseTradeItemFormat())
                .append(demandPlanning, product.getDemandPlanning())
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
                .append(colourDesc)
                .append(productCustomTax)
                .append(productDescriptions)
                .append(consumerInformation)
                .append(productRestrictions)
                .append(size)
                .append(season)
                .append(productLife)
                .append(baseTradeItemFormat)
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
                + ", barcodes=" + barcodes
                + ", status='" + status + '\''
                + ", strokeNumber='" + strokeNumber + '\''
                + ", barcodeIndicator='" + barcodeIndicator + '\''
                + ", hierarchyLevel8='" + hierarchyLevel8 + '\''
                + ", colourCode='" + colourCode + '\''
                + ", colourDesc='" + colourDesc + '\''
                + ", productCustomTax=" + productCustomTax
                + ", productDescriptions=" + productDescriptions
                + ", consumerInformation='" + consumerInformation + '\''
                + ", productRestrictions=" + productRestrictions + '\''
                + ", size=" + size + '\''
                + ", ecomExclusive" + ecomExclusive + '\''
                + ", season=" + season + '\''
                + ", productLife=" + productLife + '\''
                + ", baseTradeItemFormat=" + baseTradeItemFormat + '\''
                + ", version='" + version + '\''
                + ", tax='" + tax + '\''
                + ", groups='" + groups + '\''
                + ", strokeDesc='" + strokeDesc + '\''
                + ", storeDisplaySales='" + storeDisplaySales + '\''
                + '}';
    }

    public boolean isEcomExclusive() {
        return ecomExclusive;
    }

    public void setEcomExclusive(final boolean ecomExclusive) {
        this.ecomExclusive = ecomExclusive;
    }


    public enum BaseTradeItemFormat {
        EA("EA"), KGM("KGM"), UNKNOWN("");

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

    public static class DemandPlanning {
        public enum Status {
            ACTIVE,
            INACTIVE,
            NOT_PLANNED
        }

        @JsonProperty(value = "country")
        @Field(value = "country")
        private String country;

        @JsonProperty(value = "status")
        @Field(value = "status")
        private Status status;

        @JsonProperty(value = "activationDate")
        @Field(value = "activationDate")
        @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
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
    }

    public static class Barcodes {

        /**
         * The UPC is set with only 8 digits.
         */
        @JsonProperty(value = "UPC")
        @Field(value = "UPC")
        private String upc;

        /**
         * The EAN13 is set with only 13 digits.
         */
        @JsonProperty(value = "EAN13")
        @Field(value = "EAN13")
        private String ean13;

        @JsonProperty(value = "EAN8")
        @Field(value = "EAN8")
        private String ean8;

        @JsonProperty(value = "SHORTCODE")
        @Field(value = "SHORTCODE")
        private String shortCode;

        public String getUpc() {
            return upc;
        }


        public void setUpc(final String upc) {
            this.upc = upc;
        }

        public String getEan8() {
            return ean8;
        }

        public void setEan8(final String ean8) {
            this.ean8 = ean8;
        }

        public String getEan13() {
            return ean13;
        }

        public void setEan13(final String ean13) {
            this.ean13 = ean13;
        }

        public String getShortCode() {
            return shortCode;
        }

        public void setShortCode(final String shortCode) {
            this.shortCode = shortCode;
        }

        @Override
        public String toString() {
            return "{UPC='" + upc + '\''
                    + ", EAN8='" + ean8 + '\''
                    + ", EAN13='" + ean13 + '\''
                    + ", SHORTCODE='" + shortCode + '\''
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

            final Barcodes barcode = (Barcodes) o;

            return new EqualsBuilder()
                    .append(upc, barcode.upc)
                    .append(ean8, barcode.ean8)
                    .append(ean13, barcode.ean13)
                    .append(shortCode, barcode.shortCode)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(upc)
                    .append(ean8)
                    .append(ean13)
                    .append(shortCode)
                    .toHashCode();
        }
    }

    public static class Size {


        @JsonProperty(value = "primarySizeDesc")
        @Field(value = "primarySizeDesc")
        private String primarySizeDesc;

        @JsonProperty(value = "primarySizePosition")
        @Field(value = "primarySizePosition")
        private int primarySizePosition;

        @JsonProperty(value = "secondarySizeDesc")
        @Field(value = "secondarySizeDesc")
        private String secondarySizeDesc;

        @JsonProperty(value = "secondarySizePosition")
        @Field(value = "secondarySizePosition")
        private int secondarySizePosition;

        public String getPrimarySizeDesc() {
            return primarySizeDesc;
        }

        public void setPrimarySizeDesc(final String primarySizeDesc) {
            this.primarySizeDesc = primarySizeDesc;
        }

        public int getPrimarySizePosition() {
            return primarySizePosition;
        }

        public void setPrimarySizePosition(final int primarySizePosition) {
            this.primarySizePosition = primarySizePosition;
        }

        public String getSecondarySizeDesc() {
            return secondarySizeDesc;
        }

        public void setSecondarySizeDesc(final String secondarySizeDesc) {
            this.secondarySizeDesc = secondarySizeDesc;
        }

        public int getSecondarySizePosition() {
            return secondarySizePosition;
        }

        public void setSecondarySizePosition(final int secondarySizePosition) {
            this.secondarySizePosition = secondarySizePosition;
        }

        @Override
        public String toString() {
            return "{ primarySizeDesc='" + primarySizeDesc + '\''
                    + ", primarySizePosition='" + primarySizePosition + '\''
                    + ", secondarySizeDesc='" + secondarySizeDesc + '\''
                    + ", secondarySizePosition='" + secondarySizePosition + '\''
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

            final Size size = (Size) o;

            return new EqualsBuilder()
                    .append(primarySizeDesc, size.primarySizeDesc)
                    .append(primarySizePosition, size.primarySizePosition)
                    .append(secondarySizeDesc, size.secondarySizeDesc)
                    .append(secondarySizePosition, size.secondarySizePosition)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(primarySizeDesc)
                    .append(primarySizePosition)
                    .append(secondarySizeDesc)
                    .append(secondarySizePosition)
                    .toHashCode();
        }
    }

    public static class Description {

        private TextDescType textDescType;

        private String textDesc;

        public String getTextLanguage() {
            return textLanguage;
        }

        public void setTextLanguage(final String textLanguage) {
            this.textLanguage = textLanguage;
        }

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

        @Override
        public boolean equals(final Object o) {
            if (this == o) {
                return true;
            }

            if (o == null || getClass() != o.getClass()) {
                return false;
            }

            final Description description = (Description) o;

            return new EqualsBuilder()
                    .append(textDescType, description.textDescType)
                    .append(textDesc, description.textDesc)
                    .append(textLanguage, description.textLanguage)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(textDescType)
                    .append(textDesc)
                    .append(textLanguage)
                    .toHashCode();
        }

        @Override
        public String toString() {
            return "Description{"
                    + "textDescType='" + textDescType + '\''
                    + ", textDesc='" + textDesc + '\''
                    + ", textLanguage='" + textLanguage + '\''
                    + '}';
        }
    }

    public enum TextDescType {
        TILL,
        LONG;

    }


    @XmlEnum
    public enum ProductType {
        FASHION("Fashion"),
        HARD_GOODS("Hard Goods"),
        GIFT_CARDS("Gift Cards"),
        PERISHABLES("Perishables"),
        FOODS_NON_PERISHABLES("Foods (non perishables)"),
        HOUSEHOLD_GOODS("Household Goods"),
        PICK_AND_MIX("Pick & Mix"),
        RAW_MATERIALS("Raw materials"),
        MADE_IN_STORE("Made in Store"),
        FOOD_COUPONS("Food Coupons."),
        GM_DEPT_BUCKET_CODES("GM Dept Bucket Codes"),
        FOOD_NON_STORK("Food Non Stock"),
        LAUNCH_PACK("Launch Pack"),
        GIFT_VOUCHERS("Gift Vouchers"),
        TOP_UP_FOR_MOBILE("Topup For Mobile"),
        I_TUNES("iTunes"),
        NATIONAL_LOTTERY("National Lottery"),
        GM_COUPONS("GM Coupons"),
        FOOD_BUCKET_CODES("Food Bucket Codes"),
        GM_SERVICE_ARTICLES("GM Service Articles"),
        HOSPITALITY_DUMMY_COMPON("Hospitality Dummy Compon."),
        DUMMY_ART_FOR_ART_HIERAR("Dummy Art. for Art.hierar"),
        FURNITURE_SUNDRY_ARTICLES("Furniture Sundry Articles"),
        SERVICE("Service"),
        NON_MERCHANDISE_STOCKED("Non-merchandise - Stocked"),
        EMPTIES("Empties"),
        CARTON_IDS_PACKAGING("Carton IDs - Packaging"),
        PACKAGING_MAT_FOR_EDC_OR_NDC("Packaging Mat for EDC/NDC"),
        CONSUMABLES("Consumables"),
        REFERENCE_ARTICLE("Reference Article"),
        OTHER("Other");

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
        C_AND_H("C&H"),
        FOODS("Foods"),
        OUTLET("Outlet");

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


