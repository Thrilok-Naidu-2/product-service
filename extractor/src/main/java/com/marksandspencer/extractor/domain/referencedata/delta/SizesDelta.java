package com.marksandspencer.extractor.domain.referencedata.delta;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeLookupKey;
import com.marksandspencer.extractor.utils.SizeLookupKeyDeserializer;
import com.marksandspencer.extractor.utils.SizeLookupKeySerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.Map;

public class SizesDelta implements ReferenceDataDelta {

    @JsonProperty
    @JsonSerialize(keyUsing = SizeLookupKeySerializer.class)
    @JsonDeserialize(keyUsing = SizeLookupKeyDeserializer.class)
    private Map<SizeLookupKey, Size> sizesAdded;

    @JsonProperty
    @JsonSerialize(keyUsing = SizeLookupKeySerializer.class)
    @JsonDeserialize(keyUsing = SizeLookupKeyDeserializer.class)
    private Map<SizeLookupKey, Size> sizesRemoved;

    @JsonProperty
    @JsonSerialize(keyUsing = SizeLookupKeySerializer.class)
    @JsonDeserialize(keyUsing = SizeLookupKeyDeserializer.class)
    private Map<SizeLookupKey, Size> sizesChanged;

    public SizesDelta() {
    }

    public SizesDelta(final Map<SizeLookupKey, Size> sizesAdded, final Map<SizeLookupKey, Size> sizesRemoved, final Map<SizeLookupKey, Size> sizesChanged) {
        this.sizesAdded = sizesAdded;
        this.sizesRemoved = sizesRemoved;
        this.sizesChanged = sizesChanged;
    }

    public Map<SizeLookupKey, Size> getSizesAdded() {
        return sizesAdded;
    }

    public void setSizesAdded(final Map<SizeLookupKey, Size> sizesAdded) {
        this.sizesAdded = sizesAdded;
    }

    public Map<SizeLookupKey, Size> getSizesRemoved() {
        return sizesRemoved;
    }

    public void setSizesRemoved(final Map<SizeLookupKey, Size> sizesRemoved) {
        this.sizesRemoved = sizesRemoved;
    }

    public Map<SizeLookupKey, Size> getSizesChanged() {
        return sizesChanged;
    }

    public void setSizesChanged(final Map<SizeLookupKey, Size> sizesChanged) {
        this.sizesChanged = sizesChanged;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("sizesAdded", sizesAdded)
                .append("sizesRemoved", sizesRemoved)
                .append("sizesChanged", sizesChanged)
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

        final SizesDelta that = (SizesDelta) object;

        return new EqualsBuilder()
                .append(sizesAdded, that.sizesAdded)
                .append(sizesRemoved, that.sizesRemoved)
                .append(sizesChanged, that.sizesChanged)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(sizesAdded)
                .append(sizesRemoved)
                .append(sizesChanged)
                .toHashCode();
    }
}
