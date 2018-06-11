package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.util.List;

@Document(collection = "product-admin")
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
public class ProductIntegrityData {


	@JsonProperty
	@Id
	private String id;

	@JsonProperty
	@JsonSerialize(using = CustomLocalDateIsoSerializer.class)
	@JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
	private LocalDate fromDate;

	@JsonProperty
	@JsonSerialize(using = CustomLocalDateIsoSerializer.class)
	@JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
	private LocalDate toDate;

	@JsonProperty
	private List<String> additionalIDocsInCSV;

	@JsonProperty
	private List<String> additionalIDocsInDB;

	@JsonProperty
	private String status;

	@JsonProperty
	@JsonSerialize(using = CustomLocalDateIsoSerializer.class)
	@JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
	private LocalDate lastUpdated;

	public String getId() {
		return id;
	}

	public void setId(final String id) {
		this.id = id;
	}


	public String getStatus() {
		return status;
	}

	public ProductIntegrityData(final LocalDate fromDate, final LocalDate toDate, final List<String> additionalIDocsInCSV, final List<String> additionalIDocsInDB, final String status) {
		this.id = String.valueOf(System.currentTimeMillis());
		this.fromDate = fromDate;
		this.toDate = toDate;
		this.additionalIDocsInCSV = additionalIDocsInCSV;
		this.additionalIDocsInDB = additionalIDocsInDB;
		this.status = status;
		this.lastUpdated = LocalDate.now();
	}

	public void setStatus(final String status) {
		this.status = status;
	}

	public LocalDate getFromDate() {
		return fromDate;
	}

	public void setFromDate(final LocalDate fromDate) {
		this.fromDate = fromDate;
	}

	public LocalDate getToDate() {
		return toDate;
	}

	public void setToDate(final LocalDate toDate) {
		this.toDate = toDate;
	}

	public List<String> getAdditionalIDocsInCSV() {
		return additionalIDocsInCSV;
	}

	public void setAdditionalIDocsInCSV(final List<String> additionalIDocsInCSV) {
		this.additionalIDocsInCSV = additionalIDocsInCSV;
	}

	public List<String> getAdditionalIDocsInDB() {
		return additionalIDocsInDB;
	}

	public void setAdditionalIDocsInDB(final List<String> additionalIDocsInDB) {
		this.additionalIDocsInDB = additionalIDocsInDB;
	}

	public LocalDate getLastUpdated() {
		return lastUpdated;
	}

	public void setLastUpdated(final LocalDate lastUpdated) {
		this.lastUpdated = lastUpdated;
	}

	@Override
	public String toString() {
		return "ProductIntegrityData{"
				+ "id=" + id
				+ ", fromDate=" + fromDate
				+ ", toDate=" + toDate
				+ ", additionalIDocsInCSV=" + additionalIDocsInCSV
				+ ", additionalIDocsInDB=" + additionalIDocsInDB
				+ ", status='" + status + '\''
				+ ", lastUpdated=" + lastUpdated
				+ '}';
	}
}
