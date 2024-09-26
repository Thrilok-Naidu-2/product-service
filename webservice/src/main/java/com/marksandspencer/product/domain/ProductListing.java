package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.time.Instant;
import java.util.List;

/**
 * This class creates the product summary objects to go into the products list.
 */
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
@JsonPropertyOrder({
        "productId",
        "productDescriptions",
        "productType",
        "lastUpdatedSource",
        "barcodes",
        "strokeNumber",
        "colourCode",
        "priceBandCategoryDesc",
        "assortmentListType",
        "status"
        })
@JsonRootName(value = "listing")
public class ProductListing {

    @JsonProperty
    @Schema(description = "Unique identifier of the physical product in the units that stock is accounted for and demand calculated. In MnS a product ID can only have have one TradeItemFormat (i.e. EA, KG, L) Mapping I0016/ArticleHeader/Article/ArticleNo")
    private String productId;

    @JsonProperty
    @Schema(description = "Price Band Category Description is the Price Band / Allocation to which the article belongs to - Good, Better , Best. Mapped from I016/ArticleHeader/Article/PriceBandCatDesc")
    private String priceBandCategoryDesc;

    @JsonProperty
    @Schema(description = "Defines the description in terms of description types and language. LONG description is from segment I0016/ArticleHeader/Article/ArticleDescription; TILL is from I0016/ArticleHeader/Article/UoM/UoMArtText where TextT ID = 02")
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<ProductDescription> productDescriptions;

    @JsonProperty
    @Schema(description = "This defines whether the article is perishable etc. Mapping I0016/ArticleHeader/ArticleType and code to description mapping")
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private ProductEnums.ProductType productType;

    @JsonProperty
    @Schema(description = "Mapping I0016/Header/CreatedTimestamp. Date & time in UTC time zone and in ISO 8601 format. Example: 2017-08-31T10:11:12.345Z")
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private Instant lastUpdatedSource;

    @JsonProperty
    @Schema(description = "Defines the legacy barcode(to be removed). Please refer to version/barcodes. The length of the barcode is determined by the barcode category. Mapping is from I0016/ArticleHeader/Article/UoM/EAN/IntlArticleNo where UoM is the baseUoM.")
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    // TODO: change this to version/barcodes
    private Product.Barcodes barcodes;

    @JsonProperty
    @Schema(description = "A stroke number groups a set of generic products, without considering the colour of the generic product. Mapping I0016/ArticleHeader/Article/Stroke")
    private String strokeNumber;

    @JsonProperty
    @Schema(description = "Colour code ID. Mapping I0016/ArticleHeader/Article/ColourCode")
    private String colourCode;


    public ProductListing() {
    }

    public ProductListing(final Product product) {
        this.productId = product.getProductId();
        this.productDescriptions = product.getProductDescriptions();
        this.productType = product.getProductType();
        this.lastUpdatedSource = product.getLastUpdatedSource();
        this.barcodes = product.getBarcodes();
        this.strokeNumber = product.getStrokeNumber();
        this.colourCode = product.getColourCode();
        this.priceBandCategoryDesc = product.getPriceBandCategoryDesc();
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(final String productId) {
        this.productId = productId;
    }

    public List<ProductDescription> getProductDescriptions() {
        return productDescriptions;
    }

    public void setProductDescriptions(final List<ProductDescription> productDescriptions) {
        this.productDescriptions = productDescriptions;
    }

    public ProductEnums.ProductType getProductType() {
        return productType;
    }

    public void setProductType(final ProductEnums.ProductType productType) {
        this.productType = productType;
    }

    public Instant getLastUpdatedSource() {
        return lastUpdatedSource;
    }

    public void setLastUpdatedSource(Instant lastUpdatedSource) {
        this.lastUpdatedSource = lastUpdatedSource;
    }

    public Product.Barcodes getBarcodes() {
        return barcodes;
    }

    public void setBarcodes(final Product.Barcodes barcodes) {
        this.barcodes = barcodes;
    }

    public String getStrokeNumber() {
        return strokeNumber;
    }

    public void setStrokeNumber(final String strokeNumber) {
        this.strokeNumber = strokeNumber;
    }

    public String getColourCode() {
        return colourCode;
    }

    public void setColourCode(final String colourCode) {
        this.colourCode = colourCode;
    }

    public String getPriceBandCategoryDesc() {
        return priceBandCategoryDesc;
    }

    public void setPriceBandCategoryDesc(final String priceBandCategoryDesc) {
        this.priceBandCategoryDesc = priceBandCategoryDesc;
    }

    @Override
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        final ProductListing that = (ProductListing) object;

        return new EqualsBuilder()
                .append(productId, that.productId)
                .append(productDescriptions, that.productDescriptions)
                .append(productType, that.productType)
                .append(lastUpdatedSource, that.lastUpdatedSource)
                .append(barcodes, that.barcodes)
                .append(strokeNumber, that.strokeNumber)
                .append(colourCode, that.colourCode)
                .append(priceBandCategoryDesc, that.priceBandCategoryDesc)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(productId)
                .append(productDescriptions)
                .append(productType)
                .append(lastUpdatedSource)
                .append(barcodes)
                .append(strokeNumber)
                .append(colourCode)
                .append(priceBandCategoryDesc)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "ProductListing{"
                + "productId='" + productId + '\''
                + ", productDescriptions='" + productDescriptions + '\''
                + ", productType='" + productType + '\''
                + ", lastUpdatedSource='" + lastUpdatedSource + '\''
                + ", barcodes='" + barcodes + '\''
                + ", strokeNumber='" + strokeNumber + '\''
                + ", colourCode='" + colourCode + '\''
                + ", priceBandCategoryDesc='" + priceBandCategoryDesc + '\''
                + '}';
    }
}
