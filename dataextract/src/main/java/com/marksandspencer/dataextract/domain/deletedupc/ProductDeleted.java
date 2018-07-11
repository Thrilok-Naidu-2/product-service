package com.marksandspencer.dataextract.domain.deletedupc;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.dataextract.domain.ProductEnums;
import com.marksandspencer.dataextract.domain.Version;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Document(collection = "#{applicationConfig.getProductDeletedCollectionName()}")
public class ProductDeleted {

	@JsonProperty
	@Id
	private String productId;

	@JsonProperty
	private ProductEnums.AssortmentListType assortmentListType;

	@JsonProperty
	private String status;

	@JsonProperty
	private List<Version> version;

	@JsonProperty
	@JsonSerialize(using = CustomInstantIsoSerializer.class)
	@JsonDeserialize(using = CustomInstantIsoDeserializer.class)
	private Instant lastUpdatedSource;

	public String getProductId() {
		return productId;
	}

	public void setProductId(final String productId) {
		this.productId = productId;
	}

	public ProductEnums.AssortmentListType getAssortmentListType() {
		return assortmentListType;
	}

	public void setAssortmentListType(final ProductEnums.AssortmentListType assortmentListType) {
		this.assortmentListType = assortmentListType;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(final String status) {
		this.status = status;
	}

	public List<Version> getVersion() {
		return version;
	}

	public void setVersion(List<Version> version) {
		this.version = version;
	}

	public Instant getLastUpdatedSource() {
		return lastUpdatedSource;
	}

	public void setLastUpdatedSource(final Instant lastUpdatedSource) {
		this.lastUpdatedSource = lastUpdatedSource;
	}

	@Override
	public String toString() {
		return new ToStringBuilder(this)
				.append("productId", productId)
				.append("assortmentListType", assortmentListType)
				.append("status", status)
				.append("version", version)
				.append("lastUpdatedSource", lastUpdatedSource)
				.toString();
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}

		if (o == null || getClass() != o.getClass()) {
			return false;
		}

		final ProductDeleted that = (ProductDeleted) o;

		return new EqualsBuilder()
				.append(productId, that.productId)
				.append(assortmentListType, that.assortmentListType)
				.append(status, that.status)
				.append(version, that.version)
				.isEquals();
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder(17, 37)
				.append(productId)
				.append(assortmentListType)
				.append(status)
				.append(version)
				.toHashCode();
	}
}
