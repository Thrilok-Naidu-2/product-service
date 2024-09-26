package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class Version {

    @Schema(description = "Defines version of the consumable product in case multiple versions are available. For foods in the default version 0 copy the record where repStartDate =< current date, and repStartDate is the nearest to currentDate to be a Version 0 record.")
    private Integer version;

    @Schema(description = "A product may have multiple barcodes. The length of the barcode is determined by the barcode category. Mapping  is from I0016/ArticleHeader/Article/UOM/EAN/IntlArticleNo where UOM.UoM = Article.BaseUoM.")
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

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        Version version1 = (Version) object;

        return new EqualsBuilder()
                .append(version, version1.version)
                .append(barcodes, version1.barcodes)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(version)
                .append(barcodes)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "Version{"
                + "version=" + version
                + ", barcodes=" + barcodes
                + '}';
    }

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public static class Barcodes {

        @Schema(description = "Defines the type of barcode - EAN8, EAN13, UPC. Mapping  is from I0016/ArticleHeader/Article/UoM/EAN/IntlArticleNoCat where UoM is the baseUoM. Z3 is Short Code")
        private List<String> shortCode;

        @Schema(description = "Defines the type of barcode - EAN8, EAN13, UPC. Mapping  is from I0016/ArticleHeader/Article/UOM/EAN/IntlArticleNoCat where UoM is the baseUoM. Z4, Z5, Z6, Z7, Z8, ZE, ZI are EAN 13")
        private List<String> ean13;

        @Schema(description = "Defines the type of barcode - EAN8, EAN13, UPC. Mapping  is from I0016/ArticleHeader/Article/UOM/EAN/IntlArticleNoCat where UoM is the baseUoM. ZB, ZC are EAN 8")
        private List<String> ean8;

        @Schema(description = "Defines the UPC. Mapping is from I0016/ArticleHeader/Article/UOM/EAN.IntlArticleNo when I0016/ArticleHeader/Article/UOM/EAN. IntlArticleNoCat is one of Z1, Z2, Z9, ZA, ZF.")
        private List<String> upc;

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

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }

            if (object == null || getClass() != object.getClass()) {
                return false;
            }

            Barcodes barcodes = (Barcodes) object;

            return new EqualsBuilder()
                    .append(shortCode, barcodes.shortCode)
                    .append(ean13, barcodes.ean13)
                    .append(ean8, barcodes.ean8)
                    .append(upc, barcodes.upc)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(shortCode)
                    .append(ean13)
                    .append(ean8)
                    .append(upc)
                    .toHashCode();
        }

        @Override
        public String toString() {
            return "Barcodes{"
                    + "shortCode=" + shortCode
                    + ", ean13=" + ean13
                    + ", ean8=" + ean8
                    + ", upc=" + upc
                    + '}';
        }
    }

}