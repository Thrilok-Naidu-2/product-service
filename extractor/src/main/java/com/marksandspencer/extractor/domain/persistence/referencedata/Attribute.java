package com.marksandspencer.extractor.domain.persistence.referencedata;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.List;

public class Attribute {

    private String id;

    private String code;

    private List<AttributeDescription> descriptions;

    private List<AttributeValue> values;

    public Attribute() {
    }

    public Attribute(final String id, final String code, final List<AttributeDescription> descriptions, final List<AttributeValue> values) {
        this.id = id;
        this.code = code;
        this.descriptions = descriptions;
        this.values = values;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public List<AttributeDescription> getDescriptions() {
        return descriptions;
    }

    public void setDescriptions(List<AttributeDescription> descriptions) {
        this.descriptions = descriptions;
    }

    public List<AttributeValue> getValues() {
        return values;
    }

    public void setValues(List<AttributeValue> values) {
        this.values = values;
    }

    @Override
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        final Attribute that = (Attribute) object;

        return new EqualsBuilder()
                .append(id, that.id)
                .append(code, that.code)
                .append(descriptions, that.descriptions)
                .append(values, that.values)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(id)
                .append(code)
                .append(descriptions)
                .append(values)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("id", id)
                .append("code", code)
                .append("descriptions", descriptions)
                .append("values", values)
                .toString();
    }
}
