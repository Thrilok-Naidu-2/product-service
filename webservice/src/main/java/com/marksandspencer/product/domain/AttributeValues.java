package com.marksandspencer.product.domain;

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
        "attributeValues"
        })
@XmlType(propOrder = {
        "attributeValues"
        })
@XmlRootElement(name = "service")
public class AttributeValues {

    @JsonProperty("attributeValues")
    private List<String> attributeValues;

    public List<String> getAttributeValues() {
        return attributeValues;
    }

    public void setAttributeValues(final List<String> attributeValues) {
        this.attributeValues = attributeValues;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final AttributeValues that = (AttributeValues) o;

        return new EqualsBuilder()
                .append(attributeValues, that.attributeValues)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(attributeValues)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "AttributeValues{"
                + "attributeValues="
                + attributeValues
                + '}';
    }
}