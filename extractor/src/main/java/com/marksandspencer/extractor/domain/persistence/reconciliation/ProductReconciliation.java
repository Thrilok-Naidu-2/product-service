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

	@JsonProperty
	@JsonSerialize(using = CustomInstantIsoSerializer.class)
	@JsonDeserialize(using = CustomInstantIsoDeserializer.class)
	@Indexed(name = "lastUpdatedSource_1", background = true)
	private Instant lastUpdatedSource;

	private List<Idoc> idocsProcessed;

	public String getProductId() {
		return productId;
	}

	public void setProductId(final String productId) {
		this.productId = productId;
	}

	public Instant getLastUpdatedSource() {
		return lastUpdatedSource;
	}

	public void setLastUpdatedSource(final Instant lastUpdatedSource) {
		this.lastUpdatedSource = lastUpdatedSource;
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
				&& Objects.equals(getLastUpdatedSource(), that.getLastUpdatedSource())
				&& Objects.equals(getIdocsProcessed(), that.getIdocsProcessed());
	}

	@Override
	public int hashCode() {
		return Objects.hash(getProductId(), getLastUpdatedSource(), getIdocsProcessed());
	}

	@Override
	public String toString() {
		return "ProductReconciliation{"
				+ "productId='" + productId + '\''
				+ ", lastUpdatedSource=" + lastUpdatedSource
				+ ", idocsProcessed=" + idocsProcessed
				+ '}';
	}

	public static class Idoc {

		@JsonProperty
		@Indexed(name = "idocNumber_1", background = true)
		private String idocNumber;

		private String offSet;

		private String messageId;

		private Instant receivedOn;

		public Idoc(final String idocNumber, final String offSet, final String messageId, final Instant receivedOn) {
			this.idocNumber = idocNumber;
			this.offSet = offSet;
			this.messageId = messageId;
			this.receivedOn = receivedOn;
		}

		public String getIdocNumber() {
			return idocNumber;
		}

		public void setIdocNumber(final String idocNumber) {
			this.idocNumber = idocNumber;
		}

		public String getOffSet() {
			return offSet;
		}

		public void setOffSet(final String offSet) {
			this.offSet = offSet;
		}

		public String getMessageId() {
			return messageId;
		}

		public void setMessageId(final String messageId) {
			this.messageId = messageId;
		}

		public Instant getReceivedOn() {
			return receivedOn;
		}

		public void setReceivedOn(final Instant receivedOn) {
			this.receivedOn = receivedOn;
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
					&& Objects.equals(getOffSet(), idoc.getOffSet())
					&& Objects.equals(getMessageId(), idoc.getMessageId())
					&& Objects.equals(getReceivedOn(), idoc.getReceivedOn());
		}

		@Override
		public int hashCode() {
			return Objects.hash(getIdocNumber(), getOffSet(), getMessageId(), getReceivedOn());
		}

		@Override
		public String toString() {
			return "Idoc{"
					+ "idocNumber='" + idocNumber + '\''
					+ ", offSet='" + offSet + '\''
					+ ", messageId='" + messageId + '\''
					+ ", receivedOn=" + receivedOn
					+ '}';
		}
	}

}
