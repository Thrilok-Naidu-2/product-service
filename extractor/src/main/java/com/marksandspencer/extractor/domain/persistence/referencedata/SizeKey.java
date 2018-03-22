package com.marksandspencer.extractor.domain.persistence.referencedata;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

public class SizeKey {

    private String rangeCode;

    private String sizeDescId;

    public SizeKey(final String rangeCode, final String sizeDescId) {
        this.rangeCode = rangeCode;
        this.sizeDescId = sizeDescId;
    }

    public String getRangeCode() {
        return rangeCode;
    }

    public void setRangeCode(String rangeCode) {
        this.rangeCode = rangeCode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        SizeKey sizeKey = (SizeKey) o;

        return new EqualsBuilder()
                .append(rangeCode, sizeKey.rangeCode)
                .append(sizeDescId, sizeKey.sizeDescId)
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
