package com.marksandspencer.extractor.domain.persistence.referencedata;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Document(collection = "ProductColourGroup")
public class ColourGroup {

	@Id
	private String groupId;

	private String groupCode;

	private List<ColourGroupDescription> groupDescriptions;

	private List<Colour> productColours;

	@LastModifiedDate
	private Instant lastUpdated;

	private Instant lastUpdatedSource;

	private String messageId;

	public ColourGroup() {
	}

	public ColourGroup(final String groupId, final String groupCode, final List<ColourGroupDescription> groupDescriptions, final List<Colour> productColours) {
		this.groupId = groupId;
		this.groupCode = groupCode;
		this.groupDescriptions = groupDescriptions;
		this.productColours = productColours;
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

	public List<Colour> getProductColours() {
		return productColours;
	}

	public void setProductColours(final List<Colour> productColours) {
		this.productColours = productColours;
	}

	public Instant getLastUpdated() {
		return lastUpdated;
	}

	public void setLastUpdated(final Instant lastUpdated) {
		this.lastUpdated = lastUpdated;
	}

	public Instant getLastUpdatedSource() {
		return lastUpdatedSource;
	}

	public void setLastUpdatedSource(final Instant lastUpdatedSource) {
		this.lastUpdatedSource = lastUpdatedSource;
	}

	public String getMessageId() {
		return messageId;
	}

	public void setMessageId(final String messageId) {
		this.messageId = messageId;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}

		if (o == null || getClass() != o.getClass()) {
			return false;
		}

		final ColourGroup that = (ColourGroup) o;

		return new EqualsBuilder()
				.append(groupId, that.groupId)
				.append(groupCode, that.groupCode)
				.append(groupDescriptions, that.groupDescriptions)
				.append(productColours, that.productColours)
				.isEquals();
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder(17, 37)
				.append(groupId)
				.append(groupCode)
				.append(groupDescriptions)
				.append(productColours)
				.toHashCode();
	}

	@Override
	public String toString() {
		return new ToStringBuilder(this)
				.append("groupId", groupId)
				.append("groupCode", groupCode)
				.append("groupDescriptions", groupDescriptions)
				.append("productColours", productColours)
				.append("lastUpdated", lastUpdated)
				.append("lastUpdatedSource", lastUpdatedSource)
				.append("messageId", messageId)
				.toString();
	}
}
