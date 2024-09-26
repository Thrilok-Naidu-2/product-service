package com.marksandspencer.eventgenerator.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.marksandspencer.eventgenerator.domain.enums.ProductEnums;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class ProductLife {

    @JsonProperty
    private ProductEnums.PeriodIndicatorEnum periodIndicator;

    @JsonProperty
    private String totalShelfLife;

    public ProductEnums.PeriodIndicatorEnum getPeriodIndicator() {
        return periodIndicator;
    }

    public void setPeriodIndicator(final ProductEnums.PeriodIndicatorEnum periodIndicator) {
        this.periodIndicator = periodIndicator;
    }

    public String getTotalShelfLife() {
        return totalShelfLife;
    }

    public void setTotalShelfLife(final String totalShelfLife) {
        this.totalShelfLife = totalShelfLife;
    }

    @Override
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        final ProductLife that = (ProductLife) object;

        return new EqualsBuilder()
                .append(periodIndicator, that.periodIndicator)
                .append(totalShelfLife, that.totalShelfLife)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(periodIndicator)
                .append(totalShelfLife)
                .toHashCode();
    }


    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("periodIndicator", periodIndicator)
                .append("totalShelfLife", totalShelfLife)
                .toString();
    }
}


