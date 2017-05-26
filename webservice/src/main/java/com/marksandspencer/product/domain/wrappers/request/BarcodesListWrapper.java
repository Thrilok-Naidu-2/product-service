package com.marksandspencer.product.domain.wrappers.request;



import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "barcodes"
        })
@XmlType(propOrder = {
        "barcode"
        })
@XmlRootElement(name = "barcodes")
public class BarcodesListWrapper implements SearchableValues {
    private final String SEARCH_ATTRIBUTE = "barcodes";

    @JsonProperty("barcodes")
    private List<String> barcode;

    public List<String> getBarcode() {
        return barcode;
    }

    public void setBarcode(final List<String> barcode) {
        this.barcode = barcode;
    }

    public String getSearchAttribute() {
        return SEARCH_ATTRIBUTE;
    }

    public List<String> getSearchValues() {
        return getBarcode();
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final BarcodesListWrapper that = (BarcodesListWrapper) o;

        return new EqualsBuilder()
                .append(barcode, that.barcode)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(barcode)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "Barcodes{"
                + "barcode="
                + barcode
                + '}';
    }
}