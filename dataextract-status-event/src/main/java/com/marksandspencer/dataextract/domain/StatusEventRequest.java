package com.marksandspencer.dataextract.domain;


public class StatusEventRequest {

    private String status;

    private String url;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public StatusEventRequest(String status, String url) {
        this.status = status;
        this.url = url;
    }
}
