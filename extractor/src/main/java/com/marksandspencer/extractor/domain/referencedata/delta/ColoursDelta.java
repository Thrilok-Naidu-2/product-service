package com.marksandspencer.extractor.domain.referencedata.delta;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.marksandspencer.extractor.domain.persistence.referencedata.Colour;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.Map;

public class ColoursDelta implements ReferenceDataDelta {

    @JsonProperty
    private Map<String, Colour> coloursAdded;

    @JsonProperty
    private Map<String, Colour> coloursRemoved;

    @JsonProperty
    private Map<String, Colour> coloursChanged;

    public ColoursDelta() {
    }

    public ColoursDelta(final Map<String, Colour> coloursAdded, final Map<String, Colour> coloursRemoved, final Map<String, Colour> coloursChanged) {
        this.coloursAdded = coloursAdded;
        this.coloursRemoved = coloursRemoved;
        this.coloursChanged = coloursChanged;
    }

    public Map<String, Colour> getColoursAdded() {
        return coloursAdded;
    }

    public void setColoursAdded(final Map<String, Colour> coloursAdded) {
        this.coloursAdded = coloursAdded;
    }

    public Map<String, Colour> getColoursRemoved() {
        return coloursRemoved;
    }

    public void setColoursRemoved(final Map<String, Colour> coloursRemoved) {
        this.coloursRemoved = coloursRemoved;
    }

    public Map<String, Colour> getColoursChanged() {
        return coloursChanged;
    }

    public void setColoursChanged(final Map<String, Colour> coloursChanged) {
        this.coloursChanged = coloursChanged;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("coloursAdded", coloursAdded)
                .append("coloursRemoved", coloursRemoved)
                .append("coloursChanged", coloursChanged)
                .toString();
    }

    @Override
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        final ColoursDelta that = (ColoursDelta) object;

        return new EqualsBuilder()
                .append(coloursAdded, that.coloursAdded)
                .append(coloursRemoved, that.coloursRemoved)
                .append(coloursChanged, that.coloursChanged)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(coloursAdded)
                .append(coloursRemoved)
                .append(coloursChanged)
                .toHashCode();
    }
}
