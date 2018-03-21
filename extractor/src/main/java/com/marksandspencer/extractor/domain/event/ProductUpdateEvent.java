package com.marksandspencer.extractor.domain.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

/**
 * Created by c2072347 on 18/04/2017.
 */
@JsonPropertyOrder(value =
		{"eventId",
				"eventType",
				"eventTime",
				"version",
				"senderId",
				"senderType",
				"transactionId",
				"url",
				"eventHash",
				"securityClassification",
				"eventMetaData"
		})
public class ProductUpdateEvent {


	@JsonProperty
	private String eventId;

	@JsonProperty
	private String eventType;

	@JsonProperty
	private String eventTime;

	@JsonProperty
	private String version;

	@JsonProperty
	private String senderId;

	@JsonProperty
	private String senderType;

	@JsonProperty
	private String transactionId;

	@JsonProperty
	private String url;

	@JsonProperty
	private String eventHash;

	@JsonProperty
	private String securityClassification;

	@JsonProperty
	private EventMetaData eventMetaData;

	public String getEventType() {
		return eventType;
	}

	public void setEventType(final String eventType) {
		this.eventType = eventType;
	}

	public String getEventTime() {
		return eventTime;
	}

	public void setEventTime(final String eventTime) {
		this.eventTime = eventTime;
	}

	public String getEventHash() {
		return eventHash;
	}

	public void setEventHash(final String eventHash) {
		this.eventHash = eventHash;
	}

	public String getEventId() {
		return eventId;
	}

	public void setEventId(final String eventId) {
		this.eventId = eventId;
	}

	public String getVersion() {
		return version;
	}

	public void setVersion(final String version) {
		this.version = version;
	}

	public String getSenderId() {
		return senderId;
	}

	public void setSenderId(final String senderId) {
		this.senderId = senderId;
	}

	public String getSenderType() {
		return senderType;
	}

	public void setSenderType(final String senderType) {
		this.senderType = senderType;
	}

	public String getTransactionId() {
		return transactionId;
	}

	public void setTransactionId(final String transactionId) {
		this.transactionId = transactionId;
	}

	public String getSecurityClassification() {
		return securityClassification;
	}

	public void setSecurityClassification(final String securityClassification) {
		this.securityClassification = securityClassification;
	}

	public EventMetaData getEventMetaData() {
		return eventMetaData;
	}

	public void setEventMetaData(final EventMetaData eventMetaData) {
		this.eventMetaData = eventMetaData;
	}


	public String getUrl() {
		return url;
	}

	public void setUrl(final String url) {
		this.url = url;
	}
}
