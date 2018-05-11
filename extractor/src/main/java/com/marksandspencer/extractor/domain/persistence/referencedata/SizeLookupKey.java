package com.marksandspencer.extractor.domain.persistence.referencedata;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

public final class SizeLookupKey {

    private final String rangeCode;

    private final String sizeDescId;

    public SizeLookupKey(final String rangeCode, final String sizeDescId) {
        this.rangeCode = rangeCode;
        this.sizeDescId = sizeDescId;
    }

    public String getRangeCode() {
        return rangeCode;
    }

    public String getSizeDescId() {
        return sizeDescId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        SizeLookupKey sizeLookupKey = (SizeLookupKey) o;

        return new EqualsBuilder()
                .append(rangeCode, sizeLookupKey.rangeCode)
                .append(sizeDescId, sizeLookupKey.sizeDescId)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(rangeCode)
                .append(sizeDescId)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("rangeCode", rangeCode)
                .append("sizeDescId", sizeDescId)
                .toString();
    }
}
