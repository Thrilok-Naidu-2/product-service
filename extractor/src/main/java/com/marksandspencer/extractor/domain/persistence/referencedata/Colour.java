package com.marksandspencer.extractor.domain.persistence.referencedata;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.List;

public class Colour {

    @JsonProperty
    private String code;

    @JsonProperty
    private List<ColourDescription> descriptions;

    public Colour() {
    }

    public Colour(final String code, final List<ColourDescription> descriptions) {
        this.code = code;
        this.descriptions = descriptions;
    }

    public String getCode() {
        return code;
    }

    public void setCode(final String code) {
        this.code = code;
    }

    public List<ColourDescription> getDescriptions() {
        return descriptions;
    }

    public void setDescriptions(final List<ColourDescription> descriptions) {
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

        final Colour colour = (Colour) object;

        return new EqualsBuilder()
                .append(code, colour.code)
                .append(descriptions, colour.descriptions)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(code)
                .append(descriptions)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("code", code)
                .append("descriptions", descriptions)
                .toString();
    }
}
