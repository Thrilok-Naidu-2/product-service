package com.marksandspencer.extractor.domain.event;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.marksandspencer.extractor.domain.persistence.BillOfMaterial;
import com.marksandspencer.extractor.domain.persistence.Supplier;
import com.marksandspencer.extractor.domain.persistence.Version;

import java.util.List;

@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
public class ProductChange {

    private List<BillOfMaterial> boms;

    private String status;

    private Customs customs;

    private List<Version> version;

    private List<Supplier> suppliers;

    public static class Customs {
        private String commodityCode;

        public String getCommodityCode() {
            return commodityCode;
        }

        public void setCommodityCode(String commodityCode) {
            this.commodityCode = commodityCode;
        }
    }

    public List<BillOfMaterial> getBoms() {
        return boms;
    }

    public void setBoms(List<BillOfMaterial> boms) {
        this.boms = boms;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Customs getCustoms() {
        return customs;
    }

    public void setCustoms(Customs customs) {
        this.customs = customs;
    }

    public List<Version> getVersion() {
        return version;
    }

    public void setVersion(List<Version> version) {
        this.version = version;
    }

    public List<Supplier> getSuppliers() {
        return suppliers;
    }

    public void setSuppliers(List<Supplier> suppliers) {
        this.suppliers = suppliers;
    }

}
