package com.marksandspencer.extractor.domain.persistence.reconciliation;


import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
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

	public static class Idoc {

		private String idocNumber;

		@JsonSerialize(using = CustomLocalDateIsoSerializer.class)
		@JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
		private LocalDate createdOn;

		public Idoc(final String idocNumber, final LocalDate createdOn) {
			this.idocNumber = idocNumber;
			this.createdOn = createdOn;
		}

		public String getIdocNumber() {
			return idocNumber;
		}

		public void setIdocNumber(final String idocNumber) {
			this.idocNumber = idocNumber;
		}

		public LocalDate getCreatedOn() {
			return createdOn;
		}

		public void setCreatedOn(final LocalDate createdOn) {
			this.createdOn = createdOn;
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
			return Objects.equals(getIdocNumber(), idoc.getIdocNumber())
					&& Objects.equals(getCreatedOn(), idoc.getCreatedOn());
		}

		@Override
		public int hashCode() {
			return Objects.hash(getIdocNumber(), getCreatedOn());
		}
	}
}
