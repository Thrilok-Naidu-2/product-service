package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Document(collection = "product-data-integrity-admin")
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
public class DataIntegrityResult {

    @JsonProperty
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant startTime;

    @JsonProperty
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant endTime;

    @JsonProperty
    @Id
    private String sourceTransactionId;

    @JsonProperty
    private String offset;

    @JsonProperty
    private long iDocCountInMongo;

    @JsonProperty
    private long iDocCountInSap;

    @JsonProperty
    private List<String> additionalIDocsInSap;

    @JsonProperty
    private long singleOrSSArticleCountInSap;

    @JsonProperty
    private long singleOrSSArticleCountInMongo;

    @JsonProperty
    private List<String> additionalSingleOrSSArticlesInSap;

    @JsonProperty
    private long varArticleCountInMongo;

    @JsonProperty
    private long varArticleCountInSap;

    @JsonProperty
    private List<String> additionalVarArticlesInSap;

    @JsonProperty
    private List<DeletedProduct> deletedSingleOrSSArticles;

    @JsonProperty
    private List<DeletedProduct> deletedVarArticles;

    @JsonProperty
    private Map<String, List<String>> missingProductEvents;

    @JsonProperty
    private int missingProductEventsCount;

    @JsonProperty
    private List<String> missingDeleteEvents;

    @JsonProperty
    private int missingDeleteProductEventsCount;

    @JsonProperty
    private List<String> missingFirstliveEvents;

    @JsonProperty
    private List<String> missingDeleteFirstliveEvents;

    @JsonProperty
    @Indexed(name = "lastUpdated_1", background = true)
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    private Instant lastUpdated;

    @JsonProperty
    @Indexed(name = "lastUpdatedSource_1", background = true)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    private Instant lastUpdatedSource;

    public String getSourceTransactionId() {
        return sourceTransactionId;
    }

    public void setSourceTransactionId(final String sourceTransactionId) {
        this.sourceTransactionId = sourceTransactionId;
    }

    public Instant getStartTime() {
        return startTime;
    }

    public void setStartTime(final Instant startTime) {
        this.startTime = startTime;
    }

    public Instant getEndTime() {
        return endTime;
    }

    public void setEndTime(final Instant endTime) {
        this.endTime = endTime;
    }

    public List<String> getAdditionalIDocsInSap() {
        return additionalIDocsInSap;
    }

    public void setAdditionalIDocsInSap(final List<String> additionalIDocsInSap) {
        this.additionalIDocsInSap = additionalIDocsInSap;
    }

    public List<String> getAdditionalVarArticlesInSap() {
        return additionalVarArticlesInSap;
    }

    public void setAdditionalVarArticlesInSap(final List<String> additionalVarArticlesInSap) {
        this.additionalVarArticlesInSap = additionalVarArticlesInSap;
    }

    public List<DeletedProduct> getDeletedSingleOrSSArticles() {
        return deletedSingleOrSSArticles;
    }

    public void setDeletedSingleOrSSArticles(List<DeletedProduct> deletedSingleOrSSArticles) {
        this.deletedSingleOrSSArticles = deletedSingleOrSSArticles;
    }

    public List<DeletedProduct> getDeletedVarArticles() {
        return deletedVarArticles;
    }

    public void setDeletedVarArticles(List<DeletedProduct> deletedVarArticles) {
        this.deletedVarArticles = deletedVarArticles;
    }

    public List<String> getMissingFirstliveEvents() {
        return missingFirstliveEvents;
    }

    public void setMissingFirstliveEvents(List<String> missingFirstliveEvents) {
        this.missingFirstliveEvents = missingFirstliveEvents;
    }

    public List<String> getMissingDeleteFirstliveEvents() {
        return missingDeleteFirstliveEvents;
    }

    public void setMissingDeleteFirstliveEvents(List<String> missingDeleteFirstliveEvents) {
        this.missingDeleteFirstliveEvents = missingDeleteFirstliveEvents;
    }

