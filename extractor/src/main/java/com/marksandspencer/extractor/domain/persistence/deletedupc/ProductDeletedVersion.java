package com.marksandspencer.extractor.domain.persistence.deletedupc;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class ProductDeletedVersion {

    private Integer version;

    private Barcodes barcodes;

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public Barcodes getBarcodes() {
        return barcodes;
    }

    public void setBarcodes(Barcodes barcodes) {
        this.barcodes = barcodes;
    }

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public static class Barcodes {

        @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
        private List<String> shortCode;

        @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
        private List<String> ean13;

        @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
        private List<String> ean8;

        @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
        private List<String> upc;

        @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
        private List<String> upcA;

        public List<String> getShortCode() {
            return shortCode;
        }

        public void setShortCode(List<String> shortCode) {
            this.shortCode = shortCode;
        }

        public List<String> getEan13() {
            return ean13;
        }

        public void setEan13(List<String> ean13) {
            this.ean13 = ean13;
        }

        public List<String> getEan8() {
            return ean8;
        }

        public void setEan8(List<String> ean8) {
            this.ean8 = ean8;
        }

        public List<String> getUpc() {
            return upc;
        }

        public void setUpc(List<String> upc) {
            this.upc = upc;
        }

        public List<String> getUpcA() {
            return upcA;
        }

        public void setUpcA(List<String> upcA) {
            this.upcA = upcA;
        }
    }
}