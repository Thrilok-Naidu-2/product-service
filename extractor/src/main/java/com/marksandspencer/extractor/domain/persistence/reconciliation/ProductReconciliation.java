package com.marksandspencer.extractor.domain.persistence.reconciliation;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

@Document(collection = "#{@applicationConfig.getProductReconciliationCollectionName()}")
public class ProductReconciliation {

	@Id
	private String productId;

	private List<Idoc> idocsProcessed;

	public String getProductId() {
		return productId;
	}

	public void setProductId(final String productId) {
		this.productId = productId;
	}

	public List<Idoc> getIdocsProcessed() {
		return idocsProcessed;
	}

	public void setIdocsProcessed(final List<Idoc> idocsProcessed) {
		this.idocsProcessed = idocsProcessed;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof ProductReconciliation)) {
			return false;
		}
		final ProductReconciliation that = (ProductReconciliation) o;
		return Objects.equals(getProductId(), that.getProductId())
				&& Objects.equals(getIdocsProcessed(), that.getIdocsProcessed());
	}

	@Override
	public int hashCode() {
		return Objects.hash(getProductId(), getIdocsProcessed());
	}

	@Override
	public String toString() {
		return "ProductReconciliation{"
				+ "productId='" + productId
				+ '\'' + ", idocsProcessed=" + idocsProcessed
				+ '}';
	}

	public static class Idoc {

		private String idocNumber;

		@JsonProperty
		@JsonSerialize(using = CustomInstantIsoSerializer.class)
		@JsonDeserialize(using = CustomInstantIsoDeserializer.class)
		@Indexed(name = "lastUpdatedSource_1", background = true)
		private Instant lastUpdatedSource;

		public Idoc(final String idocNumber, final Instant lastUpdatedSource) {
			this.idocNumber = idocNumber;
			this.lastUpdatedSource = lastUpdatedSource;
		}

		public String getIdocNumber() {
			return idocNumber;
		}

		public void setIdocNumber(final String idocNumber) {
			this.idocNumber = idocNumber;
		}

		public Instant getLastUpdatedSource() {
			return lastUpdatedSource;
		}

		public void setLastUpdatedSource(final Instant lastUpdatedSource) {
			this.lastUpdatedSource = lastUpdatedSource;
		}

		@Override
		public boolean equals(final Object o) {
			if (this == o) {
				return true;
			}
			if (!(o instanceof Idoc)) {
				return false;
			}
			final Idoc idoc = (Idoc) o;
			return Objects.equals(idocNumber, idoc.idocNumber)
					&& Objects.equals(lastUpdatedSource, idoc.lastUpdatedSource);
		}

		@Override
		public int hashCode() {
			return Objects.hash(idocNumber, lastUpdatedSource);
		}

		@Override
		public String toString() {
			return "Idoc{"
					+ "idocNumber='" + idocNumber
					+ '\'' + ", lastUpdatedSource=" + lastUpdatedSource
					+ '}';
		}
	}

}
