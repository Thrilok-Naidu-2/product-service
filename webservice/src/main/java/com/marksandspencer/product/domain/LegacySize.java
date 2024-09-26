package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
public class LegacySize {

    @JsonProperty
    @Schema(description = "This is the primary size range group of the article.  Mapping I0016/ArticleHeader/Article/PrimSizeRange")
    private String primarySizeRange;

    @JsonProperty
    @Schema(description = "This defines the value within the sizeRange. Mapping I0016/ArticleHeader/Article/PrimSizeIndex")
    private Integer primarySizeIndex;

    @JsonProperty
    @Schema(description = "This is the secondary size range group of the article.  Mapping I0016/ArticleHeader/Article/SecSizeRange")
    private String secondarySizeRange;

    @JsonProperty
    @Schema(description = "This defines the value within the secondary sizeRange. Mapping I0016/ArticleHeader/Article/SecSizeIndex")
    private Integer secondarySizeIndex;


    public String getPrimarySizeRange() {
        return primarySizeRange;
    }

    public void setPrimarySizeRange(String primarySizeRange) {
        this.primarySizeRange = primarySizeRange;
    }

    public Integer getPrimarySizeIndex() {
        return primarySizeIndex;
    }

    public void setPrimarySizeIndex(Integer primarySizeIndex) {
        this.primarySizeIndex = primarySizeIndex;
    }

    public String getSecondarySizeRange() {
        return secondarySizeRange;
    }

    public void setSecondarySizeRange(String secondarySizeRange) {
        this.secondarySizeRange = secondarySizeRange;
    }

    public Integer getSecondarySizeIndex() {
        return secondarySizeIndex;
    }

    public void setSecondarySizeIndex(Integer secondarySizeIndex) {
        this.secondarySizeIndex = secondarySizeIndex;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        LegacySize that = (LegacySize) object;

        return new EqualsBuilder()
                .append(primarySizeIndex, that.primarySizeIndex)
                .append(primarySizeRange, that.primarySizeRange)
                .append(secondarySizeRange, that.secondarySizeRange)
                .append(secondarySizeIndex, that.secondarySizeIndex)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(primarySizeRange)
                .append(primarySizeIndex)
                .append(secondarySizeRange)
                .append(secondarySizeIndex)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("primarySizeRange", primarySizeRange)
                .append("primarySizeIndex", primarySizeIndex)
                .append("secondarySizeRange", secondarySizeRange)
                .append("secondarySizeIndex", secondarySizeIndex)
                .toString();
    }
}
