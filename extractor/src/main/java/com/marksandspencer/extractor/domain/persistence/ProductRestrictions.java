package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

/**
 * Class for the ProductRestrictions object which is a new view that holds attributes for restrictions.
 */
public class ProductRestrictions {

    @JsonProperty
    @XStreamAlias("AlcoholIndicator")
    private Boolean alcoholIndicator;

//    @JsonProperty
//    @XStreamAlias("MinimumAgeRestriction")
//    private String minimumAgeRestriction;

    public Boolean getAlcoholIndicator() {
        return alcoholIndicator;
    }

    public void setAlcoholIndicator(final Boolean alcoholIndicator) {
        this.alcoholIndicator = alcoholIndicator;
    }

//    public String getMinimumAgeRestriction() {
//        return minimumAgeRestriction;
//    }
//
//    public void setMinimumAgeRestriction(final String minimumAgeRestriction) {
//        this.minimumAgeRestriction = minimumAgeRestriction;
//    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final ProductRestrictions productRestrictions = (ProductRestrictions) o;

        return new EqualsBuilder()
                .append(alcoholIndicator, productRestrictions.alcoholIndicator)
                //.append(minimumAgeRestriction, productRestrictions.minimumAgeRestriction)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(alcoholIndicator)
                //.append(minimumAgeRestriction)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "ProductRestrictions{"
                + "alcoholIndicator='" + alcoholIndicator + '\''
                //+ "minimumAgeRestriction='" + minimumAgeRestriction + '\''
                + '}';
    }

}
