package com.marksandspencer.dataextract.domain;

public class ProductRequest {

    private String url;

    private String dbQuery;

    private String extractType;

    private String allowDiskUse;

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getDbQuery() {
        return dbQuery;
    }

    public void setDbQuery(String dbQuery) {
        this.dbQuery = dbQuery;
    }

    public String getExtractType() {
        return extractType;
    }

    public void setExtractType(String extractType) {
        this.extractType = extractType;
    }

    public String getAllowDiskUse() {
        return allowDiskUse;
    }

    public void setAllowDiskUse(String allowDiskUse) {
        this.allowDiskUse = allowDiskUse;
    }
}