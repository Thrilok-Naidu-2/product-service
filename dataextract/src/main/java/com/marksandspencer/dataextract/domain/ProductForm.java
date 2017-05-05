package com.marksandspencer.dataextract.domain;

public class ProductForm {

    private String articleNo;

    private String articleDescription;

    private String articleType;

    public String getArticleNo() {
        return articleNo;
    }

    public void setArticleNo(final String articleNo) {
        this.articleNo = articleNo;
    }

    public String getArticleDescription() {
        return articleDescription;
    }

    public void setArticleDescription(final String articleDescription) {
        this.articleDescription = articleDescription;
    }

    public String getArticleType() {
        return articleType;
    }

    public void setArticleType(final String articleType) {
        this.articleType = articleType;
    }
}
