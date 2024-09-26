package com.marksandspencer.extractor.domain.persistence.referencedata;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.List;

public class Size {

    private String index;

    private String position;

    private List<SizeDescription> descriptions;

    public Size() {
    }

    public Size(final String index, final String position, final List<SizeDescription> descriptions) {
        this.index = index;
        this.position = position;
        this.descriptions = descriptions;
    }

    public String getIndex() {
        return index;
    }

    public void setIndex(final String index) {
        this.index = index;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(final String position) {
        this.position = position;
    }

    public List<SizeDescription> getDescriptions() {
        return descriptions;
    }

    public void setDescriptions(final List<SizeDescription> descriptions) {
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

        final Size size = (Size) object;

        return new EqualsBuilder()
                .append(index, size.index)
                .append(position, size.position)
                .append(descriptions, size.descriptions)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(index)
                .append(position)
                .append(descriptions)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("index", index)
                .append("position", position)
                .append("descriptions", descriptions)
                .toString();
    }
}
