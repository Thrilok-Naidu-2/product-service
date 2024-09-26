package com.marksandspencer.eventgenerator.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class Size {

    @JsonProperty
    private String primarySizeDesc;

    @JsonProperty
    private Integer primarySizePosition;

    @JsonProperty
    private String secondarySizeDesc;

    @JsonProperty
    private Integer secondarySizePosition;

    public Size() {
    }

    public Size(final String primarySizeDesc, final Integer primarySizePosition, final String secondarySizeDesc, final Integer secondarySizePosition) {
        this.primarySizeDesc = primarySizeDesc;
        this.primarySizePosition = primarySizePosition;
        this.secondarySizeDesc = secondarySizeDesc;
        this.secondarySizePosition = secondarySizePosition;
    }

    public String getPrimarySizeDesc() {
        return primarySizeDesc;
    }

    public void setPrimarySizeDesc(final String primarySizeDesc) {
        this.primarySizeDesc = primarySizeDesc;
    }

    public Integer getPrimarySizePosition() {
        return primarySizePosition;
    }

    public void setPrimarySizePosition(final Integer primarySizePosition) {
        this.primarySizePosition = primarySizePosition;
    }

    public String getSecondarySizeDesc() {
        return secondarySizeDesc;
    }

    public void setSecondarySizeDesc(final String secondarySizeDesc) {
        this.secondarySizeDesc = secondarySizeDesc;
    }

    public Integer getSecondarySizePosition() {
        return secondarySizePosition;
    }

    public void setSecondarySizePosition(final Integer secondarySizePosition) {
        this.secondarySizePosition = secondarySizePosition;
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
                .append(primarySizePosition, size.primarySizePosition)
                .append(primarySizeDesc, size.primarySizeDesc)
                .append(secondarySizeDesc, size.secondarySizeDesc)
                .append(secondarySizePosition, size.secondarySizePosition)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(primarySizeDesc)
                .append(primarySizePosition)
                .append(secondarySizeDesc)
                .append(secondarySizePosition)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("primarySizeDesc", primarySizeDesc)
                .append("primarySizePosition", primarySizePosition)
                .append("secondarySizeDesc", secondarySizeDesc)
                .append("secondarySizePosition", secondarySizePosition)
                .toString();
    }
}
