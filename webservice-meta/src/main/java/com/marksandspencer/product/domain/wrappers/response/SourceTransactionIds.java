package com.marksandspencer.product.domain.wrappers.response;

public class SourceTransactionIds {
    private String sourceTransactionId;

    public String getSourceTransactionId() {
        return sourceTransactionId;
    }

    public void setSourceTransactionId(final String sourceTransactionId) {
        this.sourceTransactionId = sourceTransactionId;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(final long total) {
        this.total = total;
    }

    private long total;
}
