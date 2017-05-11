package com.marksandspencer.dataextract.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/**
 * Created by b8569616_Sachin_Shetty on 21/04/2017.
 */

@Document(collection = "DataExtractStatus")
public class DataExtractStatus {

    public DataExtractStatus(final String extractName, final Instant extractTime, final String extractStatus) {
        this.extractName = extractName;
        this.extractTime = extractTime;
        this.extractStatus = extractStatus;
    }

    @Id
    private String id;

    private String extractName;

    private Instant extractTime;

    private String extractStatus;

    public String getId() {
        return id;
    }

    public void setId(final String id) {
        this.id = id;
    }

    public String getExtractName() {
        return extractName;
    }

    public Instant getExtractTime() {
        return extractTime;
    }

    public String getExtractStatus() {
        return extractStatus;
    }

    public void setExtractName(final String extractName) {
        this.extractName = extractName;
    }

    public void setExtractTime(final Instant extractTime) {
        this.extractTime = extractTime;
    }

    public void setExtractStatus(final String extractStatus) {
        this.extractStatus = extractStatus;
    }
}
