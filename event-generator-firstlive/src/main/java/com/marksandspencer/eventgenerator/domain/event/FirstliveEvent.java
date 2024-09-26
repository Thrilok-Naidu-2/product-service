package com.marksandspencer.eventgenerator.domain.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.time.Instant;

public class FirstliveEvent {

    private String id;

    private String datacontenttype;

    private String source;

    private String specversion;

    private String subject;

    @JsonProperty
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    private Instant time;

    @JsonProperty
    private String type;

    private Product data;

    public String getDatacontenttype() {
        return datacontenttype;
    }

    public void setDatacontenttype(String datacontenttype) {
        this.datacontenttype = datacontenttype;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getSpecversion() {
        return specversion;
    }

    public void setSpecversion(String specversion) {
        this.specversion = specversion;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public Instant getTime() {
        return time;
    }

    public void setTime(Instant time) {
        this.time = time;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Product getData() {
        return data;
    }

    public void setData(Product data) {
        this.data = data;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        FirstliveEvent that = (FirstliveEvent) object;

        return new EqualsBuilder()
                .append(data, that.data)
                .append(datacontenttype, that.datacontenttype)
                .append(id, that.id)
                .append(source, that.source)
                .append(specversion, that.specversion)
                .append(subject, that.subject)
                .append(time, that.time)
                .append(type, that.type)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(data)
                .append(datacontenttype)
                .append(id)
                .append(source)
                .append(specversion)
                .append(subject)
                .append(time)
                .append(type)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "FirstliveEvent{"
                + "data=" + data
                + ", datacontenttype='" + datacontenttype + '\''
                + ", id='" + id + '\''
                + ", source='" + source + '\''
                + ", specversion='" + specversion + '\''
                + ", subject='" + subject + '\''
                + ", time=" + time
                + ", type='" + type + '\''
                + '}';
    }
}
