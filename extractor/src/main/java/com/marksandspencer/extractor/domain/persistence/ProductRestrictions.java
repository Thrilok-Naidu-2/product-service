package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.List;

/**
 * Class for the ProductRestrictions object which is a new view that holds attributes for restrictions.
 */
public class ProductRestrictions {

    @JsonProperty
    @XStreamAlias("AlcoholIndicator")
    private Boolean alcoholIndicator;

    private List<AgeRestriction> ageRestriction;


    public Boolean getAlcoholIndicator() {
        return alcoholIndicator;
    }

    public void setAlcoholIndicator(final Boolean alcoholIndicator) {
        this.alcoholIndicator = alcoholIndicator;
    }

    public List<AgeRestriction> getAgeRestriction() {
        return ageRestriction;
    }

    public void setAgeRestriction(List<AgeRestriction> ageRestriction) {
        this.ageRestriction = ageRestriction;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        ProductRestrictions that = (ProductRestrictions) o;

        return new EqualsBuilder()
                .append(alcoholIndicator, that.alcoholIndicator)
                .append(ageRestriction, that.ageRestriction)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(alcoholIndicator)
                .append(ageRestriction)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "ProductRestrictions{"
                + "alcoholIndicator=" + alcoholIndicator
                + ", ageRestriction=" + ageRestriction
                + '}';
    }

    public static class AgeRestriction {

        private String country;

        private int value;

        public String getCountry() {
            return country;
        }

        public void setCountry(String country) {
            this.country = country;
        }

        public int getValue() {
            return value;
        }

        public void setValue(int value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;

            if (o == null || getClass() != o.getClass()) return false;

            AgeRestriction that = (AgeRestriction) o;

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
