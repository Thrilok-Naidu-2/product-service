package com.marksandspencer.extractor.domain.kafka;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class RawProductEvent {

	private IdData _id;

	private Product fullDocument;

	private String operationType;

	private DocumentKey documentKey;

	private ClusterTime clusterTime;

	public ClusterTime getClusterTime() {
		return clusterTime;
	}

	public void setClusterTime(final ClusterTime clusterTime) {
		this.clusterTime = clusterTime;
	}

	public IdData get_id() {
		return _id;
	}

	public void set_id(final IdData _id) {
		this._id = _id;
	}

	public Product getFullDocument() {
		return fullDocument;
	}

	public void setFullDocument(final Product fullDocument) {
		this.fullDocument = fullDocument;
	}

	public String getOperationType() {
		return operationType;
	}

	public void setOperationType(final String operationType) {
		this.operationType = operationType;
	}

	public DocumentKey getDocumentKey() {
		return documentKey;
	}

	public void setDocumentKey(final DocumentKey documentKey) {
		this.documentKey = documentKey;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		RawProductEvent that = (RawProductEvent) o;
		return new EqualsBuilder()
				.append(_id, that._id)
				.append(fullDocument, that.fullDocument)
				.append(operationType, that.operationType)
				.append(documentKey, that.documentKey)
				.isEquals();
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder(17, 37)
				.append(_id)
				.append(fullDocument)
				.append(operationType)
				.append(documentKey)
				.toHashCode();
	}

	@Override
	public String toString() {
		return new ToStringBuilder(this)
				.append("_id", _id)
				.append("fullDocument", fullDocument)
				.append("operationType", operationType)
				.append("documentKey", documentKey)
				.toString();
	}

	@JsonInclude(JsonInclude.Include.NON_EMPTY)
	public static class DocumentKey {
		private String _id;

		public String get_id() {
			return _id;
		}

		public void set_id(final String _id) {
			this._id = _id;
		}

		@Override
		public boolean equals(Object o) {
			if (this == o) {
				return true;
			}
			if (o == null || getClass() != o.getClass()) {
				return false;
			}
			DocumentKey that = (DocumentKey) o;
			return new EqualsBuilder()
					.append(_id, that._id)
					.isEquals();
		}

		@Override
		public int hashCode() {
			return new HashCodeBuilder(17, 37)
					.append(_id)
					.toHashCode();
		}

		@Override
		public String toString() {
			return new ToStringBuilder(this)
					.append("_id", _id)
					.toString();
		}
	}

	@JsonInclude(JsonInclude.Include.NON_EMPTY)
	public static class IdData {
		private String _data;

		public String get_data() {
			return _data;
		}

		public void set_data(final String _data) {
			this._data = _data;
		}

		@Override
		public boolean equals(Object o) {
			if (this == o) {
				return true;
			}
			if (o == null || getClass() != o.getClass()) {
				return false;
			}
			IdData that = (IdData) o;
			return new EqualsBuilder()
					.append(_data, that._data)
					.isEquals();
		}

		@Override
		public int hashCode() {
			return new HashCodeBuilder(17, 37)
					.append(_data)
					.toHashCode();
		}

		@Override
		public String toString() {
			return new ToStringBuilder(this)
					.append("_id", _data)
					.toString();
		}
	}

	@JsonInclude(JsonInclude.Include.NON_EMPTY)
	public static class ClusterTime {
		private long value;

		public long getValue() {
			return value;
		}

		public void setValue(final long value) {
			this.value = value;
		}

		@Override
		public boolean equals(Object o) {
			if (this == o) {
				return true;
			}
			if (o == null || getClass() != o.getClass()) {
				return false;
			}
			ClusterTime that = (ClusterTime) o;
			return new EqualsBuilder()
					.append(value, that.value)
					.isEquals();
		}

		@Override
		public int hashCode() {
			return new HashCodeBuilder(17, 37)
					.append(value)
					.toHashCode();
		}

		@Override
		public String toString() {
			return new ToStringBuilder(this)
					.append("value", value)
					.toString();
		}
	}


}

