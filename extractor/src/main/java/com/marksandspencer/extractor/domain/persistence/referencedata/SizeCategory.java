package com.marksandspencer.extractor.domain.persistence.referencedata;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.Instant;
import java.util.List;

public class SizeCategory implements ProductReferenceData {

    private String categoryId;

    @Id
    private String categoryName;

    private List<SizeCategoryDescription> categoryDescriptions;

    private List<SizeRange> ranges;

    @LastModifiedDate
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant lastUpdated;

    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant lastUpdatedSource;

    private String messageId;

    public SizeCategory() {
    }

    public SizeCategory(final String categoryId, final String categoryName, final List<SizeCategoryDescription> categoryDescriptions, final List<SizeRange> ranges) {
        this(categoryId, categoryName, categoryDescriptions, ranges, null, null);
    }

    public SizeCategory(final String categoryId, final String categoryName, final List<SizeCategoryDescription> categoryDescriptions, final List<SizeRange> ranges, final Instant lastUpdatedSource, final String messageId) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.categoryDescriptions = categoryDescriptions;
        this.ranges = ranges;
        this.lastUpdatedSource = lastUpdatedSource;
        this.messageId = messageId;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(final String categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(final String categoryName) {
        this.categoryName = categoryName;
    }

    public List<SizeCategoryDescription> getCategoryDescriptions() {
        return categoryDescriptions;
    }

    public void setCategoryDescriptions(final List<SizeCategoryDescription> categoryDescriptions) {
        this.categoryDescriptions = categoryDescriptions;
    }

    public List<SizeRange> getRanges() {
        return ranges;
    }

    public void setRanges(final List<SizeRange> ranges) {
        this.ranges = ranges;
    }

    @Override
    public Instant getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(final Instant lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    @Override
    public Instant getLastUpdatedSource() {
        return lastUpdatedSource;
    }

    public void setLastUpdatedSource(final Instant lastUpdatedSource) {
        this.lastUpdatedSource = lastUpdatedSource;
    }

    @Override
    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(final String messageId) {
        this.messageId = messageId;
    }


    @Override
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        final SizeCategory that = (SizeCategory) object;

        return new EqualsBuilder()
                .append(categoryId, that.categoryId)
                .append(categoryName, that.categoryName)
                .append(categoryDescriptions, that.categoryDescriptions)
                .append(ranges, that.ranges)
                .append(lastUpdatedSource, that.lastUpdatedSource)
                .append(messageId, that.messageId)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(categoryId)
                .append(categoryName)
                .append(categoryDescriptions)
                .append(ranges)
                .append(lastUpdatedSource)
                .append(messageId)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("categoryId", categoryId)
                .append("categoryName", categoryName)
                .append("categoryDescriptions", categoryDescriptions)
                .append("ranges", ranges)
                .append("lastUpdated", lastUpdated)
                .append("lastUpdatedSource", lastUpdatedSource)
                .append("messageId", messageId)
                .toString();
    }
}
