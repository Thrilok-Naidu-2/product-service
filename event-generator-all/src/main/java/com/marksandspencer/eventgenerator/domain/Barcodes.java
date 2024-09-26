package com.marksandspencer.eventgenerator.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;


public class Barcodes {
    /**
     * The UPC is set with only 8 digits.
     */
    @JsonProperty(value = "UPC")
    private String upc;

    /**
     * The EAN13 is set with only 13 digits.
     */
    @JsonProperty(value = "EAN13")
    private String ean13;

    @JsonProperty(value = "EAN8")
    private String ean8;

    @JsonProperty(value = "SHORTCODE")
    private String shortCode;

    @JsonProperty(value = "UPCA")
    private String upcA;

    public String getUpc() {
        return upc;
    }

    public void setUpc(final String upc) {
        this.upc = upc;
    }

    public String getEan8() {
        return ean8;
    }

    public void setEan8(final String ean8) {
        this.ean8 = ean8;
    }

    public String getEan13() {
        return ean13;
    }

    public void setEan13(final String ean13) {
        this.ean13 = ean13;
    }

    public String getShortCode() {
        return shortCode;
    }

    public void setShortCode(final String shortCode) {
        this.shortCode = shortCode;
    }

    public String getUpcA() {
        return upcA;
    }

    public void setUpcA(String upcA) {
        this.upcA = upcA;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("upc", upc)
                .append("ean13", ean13)
                .append("ean8", ean8)
                .append("shortCode", shortCode)
                .append("upcA", upcA)
                .toString();
    }

    @Override
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        final Barcodes barcode = (Barcodes) object;

        return new EqualsBuilder()
                .append(upc, barcode.upc)
                .append(ean8, barcode.ean8)
                .append(ean13, barcode.ean13)
                .append(shortCode, barcode.shortCode)
                .append(upcA, barcode.upcA)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(upc)
                .append(ean8)
                .append(ean13)
                .append(shortCode)
                .append(upcA)
                .toHashCode();
    }
}

