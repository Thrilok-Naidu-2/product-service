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
        "strokeNumber"
        })
@XmlType(propOrder = {
        "strokeNumber"
        })
@XmlRootElement(name = "products")
public class StrokeNumbers implements SearchableValues {
    private final String searchAttribute = "strokeNumber";

    @JsonProperty("strokeNumber")
    private List<String> strokeNumber;

    private List<String> searchValues;

    public List<String> getStrokeNumber() {
        return strokeNumber;
    }

    public void setStrokeNumber(final List<String> strokeNumber) {
        this.strokeNumber = strokeNumber;
    }

    public String getSearchAttribute() {
        return searchAttribute;
    }

    public List<String> getSearchValues() {
        return getStrokeNumber();
    }

    public void setSearchValues(List<String> searchValues) {
        this.searchValues = searchValues;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final StrokeNumbers that = (StrokeNumbers) o;

        return new EqualsBuilder()
                .append(strokeNumber, that.strokeNumber)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(strokeNumber)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "StrokeNumbers{"
                + "strokeNumber="
                + strokeNumber
                + '}';
    }
}