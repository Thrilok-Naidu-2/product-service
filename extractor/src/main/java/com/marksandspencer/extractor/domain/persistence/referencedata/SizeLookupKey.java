package com.marksandspencer.extractor.domain.persistence.referencedata;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

public final class SizeLookupKey {

    @JsonProperty
    private String rangeCode;

    @JsonProperty
    private String sizeIndex;

    public SizeLookupKey() {
    }

    public SizeLookupKey(final String rangeCode, final String sizeIndex) {
        this.rangeCode = rangeCode;
        this.sizeIndex = sizeIndex;
    }

    public String getRangeCode() {
        return rangeCode;
    }

    public void setRangeCode(final String rangeCode) {
        this.rangeCode = rangeCode;
    }

    public String getSizeIndex() {
        return sizeIndex;
    }

    public void setSizeIndex(final String sizeIndex) {
        this.sizeIndex = sizeIndex;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        SizeLookupKey sizeLookupKey = (SizeLookupKey) object;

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

    /*Do not modify the toString() format for this class.
    * This format is expected while deserializing*/
    @Override
    public String toString() {
        return "{"
                + "\"rangeCode\":\"" + rangeCode + '\"'
                + ", \"sizeIndex\":\"" + sizeIndex + '\"'
                + '}';
    }
}
