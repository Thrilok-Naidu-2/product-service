package com.marksandspencer.extractor.domain.persistence.referencedata;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Document(collection = "ProductColour")
public class ColourGroup implements ProductReferenceData {

    @Id
    private String groupId;

    private String groupCode;

    private List<ColourGroupDescription> groupDescriptions;

    private List<Colour> colours;

    @LastModifiedDate
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant lastUpdated;

    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant lastUpdatedSource;

    private String messageId;

    public ColourGroup() {
    }

    public ColourGroup(final String groupId, final String groupCode, final List<ColourGroupDescription> groupDescriptions, final List<Colour> colours) {
        this(groupId, groupCode, groupDescriptions, colours, null, null);
    }

    public ColourGroup(final String groupId, final String groupCode, final List<ColourGroupDescription> groupDescriptions, final List<Colour> colours, final Instant lastUpdatedSource, final String messageId) {
        this.groupId = groupId;
        this.groupCode = groupCode;
        this.groupDescriptions = groupDescriptions;
        this.colours = colours;
        this.lastUpdatedSource = lastUpdatedSource;
        this.messageId = messageId;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(final String groupId) {
        this.groupId = groupId;
    }

    public String getGroupCode() {
        return groupCode;
    }

    public void setGroupCode(final String groupCode) {
        this.groupCode = groupCode;
    }

    public List<ColourGroupDescription> getGroupDescriptions() {
        return groupDescriptions;
    }

    public void setGroupDescriptions(final List<ColourGroupDescription> groupDescriptions) {
        this.groupDescriptions = groupDescriptions;
    }

    public List<Colour> getColours() {
        return colours;
    }

    public void setColours(final List<Colour> colours) {
        this.colours = colours;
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

        final ColourGroup that = (ColourGroup) object;

        return new EqualsBuilder()
                .append(groupId, that.groupId)
                .append(groupCode, that.groupCode)
                .append(groupDescriptions, that.groupDescriptions)
                .append(colours, that.colours)
                .append(lastUpdatedSource, that.lastUpdatedSource)
                .append(messageId, that.messageId)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(groupId)
                .append(groupCode)
                .append(groupDescriptions)
                .append(colours)
                .append(lastUpdatedSource)
                .append(messageId)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("groupId", groupId)
                .append("groupCode", groupCode)
                .append("groupDescriptions", groupDescriptions)
                .append("colours", colours)
                .append("lastUpdated", lastUpdated)
                .append("lastUpdatedSource", lastUpdatedSource)
                .append("messageId", messageId)
                .toString();
    }
}
