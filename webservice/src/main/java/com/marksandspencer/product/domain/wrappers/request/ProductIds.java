package com.marksandspencer.product.domain.wrappers.request;



import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "productId"
        })
@XmlType(propOrder = {
        "productId"
        })
@XmlRootElement(name = "products")
public class ProductIds implements SearchableValues {
    private final String SEARCH_ATTRIBUTE = "productId";

    @JsonProperty("productId")
    private List<String> productId;

    public List<String> getProductId() {
        return productId;
    }

    public void setProductId(final List<String> productId) {
        this.productId = productId;
    }

    public String getSearchAttribute() {
        return SEARCH_ATTRIBUTE;
    }

    public List<String> getSearchValues() {
        return getProductId();
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final ProductIds that = (ProductIds) o;

        return new EqualsBuilder()
                .append(productId, that.productId)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(productId)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "ProductIds{"
                + "productId="
                + productId
                + '}';
    }
}