package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.List;

@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
public class ProductRestrictions {

    @JsonProperty
    @Schema(description = "Age from which the product may be sold. If no entry then the product can be sold to all ages")
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<AgeRestriction> ageRestriction;

    public List<AgeRestriction> getAgeRestriction() {
        return ageRestriction;
    }

    public void setAgeRestriction(List<AgeRestriction> ageRestriction) {
        this.ageRestriction = ageRestriction;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        ProductRestrictions that = (ProductRestrictions) object;

        return new EqualsBuilder()
                .append(ageRestriction, that.ageRestriction)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(ageRestriction)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "ProductRestrictions{"
                + " ageRestriction=" + ageRestriction
                + '}';
    }

    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    public static class AgeRestriction {

        @JsonProperty
        @Schema(description = "ISO 2 digit country code. Mapped from I0016/ArticleHeader/Article/Site/Site and M035")
        private String country;

        @JsonProperty
        @Schema(description = "Mapped from I0016/ArticleHeader/Article/Site/AgeRestrictionCode. If value blank then drop this array instance")
        private Integer value;

        public String getCountry() {
            return country;
        }

        public void setCountry(String country) {
            this.country = country;
        }

        public Integer getValue() {
            return value;
        }

        public void setValue(Integer value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }

            if (object == null || getClass() != object.getClass()) {
                return false;
            }

            AgeRestriction that = (AgeRestriction) object;

            return new EqualsBuilder()
                    .append(value, that.value)
                    .append(country, that.country)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(country)
                    .append(value)
                    .toHashCode();
        }

        @Override
        public String toString() {
            return "AgeRestriction{"
                    + "country='" + country + '\''
                    + ", value=" + value
                    + '}';
        }
    }

}
