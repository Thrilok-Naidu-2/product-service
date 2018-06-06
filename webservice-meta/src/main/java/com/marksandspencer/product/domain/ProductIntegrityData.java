package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.util.List;

@Document(collection = "product-admin")
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
public class ProductIntegrityData {

	@JsonProperty
	private LocalDate fromDate;

	@JsonProperty
	private LocalDate toDate;

	@JsonProperty
	private List<String> additionalIDocsInCSV;

	@JsonProperty
	private List<String> additionalIDocsInDB;

	@JsonProperty
	private String status;

	@JsonProperty
	private LocalDate lastUpdated;

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}

		final ProductIntegrityData that = (ProductIntegrityData) o;

		if (!fromDate.equals(that.fromDate)) {
			return false;
		}
		if (!toDate.equals(that.toDate)) {
			return false;
		}
		if (!additionalIDocsInCSV.equals(that.additionalIDocsInCSV)) {
			return false;
		}
		if (!additionalIDocsInDB.equals(that.additionalIDocsInDB)) {
			return false;
		}
		return status.equals(that.status);
	}

	@Override
	public int hashCode() {
		int result = fromDate.hashCode();
		result = 31 * result + toDate.hashCode();
		result = 31 * result + additionalIDocsInCSV.hashCode();
		result = 31 * result + additionalIDocsInDB.hashCode();
		result = 31 * result + status.hashCode();
		return result;
	}

	@Override
	public String toString() {
		return "ProductIntegrityData{"
				+ "fromDate=" + fromDate
				+ ", toDate=" + toDate
				+ ", additionalIDocsInCSV=" + additionalIDocsInCSV
				+ ", additionalIDocsInDB=" + additionalIDocsInDB
				+ ", status='" + status + '\''
				+ '}';
	}

	public String getStatus() {
		return status;
	}

	public ProductIntegrityData(final LocalDate fromDate, final LocalDate toDate, final List<String> additionalIDocsInCSV, final List<String> additionalIDocsInDB, final String status) {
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

}
