package com.marksandspencer.extractor.domain.persistence.referencedata;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.List;

public class ColourGroup {

	private String groupId;

	private String groupCode;

	private List<ColourGroupDescription> groupDescriptions;

	private List<Colour> productColours;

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
				.toString();
	}
}
