package com.marksandspencer.extractor.domain.persistence.referencedata;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.List;

public class SizeRange {

    private String rangeId;

    private  String rangeCode;

    private List<Size> sizes;

    public SizeRange() {
    }

    public SizeRange(final String rangeId, final String rangeCode, final List<Size> sizes) {
        this.rangeId = rangeId;
        this.rangeCode = rangeCode;
        this.sizes = sizes;
    }

    public String getRangeId() {
        return rangeId;
    }

    public void setRangeId(final String rangeId) {
        this.rangeId = rangeId;
    }

    public String getRangeCode() {
        return rangeCode;
    }

    public void setRangeCode(final String rangeCode) {
        this.rangeCode = rangeCode;
    }

    public List<Size> getSizes() {
        return sizes;
    }

    public void setSizes(final List<Size> sizes) {
        this.sizes = sizes;
    }

    @Override
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        final SizeRange sizeRange = (SizeRange) object;

        return new EqualsBuilder()
                .append(rangeId, sizeRange.rangeId)
                .append(rangeCode, sizeRange.rangeCode)
                .append(sizes, sizeRange.sizes)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(rangeId)
                .append(rangeCode)
                .append(sizes)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("rangeId", rangeId)
                .append("rangeCode", rangeCode)
                .append("sizes", sizes)
                .toString();
    }
}
