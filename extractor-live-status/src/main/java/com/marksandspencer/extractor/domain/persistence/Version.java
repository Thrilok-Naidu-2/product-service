package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.mongodb.core.index.Indexed;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class Version {

    private Integer version;

    private Barcodes barcodes;

    public Integer getVersion() {
        return version;
    }

    public void setVersion(final Integer version) {
        this.version = version;
    }

    public Barcodes getBarcodes() {
        return barcodes;
    }

    public void setBarcodes(final Barcodes barcodes) {
        this.barcodes = barcodes;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        Version version1 = (Version) o;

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
        return new ToStringBuilder(this)
                .append("version", version)
                .append("barcodes", barcodes)
                .toString();
    }

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public static class Barcodes {

        @Indexed(name = "shortCode_1")
        @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
        private List<String> shortCode;

        @Indexed(name = "ean13_1")
        @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
        private List<String> ean13;

        @Indexed(name = "ean8_1")
        @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
        private List<String> ean8;

        @Indexed(name = "upc_1")
        @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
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
        public boolean equals(Object o) {
            if (this == o) return true;

            if (o == null || getClass() != o.getClass()) return false;

            Barcodes barcodes = (Barcodes) o;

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

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public static class ComparativePricing {

        private Double value;

        private String unitsOfComparison;

        public Double getValue() {
            return value;
        }

        public void setValue(Double value) {
            this.value = value;
        }

        public String getUnitsOfComparison() {
            return unitsOfComparison;
        }

        public void setUnitsOfComparison(String unitsOfComparison) {
            this.unitsOfComparison = unitsOfComparison;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;

            if (o == null || getClass() != o.getClass()) return false;

            ComparativePricing that = (ComparativePricing) o;

            return new EqualsBuilder()
                    .append(value, that.value)
                    .append(unitsOfComparison, that.unitsOfComparison)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(value)
                    .append(unitsOfComparison)
                    .toHashCode();
        }

        @Override
        public String toString() {
            return "ComparativePricing{"
                    + "value=" + value
                    + ", unitsOfComparison='" + unitsOfComparison + '\''
                    + '}';
        }
    }

}