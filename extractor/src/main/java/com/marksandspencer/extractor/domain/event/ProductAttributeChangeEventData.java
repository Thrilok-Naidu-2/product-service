package com.marksandspencer.extractor.domain.event;

import com.marksandspencer.extractor.domain.event.EventTypeEnum;
import com.marksandspencer.extractor.domain.persistence.ProductEnums;

public class ProductAttributeChangeEventData {

    private String productid;

    private String assortmentlisttype;

    private String changedfield;

    private String oldvalue;

    private String newvalue;

    private String changetype;

    public ProductAttributeChangeEventData(String productid, ProductEnums.AssortmentListType assortmentlisttype, String changedfield, EventTypeEnum changetype) {
        this.productid = productid;
        this.assortmentlisttype = assortmentlisttype.value();
        this.changedfield = changedfield;
        this.changetype = changetype.value();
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

    public void setAssortmentlisttype(ProductEnums.AssortmentListType assortmentlisttype) {
        this.assortmentlisttype = assortmentlisttype.value();
    }

    public String getChangedfield() {
        return changedfield;
    }

    public void setChangedfield(String changedfield) {
        this.changedfield = changedfield;
    }

    public String getOldvalue() {
        return oldvalue;
    }

    public void setOldvalue(String oldvalue) {
        this.oldvalue = oldvalue;
    }

    public String getNewvalue() {
        return newvalue;
    }

    public void setNewvalue(String newvalue) {
        this.newvalue = newvalue;
    }

    public String getChangetype() {
        return changetype;
    }

    public void setChangetype(EventTypeEnum changetype) {
        this.changetype = changetype.value();
    }

    @Override
    public String toString() {
        return "ProductAttributeChangeEventData{"
                + "productid='" + productid + '\''
                + ", assortmentlisttype='" + assortmentlisttype + '\''
                + ", changedfield='" + changedfield + '\''
                + ", oldvalue='" + oldvalue + '\''
                + ", newvalue='" + newvalue + '\''
                + ", changetype='" + changetype + '\''
                + '}';
    }
}
