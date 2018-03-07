package com.marksandspencer.extractor.domain.persistence.referencedata;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Document(collection = "ProductReferenceData")
public class ProductReferenceData {

	@Id
	private long id;

	private List<ColourGroup> colours;

	private List<SizeCategory> primarySizes;

	private List<SizeCategory> secondarySizes;

	public long getId() {
		return id;
	}

	public void setId(final long id) {
		this.id = id;
	}

	public List<ColourGroup> getColours() {
		return colours;
	}

	public void setColours(final List<ColourGroup> colours) {
		this.colours = colours;
	}

	public List<SizeCategory> getPrimarySizes() {
		return primarySizes;
	}

	public void setPrimarySizes(final List<SizeCategory> primarySizes) {
		this.primarySizes = primarySizes;
	}

	public List<SizeCategory> getSecondarySizes() {
		return secondarySizes;
	}

	public void setSecondarySizes(final List<SizeCategory> secondarySizes) {
		this.secondarySizes = secondarySizes;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}

		if (o == null || getClass() != o.getClass()) {
			return false;
		}

		final ProductReferenceData that = (ProductReferenceData) o;

		return new EqualsBuilder()
				.append(id, that.id)
				.append(colours, that.colours)
				.append(primarySizes, that.primarySizes)
				.append(secondarySizes, that.secondarySizes)
				.isEquals();
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder(17, 37)
				.append(id)
				.append(colours)
				.append(primarySizes)
				.append(secondarySizes)
				.toHashCode();
	}

	@Override
	public String toString() {
		return new ToStringBuilder(this)
				.append("id", id)
				.append("colours", colours)
				.append("primarySizes", primarySizes)
				.append("secondarySizes", secondarySizes)
				.toString();
	}
}
