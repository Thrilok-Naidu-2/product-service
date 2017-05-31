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
        "strokeId"
        })
@XmlType(propOrder = {
        "strokeId"
        })
@XmlRootElement(name = "products")
public class StrokeIds {
    @JsonProperty("strokeId")
    private List<String> strokeId;

    public List<String> getStrokeId() {
        return strokeId;
    }

    public void setStrokeId(final List<String> strokeId) {
        this.strokeId = strokeId;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final StrokeIds that = (StrokeIds) o;

        return new EqualsBuilder()
                .append(strokeId, that.strokeId)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(strokeId)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "StrokeIds{"
                + "strokeId="
                + strokeId
                + '}';
    }
}