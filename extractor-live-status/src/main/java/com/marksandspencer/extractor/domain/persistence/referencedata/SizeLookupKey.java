package com.marksandspencer.extractor.domain.persistence.referencedata;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

public final class SizeLookupKey {

    private final String rangeCode;

    private final String sizeIndex;

    public SizeLookupKey(final String rangeCode, final String sizeIndex) {
        this.rangeCode = rangeCode;
        this.sizeIndex = sizeIndex;
    }

    public String getRangeCode() {
        return rangeCode;
    }

    public String getSizeIndex() {
        return sizeIndex;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        SizeLookupKey sizeLookupKey = (SizeLookupKey) o;

        return new EqualsBuilder()
                .append(rangeCode, sizeLookupKey.rangeCode)
                .append(sizeIndex, sizeLookupKey.sizeIndex)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(rangeCode)
                .append(sizeIndex)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("rangeCode", rangeCode)
                .append("sizeIndex", sizeIndex)
                .toString();
    }
}