    public Instant getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(final Instant lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public Instant getLastUpdatedSource() {
        return lastUpdatedSource;
    }

    public void setLastUpdatedSource(final Instant lastUpdatedSource) {
        this.lastUpdatedSource = lastUpdatedSource;
    }

    public List<String> getAdditionalSingleOrSSArticlesInSap() {
        return additionalSingleOrSSArticlesInSap;
    }

    public void setAdditionalSingleOrSSArticlesInSap(final List<String> additionalSingleOrSSArticlesInSap) {
        this.additionalSingleOrSSArticlesInSap = additionalSingleOrSSArticlesInSap;
    }

    public String getOffset() {
        return offset;
    }

    public void setOffset(final String offset) {
        this.offset = offset;
    }

    public long getiDocCountInMongo() {
        return iDocCountInMongo;
    }

    public void setiDocCountInMongo(final long iDocCountInMongo) {
        this.iDocCountInMongo = iDocCountInMongo;
    }

    public long getiDocCountInSap() {
        return iDocCountInSap;
    }

    public void setiDocCountInSap(final long iDocCountInSap) {
        this.iDocCountInSap = iDocCountInSap;
    }

    public long getSingleOrSSArticleCountInSap() {
        return singleOrSSArticleCountInSap;
    }

    public void setSingleOrSSArticleCountInSap(final long singleOrSSArticleCountInSap) {
        this.singleOrSSArticleCountInSap = singleOrSSArticleCountInSap;
    }

    public long getSingleOrSSArticleCountInMongo() {
        return singleOrSSArticleCountInMongo;
    }

    public void setSingleOrSSArticleCountInMongo(final long singleOrSSArticleCountInMongo) {
        this.singleOrSSArticleCountInMongo = singleOrSSArticleCountInMongo;
    }

    public long getVarArticleCountInMongo() {
        return varArticleCountInMongo;
    }

    public void setVarArticleCountInMongo(final long varArticleCountInMongo) {
        this.varArticleCountInMongo = varArticleCountInMongo;
    }

    public long getVarArticleCountInSap() {
        return varArticleCountInSap;
    }

    public void setVarArticleCountInSap(final long varArticleCountInSap) {
        this.varArticleCountInSap = varArticleCountInSap;
    }

    public Map<String, List<String>> getMissingProductEvents() {
        return missingProductEvents;
    }

    public void setMissingProductEvents(Map<String, List<String>> missingProductEvents) {
        this.missingProductEvents = missingProductEvents;
    }

    public int getMissingProductEventsCount() {
        return missingProductEventsCount;
    }

    public void setMissingProductEventsCount(int missingProductEventsCount) {
        this.missingProductEventsCount = missingProductEventsCount;
    }

    public  List<String> getMissingDeleteProductEvents() {
        return missingDeleteEvents;
    }

    public void setMissingDeleteProductEvents(List<String> missingDeleteEvents) {
        this.missingDeleteEvents = missingDeleteEvents;
    }

    public int getMissingDeleteProductEventsCount() {
        return missingDeleteProductEventsCount;
    }

    public void setMissingDeleteProductEventsCount(int missingDeleteProductEventsCount) {
        this.missingDeleteProductEventsCount = missingDeleteProductEventsCount;
    }

    @Override
    public String toString() {
        return "DataIntegrityResult{"
                + ", startTime=" + startTime
                + ", endTime=" + endTime
                + ", sourceTransactionId='" + sourceTransactionId + '\''
                + ", offset='" + offset + '\''
                + ", varArticleCountInMongo='" + varArticleCountInMongo + '\''
                + ", varArticleCountInSap='" + varArticleCountInSap + '\''
                + ", singleOrSSArticleCountInMongo='" + singleOrSSArticleCountInMongo + '\''
                + ", singleOrSSArticleCountInSap='" + singleOrSSArticleCountInSap + '\''
                + ", iDocCountInMongo='" + iDocCountInMongo + '\''
                + ", iDocCountInSap='" + iDocCountInSap + '\''
                + ", missingEvents='" + missingProductEvents + '\''
                + ", missingEventsCount='" + missingProductEventsCount + '\''
                + ", missingDeletedEvents=' " + missingDeleteEvents + '\''
                + ", missingDeletedEventsCount=' " + missingDeleteProductEventsCount + '\''
                + ", additionalIDocsInSap=" + additionalIDocsInSap
                + ", additionalVarArticlesInSap=" + additionalVarArticlesInSap
                + ", deletedSingleOrSSArticles=" + deletedSingleOrSSArticles
                + ", deletedVarArticles=" + deletedVarArticles
                + ", lastUpdated=" + lastUpdated
                + ", lastUpdatedSource=" + lastUpdatedSource
                + '}';
    }

    public static class DeletedProduct {

        @JsonProperty
        private String productId;

        @JsonProperty
        private String status;

        public String getProductId() {
            return productId;
        }

        public void setProductId(String productId) {
            this.productId = productId;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }


        @Override
        public String toString() {
            return "{"
                    + "productId=" + productId
                    + ", status=" + status
                    + '}';
        }

    }
}
