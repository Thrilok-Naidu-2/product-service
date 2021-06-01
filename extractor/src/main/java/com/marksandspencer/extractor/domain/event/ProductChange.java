package com.marksandspencer.extractor.domain.event;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.marksandspencer.extractor.domain.persistence.BillOfMaterial;
import com.marksandspencer.extractor.domain.persistence.Supplier;
import com.marksandspencer.extractor.domain.persistence.Version;

import java.util.List;

@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
public class ProductChange {

    private List<BillOfMaterial> boms;

    private List<Version> version;

    private List<Supplier> suppliers;

    public List<BillOfMaterial> getBoms() {
        return boms;
    }

    public void setBoms(List<BillOfMaterial> boms) {
        this.boms = boms;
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
