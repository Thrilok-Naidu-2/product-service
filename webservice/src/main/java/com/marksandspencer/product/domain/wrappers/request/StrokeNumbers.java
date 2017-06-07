package com.marksandspencer.product.domain.wrappers.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "strokeNumber"
        })
public class StrokeNumbers {
    @JsonProperty("strokeNumber")
    private List<String> strokeNumbers;

    public List<String> getStrokeNumbers() {
        return strokeNumbers;
    }

    public void setStrokeNumbers(final List<String> strokeNumbers) {
        this.strokeNumbers = strokeNumbers;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final StrokeNumbers that = (StrokeNumbers) o;

        return new EqualsBuilder()
                .append(strokeNumbers, that.strokeNumbers)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(strokeNumbers)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "StrokeNumbers{"
                + "strokeNumbers="
                + strokeNumbers
                + '}';
    }
}