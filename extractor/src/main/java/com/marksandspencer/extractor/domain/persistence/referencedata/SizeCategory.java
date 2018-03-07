package com.marksandspencer.extractor.domain.persistence.referencedata;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.List;

public class SizeCategory {

	private String categoryId;

	private String categoryName;

	private List<SizeCategoryDescription> categoryDescriptions;

	private List<SizeRange> ranges;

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
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}

		if (o == null || getClass() != o.getClass()) {
			return false;
		}

		final SizeCategory that = (SizeCategory) o;

		return new EqualsBuilder()
				.append(categoryId, that.categoryId)
				.append(categoryName, that.categoryName)
				.append(categoryDescriptions, that.categoryDescriptions)
				.append(ranges, that.ranges)
				.isEquals();
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder(17, 37)
				.append(categoryId)
				.append(categoryName)
				.append(categoryDescriptions)
				.append(ranges)
				.toHashCode();
	}

	@Override
	public String toString() {
		return new ToStringBuilder(this)
				.append("categoryId", categoryId)
				.append("categoryName", categoryName)
				.append("categoryDescriptions", categoryDescriptions)
				.append("ranges", ranges)
				.toString();
	}
}
