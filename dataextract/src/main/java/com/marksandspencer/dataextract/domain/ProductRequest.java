package com.marksandspencer.dataextract.domain;

public class ProductRequest {

    private String url;

    private String dbQuery;

    private String allowDiskUse;

    public String getUrl() {
        return url;
    }

    public void setUrl(final String url) {
        this.url = url;
    }

    public String getDbQuery() {
        return dbQuery;
    }

    public void setDbQuery(final String dbQuery) {
        this.dbQuery = dbQuery;
    }

    public String getAllowDiskUse() {
        return allowDiskUse;
    }

    public void setAllowDiskUse(final String allowDiskUse) {
        this.allowDiskUse = allowDiskUse;
    }
}
