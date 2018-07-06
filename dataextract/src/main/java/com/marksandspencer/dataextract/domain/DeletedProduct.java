package com.marksandspencer.dataextract.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Document(collection = "#{applicationConfig.getProductsDeletedCollectionName()}")
public class DeletedProduct {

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

}
