package com.marksandspencer.extractor.domain.event;

public class ProductRequest {

    private String url;

    private String dbQuery;

    private String allowDiskUse;

    private String extractName = "";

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

    public String getExtractName() {
        return extractName;
    }

    public void setExtractName(final String extractName) {
        this.extractName = extractName;
    }
}
