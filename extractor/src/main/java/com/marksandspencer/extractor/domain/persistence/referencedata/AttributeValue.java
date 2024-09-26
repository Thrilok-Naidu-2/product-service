package com.marksandspencer.extractor.domain.persistence.referencedata;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.List;

public class AttributeValue {

    private String id;

    private List<AttributeValueDescription> descriptions;

    public AttributeValue() {
    }

    public AttributeValue(final String id, final List<AttributeValueDescription> descriptions) {
        this.id = id;
        this.descriptions = descriptions;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public List<AttributeValueDescription> getDescriptions() {
        return descriptions;
    }

    public void setDescriptions(List<AttributeValueDescription> descriptions) {
        this.descriptions = descriptions;
    }

    @Override
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        final AttributeValue that = (AttributeValue) object;

        return new EqualsBuilder()
                .append(id, that.id)
                .append(descriptions, that.descriptions)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(id)
                .append(descriptions)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("id", id)
                .append("descriptions", descriptions)
                .toString();
    }
}
