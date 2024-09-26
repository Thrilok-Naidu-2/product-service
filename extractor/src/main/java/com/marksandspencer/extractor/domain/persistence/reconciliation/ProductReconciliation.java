package com.marksandspencer.extractor.domain.persistence.reconciliation;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

public class ProductReconciliation {

    @Id
    private String idocNumber;

    private String offSet;

    private String partition;

    private String messageId;

    @JsonProperty
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    @Indexed(name = "lastUpdatedSource_1", background = true)
    private Instant lastUpdatedSource;

    private Instant receivedOn;

    private List<Article> articlesProcessed;

    public String getIdocNumber() {
        return idocNumber;
    }

    public void setIdocNumber(final String idocNumber) {
        this.idocNumber = idocNumber;
    }

    public String getOffSet() {
        return offSet;
    }

    public void setOffSet(final String offSet) {
        this.offSet = offSet;
    }

    public String getPartition() {
        return partition;
    }

    public void setPartition(String partition) {
        this.partition = partition;
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(final String messageId) {
        this.messageId = messageId;
    }

    public Instant getLastUpdatedSource() {
        return lastUpdatedSource;
    }

    public void setLastUpdatedSource(final Instant lastUpdatedSource) {
        this.lastUpdatedSource = lastUpdatedSource;
    }

    public Instant getReceivedOn() {
        return receivedOn;
    }

    public void setReceivedOn(final Instant receivedOn) {
        this.receivedOn = receivedOn;
    }

    public List<Article> getArticlesProcessed() {
        return articlesProcessed;
    }

    public void setArticlesProcessed(final List<Article> articlesProcessed) {
        this.articlesProcessed = articlesProcessed;
    }

    @Override
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof ProductReconciliation)) {
            return false;
        }
        final ProductReconciliation that = (ProductReconciliation) object;
        return Objects.equals(getIdocNumber(), that.getIdocNumber())
                && Objects.equals(getOffSet(), that.getOffSet())
                && Objects.equals(getPartition(), that.getPartition())
                && Objects.equals(getMessageId(), that.getMessageId())
                && Objects.equals(getLastUpdatedSource(), that.getLastUpdatedSource())
                && Objects.equals(getReceivedOn(), that.getReceivedOn())
                && Objects.equals(getArticlesProcessed(), that.getArticlesProcessed());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIdocNumber(), getOffSet(), getPartition(), getMessageId(), getLastUpdatedSource(), getReceivedOn(), getArticlesProcessed());
    }

    @Override
    public String toString() {
        return "ProductReconciliation{"
                + "idocNumber='" + idocNumber + '\''
                + ", offSet='" + offSet + '\''
                + ", partition='" + partition + '\''
                + ", messageId='" + messageId + '\''
                + ", createdTimeStamp=" + lastUpdatedSource
                + ", receivedOn=" + receivedOn
                + ", articlesProcessed=" + articlesProcessed
                + '}';
    }

    public static class Article {

        @JsonProperty
        @Indexed(name = "productId_1", background = true)
        private String productId;

        private String productCategory;

        public Article(final String productId, final String productCategory) {
            this.productId = productId;
            this.productCategory = productCategory;
        }

        public String getProductId() {
            return productId;
        }

        public void setProductId(final String productId) {
            this.productId = productId;
        }

        public String getProductCategory() {
            return productCategory;
        }

        public void setProductCategory(final String productCategory) {
            this.productCategory = productCategory;
        }

        @Override
        public boolean equals(final Object object) {
            if (this == object) {
                return true;
            }
            if (!(object instanceof Article)) {
                return false;
            }
            final Article article = (Article) object;
            return Objects.equals(getProductId(), article.getProductId())
                    && Objects.equals(getProductCategory(), article.getProductCategory());
        }

        @Override
        public int hashCode() {
            return Objects.hash(getProductId(), getProductCategory());
        }

        @Override
        public String toString() {
            return "Article{"
                    + "productId='" + productId + '\''
                    + ", productCategory='" + productCategory + '\''
                    + '}';
        }
    }
}
