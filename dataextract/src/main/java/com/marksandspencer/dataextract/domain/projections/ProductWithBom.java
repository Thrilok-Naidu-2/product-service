package com.marksandspencer.dataextract.domain.projections;

import com.marksandspencer.dataextract.domain.BillOfMaterial;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.List;

public class ProductWithBom {

    private String productId;

    private List<BillOfMaterial> boms;

    public List<BillOfMaterial> getBoms() {
        return boms;
    }

    public String getProductId() {
        return productId;
    }


    public ProductWithBom() {
    }

    public ProductWithBom(final String productId, final List<BillOfMaterial> boms) {
        this.productId = productId;
        this.boms = boms;
    }

    @Override
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        final ProductWithBom that = (ProductWithBom) object;

        return new EqualsBuilder()
                .append(productId, that.productId)
                .append(boms, that.boms)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(productId)
                .append(boms)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("productId", productId)
                .append("boms", boms)
                .toString();
    }
}
