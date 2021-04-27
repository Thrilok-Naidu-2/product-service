package com.marksandspencer.extractor.domain.event;

import com.marksandspencer.extractor.domain.persistence.ProductEnums;

import java.util.List;

public class ProductChangeEventData {

    private String productid;

    private String assortmentlisttype;

    private List<String> changedfields;

    private List<Change> changes;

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

    public String getProductid() {
        return productid;
    }

    public void setProductid(String productid) {
        this.productid = productid;
    }

    public String getAssortmentlisttype() {
        return assortmentlisttype;
    }

    public void setAssortmentlisttype(String assortmentlisttype) {
        this.assortmentlisttype = assortmentlisttype;
    }

    public List<String> getChangedfield() {
        return changedfields;
    }

    public void setChangedfield(List<String> changedfields) {
        this.changedfields = changedfields;
    }

    public List<Change> getChanges() {
        return changes;
    }

    public void setChanges(List<Change> changes) {
        this.changes = changes;
    }

    public ProductChangeEventData(String productid, ProductEnums.AssortmentListType assortmentlisttype) {
        this.productid = productid;
        this.assortmentlisttype = assortmentlisttype.value();
    }

    // TODO: Add schemaref and idoc
}
