package com.marksandspencer.dataextract.domain;

public class ProductRequest {

    private String url;

    private String dbQuery;

    private String queryType;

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

    public String getQueryType() {
        return queryType;
    }

    public void setQueryType(String queryType) {
        this.queryType = queryType;
    }

    public String getAllowDiskUse() {
        return allowDiskUse;
    }

    public void setAllowDiskUse(String allowDiskUse) {
        this.allowDiskUse = allowDiskUse;
    }
}