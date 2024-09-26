package com.marksandspencer.extractor.domain.event;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.extractor.domain.referencedata.delta.ReferenceDataDelta;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@JsonPropertyOrder(value =
        {"eventId",
                "eventName",
                "eventType",
                "eventTime",
                "eventMessages"})
@Document(collection = "FailedReferenceDataDeltaEvents")
public class ReferenceDataDeltaEvent implements Event {

    @Id
    private String eventId;

    private String eventName;

    private String eventType;

    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant eventTime;

    private List<EventMessage> eventMessages;

    public ReferenceDataDeltaEvent() {
    }

    public ReferenceDataDeltaEvent(final String eventId, final String eventName, final String eventType, final String eventUrl, final Instant eventTime, final List<EventMessage> eventMessages) {
        this.eventId = eventId;
        this.eventName = eventName;
        this.eventType = eventType;
        this.eventTime = eventTime;
        this.eventMessages = eventMessages;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(final String eventId) {
        this.eventId = eventId;
    }

    public String getEventName() {
        return eventName;
    }

    public void setEventName(final String eventName) {
        this.eventName = eventName;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(final String eventType) {
        this.eventType = eventType;
    }

    public Instant getEventTime() {
        return eventTime;
    }

    public void setEventTime(final Instant eventTime) {
        this.eventTime = eventTime;
    }

    public List<EventMessage> getEventMessages() {
        return eventMessages;
    }

    public void setEventMessages(final List<EventMessage> eventMessages) {
        this.eventMessages = eventMessages;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || getClass() != object.getClass()) {
            return false;
        }
        ReferenceDataDeltaEvent that = (ReferenceDataDeltaEvent) object;
        return new EqualsBuilder()
                .append(eventId, that.eventId)
                .append(eventName, that.eventName)
                .append(eventType, that.eventType)
                .append(eventTime, that.eventTime)
                .append(eventMessages, that.eventMessages)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(eventId)
                .append(eventName)
                .append(eventType)
                .append(eventTime)
                .append(eventMessages)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("eventId", eventId)
                .append("eventName", eventName)
                .append("eventType", eventType)
                .append("eventTime", eventTime)
                .append("eventMessages", eventMessages)
                .toString();
    }

    public static class EventMessage {

        private ReferenceDataDelta referenceDataDelta;

        public EventMessage(final ReferenceDataDelta referenceDataDelta) {
            this.referenceDataDelta = referenceDataDelta;
        }

        public ReferenceDataDelta getReferenceDataDelta() {
            return referenceDataDelta;
        }

        public EventMessage() {
        }

        public void setReferenceDataDelta(final ReferenceDataDelta referenceDataDelta) {
            this.referenceDataDelta = referenceDataDelta;
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }
            if (object == null || getClass() != object.getClass()) {
                return false;
            }
            EventMessage that = (EventMessage) object;
            return new EqualsBuilder()
                    .append(referenceDataDelta, that.referenceDataDelta)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(referenceDataDelta)
                    .toHashCode();
        }

        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("referenceDataDelta", referenceDataDelta)
                    .toString();
        }
    }
}