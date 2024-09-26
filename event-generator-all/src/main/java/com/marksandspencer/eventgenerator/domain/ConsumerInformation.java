package com.marksandspencer.eventgenerator.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class ConsumerInformation {

    @JsonProperty
    private Double alcoholPercentage;

    @JsonProperty
    private Double numberOfServings;

    public Double getAlcoholPercentage() {
        return alcoholPercentage;
    }

    public void setAlcoholPercentage(final Double alcoholPercentage) {
        this.alcoholPercentage = alcoholPercentage;
    }

    public Double getNumberOfServings() {
        return numberOfServings;
    }

    public void setNumberOfServings(Double numberOfServings) {
        this.numberOfServings = numberOfServings;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("alcoholPercentage", alcoholPercentage)
                .append("numberOfServings", numberOfServings)
                .toString();
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        ConsumerInformation that = (ConsumerInformation) object;

        return new EqualsBuilder()
                .append(alcoholPercentage, that.alcoholPercentage)
                .append(numberOfServings, that.numberOfServings)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(alcoholPercentage)
                .append(numberOfServings)
                .toHashCode();
    }
}

