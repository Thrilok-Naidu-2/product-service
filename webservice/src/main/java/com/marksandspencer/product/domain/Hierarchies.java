package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
public class Hierarchies {

    @JsonProperty
    @Schema(description = "Defines link to product hierarchy node. Mapping I0016/ArticleHeader/Article/HierarchyLevel/HierarchyNode where HierarchyLevel/HierarchyID = MS and HierarchyLevel/HierarchyLevel = 8")
    private String product;

    @JsonProperty
    @Schema(description = "Defines link to merchandising hierarchy node.   Mapping I0016/ArticleHeader/MerchandiseCat")
    private String merchandising;

    public String getProduct() {
        return product;
    }

    public void setProduct(String product) {
        this.product = product;
    }

    public String getMerchandising() {
        return merchandising;
    }

    public void setMerchandising(String merchandising) {
        this.merchandising = merchandising;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        Hierarchies that = (Hierarchies) object;

        return new EqualsBuilder()
                .append(product, that.product)
                .append(merchandising, that.merchandising)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(product)
                .append(merchandising)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("product", product)
                .append("merchandising", merchandising)
                .toString();
    }
}
