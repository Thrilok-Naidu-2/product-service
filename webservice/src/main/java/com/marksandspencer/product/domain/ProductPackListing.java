package com.marksandspencer.product.domain;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "productId",
        "packID",
        "tradeItemFormat",
        "quantityUnits",
        "packVersion",
        "lastUpdatedSource"
        })
@JsonRootName(value = "listing")
public class ProductPackListing {

    @JsonProperty
    private String packID;

    @JsonProperty
    private String productId;

    @JsonProperty
    private ProductPackEnums.TradeItemFormat tradeItemFormat;

    @JsonProperty
    private int quantityUnits;

    @JsonProperty
    private List<ProductPack.PackVersion> packVersion;

    @JsonProperty
    private Instant lastUpdatedSource;

    public ProductPackListing() {
    }

    public ProductPackListing(final ProductPack productPack) {
        this.packID = productPack.getPackID();
        this.productId = productPack.getProductId();
        this.tradeItemFormat = productPack.getTradeItemFormat();
        this.quantityUnits = productPack.getQuantityUnits();
        this.packVersion = productPack.getPackVersion();
        this.lastUpdatedSource = productPack.getLastUpdatedSource();
    }

    public String getPackID() {
        return packID;
    }

    public void setPackID(String packID) {
        this.packID = packID;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public ProductPackEnums.TradeItemFormat getTradeItemFormat() {
        return tradeItemFormat;
    }

    public void setTradeItemFormat(ProductPackEnums.TradeItemFormat tradeItemFormat) {
        this.tradeItemFormat = tradeItemFormat;
    }

    public int getQuantityUnits() {
        return quantityUnits;
    }

    public void setQuantityUnits(int quantityUnits) {
        this.quantityUnits = quantityUnits;
    }

    public List<ProductPack.PackVersion> getPackVersion() {
        return packVersion;
    }

    public void setPackVersion(List<ProductPack.PackVersion> packVersion) {
        this.packVersion = packVersion;
    }

    public Instant getLastUpdatedSource() {
        return lastUpdatedSource;
    }

    public void setLastUpdatedSource(Instant lastUpdatedSource) {
        this.lastUpdatedSource = lastUpdatedSource;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final ProductPackListing productPackListing = (ProductPackListing) o;

        return new EqualsBuilder()
                .append(packID, productPackListing.packID)
                .append(productId, productPackListing.productId)
                .append(tradeItemFormat, productPackListing.tradeItemFormat)
                .append(quantityUnits, productPackListing.quantityUnits)
                .append(packVersion, productPackListing.packVersion)
                .append(lastUpdatedSource, productPackListing.lastUpdatedSource)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(packID)
                .append(productId)
                .append(tradeItemFormat)
                .append(packVersion)
                .append(lastUpdatedSource)
                .toHashCode();

    }

    @Override
    public String toString() {
        return "ProductPackListing{"
                + "packID='" + packID + '\''
                + ", productId='" + productId + '\''
                + ", tradeItemFormat=" + tradeItemFormat
                + ", packVersion=" + packVersion
                + ", lastUpdatedSource=" + lastUpdatedSource
                + '}';

    }
}
