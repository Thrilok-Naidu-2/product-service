package com.marksandspencer.product.domain;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.List;

@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
public class Supplier {

    @JsonProperty
    @Schema(description = "Supplier organisation of the Product. Mapping  I0016/ArticleHeader/Article/Vendor/VendorNo for the related generic (if this is a variant), and the variant ones")
    private String supplierID;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<Factory> factories;

    public String getSupplierID() {
        return supplierID;
    }

    public void setSupplierID(final String supplierID) {
        this.supplierID = supplierID;
    }

    public List<Factory> getFactories() {
        return factories;
    }

    public void setFactories(final List<Factory> factories) {
        this.factories = factories;
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(supplierID)
                .append(factories)
                .toHashCode();
    }

    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Supplier)) {
            return false;
        }

        final Supplier that = (Supplier) obj;

        return new EqualsBuilder()
                .append(supplierID, that.supplierID)
                .append(factories, that.factories)
                .isEquals();
    }

    @Override
    public String toString() {
        return "Supplier{"
                + "supplierID='" + supplierID + '\''
                + ", factories='" + factories + '\''
                + '}';
    }

    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    public static class Factory {

        @JsonProperty
        @Schema(description = "Used in the supplier has multiple factories that could deliver the product. Mapping  I0016/ArticleHeader/Article/Vendor/Factory, if no factory field present under vendor segment use I0016/ArticleHeader/Article/Vendor/VendorNo")
        private String factoryID;

        @JsonProperty
        @Schema(description = "Defines the primary supplier and factory. Mapping  I0016/ArticleHeader/Article/Vendor/RegVendorFlag. True if value is 'X' or'x' else false")
        private Boolean primaryFactory;

        public String getFactoryID() {
            return factoryID;
        }

        public void setFactoryID(final String factoryID) {
            this.factoryID = factoryID;
        }

        public Boolean isPrimaryFactory() {
            return primaryFactory;
        }

        public void setPrimaryFactory(final Boolean primaryFactory) {
            this.primaryFactory = primaryFactory;
        }

        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            }

            if (!(obj instanceof Factory)) {
                return false;
            }

            final Factory that = (Factory) obj;

            return new EqualsBuilder()
                    .append(factoryID, that.factoryID)
                    .append(primaryFactory, that.primaryFactory)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(factoryID)
                    .append(primaryFactory)
                    .toHashCode();
        }


        @Override
        public String toString() {
            return "Factory{"
                    + "factoryID='" + factoryID + '\''
                    + ", primaryFactory=" + primaryFactory
                    + '}';
        }
    }


}
