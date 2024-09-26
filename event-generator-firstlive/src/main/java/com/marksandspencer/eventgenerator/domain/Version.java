package com.marksandspencer.eventgenerator.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class Version {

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

        private List<String> shortCode;

        private List<String> ean13;

        private List<String> ean8;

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
            return new ToStringBuilder(this)
                    .append("shortCode", shortCode)
                    .append("ean13", ean13)
                    .append("ean8", ean8)
                    .append("upc", upc)
                    .toString();
        }
    }

}