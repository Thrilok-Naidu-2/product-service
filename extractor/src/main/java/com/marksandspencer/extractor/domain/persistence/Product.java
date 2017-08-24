package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonValue;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.javers.core.metamodel.annotation.DiffIgnore;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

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
        "productType",
        "createdTimestamp",
        "createdOn",
        "lastChange",
        "strokeNumber",
        "hierarchyLevel8",
        "colourCode",
        "colourDesc",
        "outletProduct",
        "productCustomTax",
        "productDescriptions",
        "size"
        })
@XmlType(propOrder =
        {
        "productId",
        "productCategory",
        "parentProductId",
        "merchandiseCat",
        "barcodes",
        "status",
        "productType",
        "createdTimestamp",
        "createdOn",
        "lastChange",
        "strokeNumber",
        "hierarchyLevel8",
        "colourCode",
        "colourDesc",
        "outletProduct",
        "productCustomTax",
        "productDescriptions",
        "size"
        })
@XmlRootElement(name = "Article")
// This is the annotation for MongoDB
// XStream annotations are for convenience of mapping understanding
@Document(collection = "#{applicationConfig.getCollectionName()}")
//@Document(collection = "#{applicationConfig.getCollectionName()}")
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
    private String productType;

    @JsonProperty
    @XStreamAlias("MerchandiseCat")
    private String merchandiseCat;

    @JsonProperty
    @XStreamAlias("ArticleCategory")
    private String productCategory;

	@JsonProperty
	@XStreamAlias("CreatedTimestamp")
	@DiffIgnore
	private Instant createdTimestamp;

	@JsonProperty
	@XStreamAlias("CreatedOn")
	@DiffIgnore
	private LocalDate createdOn;

	@JsonProperty
	@XStreamAlias("LastChange")
	@DiffIgnore
	private LocalDate lastChange;

    @JsonProperty
    @XStreamAlias("Barcode")
    private Map<BarcodeType, String> barcodes;

    @JsonProperty
    @XStreamAlias("Status")
    private String status;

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

    @XStreamAlias("AlcoholPercentage")
    private String alcoholPercentage;

    @JsonProperty
    private ProductRestrictions productRestrictions;

    @XStreamAlias("Size")
    private Size size;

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

    public String getProductType() {
        return productType;
    }

    public void setProductType(final String productType) {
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

    public LocalDate getCreatedOn() {
        return createdOn;
    }

    public void setCreatedOn(final LocalDate createdOn) {
        this.createdOn = createdOn;
    }

    public LocalDate getLastChange() {
        return lastChange;
    }

    public void setLastChange(final LocalDate lastChange) {
        this.lastChange = lastChange;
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

    public String getAlcoholPercentage() {
        return alcoholPercentage;
    }

    public void setAlcoholPercentage(final String alcoholPercentage) {
        this.alcoholPercentage = alcoholPercentage;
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

    public void setSize(Size size) {
        this.size = size;
    }

    public String getColourDesc() {
        return colourDesc;
    }

    public void setColourDesc(String colourDesc) {
        this.colourDesc = colourDesc;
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
                .append(merchandiseCat, product.merchandiseCat)
                .append(productCategory, product.productCategory)
                .append(createdTimestamp, product.createdTimestamp)
                .append(createdOn, product.createdOn)
                .append(lastChange, product.lastChange)
                .append(barcodes, product.barcodes)
                .append(status, product.status)
                .append(strokeNumber, product.strokeNumber)
                .append(hierarchyLevel8, product.hierarchyLevel8)
                .append(colourCode, product.colourCode)
                .append(outletProduct, product.outletProduct)
                .append(productCustomTax, product.productCustomTax)
                .append(productDescriptions, product.productDescriptions)
                .append(alcoholPercentage, product.alcoholPercentage)
                .append(productRestrictions, product.productRestrictions)
                .append(size, product.size)
                .append(colourDesc, product.colourDesc)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(productId)
                .append(parentProductId)
                .append(productType)
                .append(merchandiseCat)
                .append(productCategory)
                .append(createdTimestamp)
                .append(createdOn)
                .append(lastChange)
                .append(barcodes)
                .append(status)
                .append(strokeNumber)
                .append(hierarchyLevel8)
                .append(colourCode)
                .append(outletProduct)
                .append(productCustomTax)
                .append(productDescriptions)
                .append(alcoholPercentage)
                .append(productRestrictions)
                .append(size)
                .append(colourDesc)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "Product{"
                + "productId='" + productId + '\''
                + ", parentProductId='" + parentProductId + '\''
                + ", productType='" + productType + '\''
                + ", merchandiseCat='" + merchandiseCat + '\''
                + ", productCategory='" + productCategory + '\''
                + ", createdTimestamp=" + createdTimestamp
                + ", createdOn=" + createdOn
                + ", lastChange=" + lastChange
                + ", barcodes='" + barcodes.toString() + '\''
                + ", status='" + status + '\''
                + ", strokeNumber='" + strokeNumber + '\''
                + ", hierarchyLevel8='" + hierarchyLevel8 + '\''
                + ", colourCode='" + colourCode + '\''
                + ", colourDesc='" + colourDesc + '\''
                + ", outletProduct='" + outletProduct + '\''
                + ", productCustomTax='" + productCustomTax + '\''
                + ", productDescriptions='" + productDescriptions.toString() + '\''
                + ", alcoholPercentage='" + alcoholPercentage + '\''
                + ", productRestrictions='" + productRestrictions + '\''
                + ", size='" + size + '\''
                + '}';
    }

    public static class Description {

        private TextDescType textDescType;

        private String textDesc;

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
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(textDescType)
                    .append(textDesc)
                    .toHashCode();
        }

        @Override
        public String toString() {
            return "Description{"
                    + "textDescType='" + textDescType + '\''
                    + ", textDesc='" + textDesc + '\''
                    + '}';
        }
    }

    public enum TextDescType {
        TILL("TILL_DESCRIPTION"),
        LONG("LONG_DESCRIPTION");


        private String value;

        private static final Map<String, TextDescType> CONSTANTS = new HashMap<String, TextDescType>();

        static {
            for (TextDescType c : values()) {
                CONSTANTS.put(c.value, c);
            }
        }

        TextDescType(final String value) {
            this.value = value.toUpperCase();
        }

        /**
         * Map the string values of ProductDescription types to the enum.
         *
         * @param value
         * 		string name of the state
         * @return State enum matching the description type
         */
        @JsonCreator
        public static TextDescType fromValue(final String value) {
            final TextDescType constant = CONSTANTS.get(value.toUpperCase());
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

    public enum BarcodeType {
        UPC("UPC"),
        EAN13("EAN13"),
        EAN8("EAN8"),
        SHORTCODE("SHORTCODE");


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

        private String primarySizeIndex;

        private String secondarySizeIndex;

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
    }
}
