package com.marksandspencer.extractor.domain.event;

import com.marksandspencer.extractor.domain.persistence.ProductEnums;

import java.util.List;

public class ProductChangeEventData {

    private String productId;

    private ProductEnums.AssortmentListType assortmentListType;

    private List<ProductEnums.ChangedField> changedFields;

    private List<Change> changes;

    private String schemaRef;

    public static class Change {

        private String href;

        private String oldValue;

        private String newValue;

        public String getHref() {
            return href;
        }

        public void setHref(String href) {
            this.href = href;
        }

        public String getOldValue() {
            return oldValue;
        }

        public void setOldValue(String oldValue) {
            this.oldValue = oldValue;
        }

        public String getNewValue() {
            return newValue;
        }

        public void setNewValue(String newValue) {
            this.newValue = newValue;
        }

    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public ProductEnums.AssortmentListType getAssortmentListType() {
        return assortmentListType;
    }

    public void setAssortmentListType(final ProductEnums.AssortmentListType assortmentListType) {
        this.assortmentListType = assortmentListType;
    }

    public List<ProductEnums.ChangedField> getChangedFields() {
        return changedFields;
    }

    public void setChangedFields(List<ProductEnums.ChangedField> changedFields) {
        this.changedFields = changedFields;
    }

    public List<Change> getChanges() {
        return changes;
    }

    public void setChanges(List<Change> changes) {
        this.changes = changes;
    }

    public String getSchemaRef() {
        return schemaRef;
    }

    public void setSchemaRef(String schemaRef) {
        this.schemaRef = schemaRef;
    }

    public ProductChangeEventData(String productId, ProductEnums.AssortmentListType assortmentListType, String schemaRef) {
        this.productId = productId;
        this.assortmentListType = assortmentListType;
        this.schemaRef = schemaRef;
    }

    // TODO: Add idoc
}
