package com.marksandspencer.dataextract.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class Customs {

    @JsonProperty
    private String commodityCode;

    @JsonProperty
    private List<Tariffs> tariffs;

    public String getCommodityCode() {
        return commodityCode;
    }

    public void setCommodityCode(final String commodityCode) {
        this.commodityCode = commodityCode;
    }

    public List<Tariffs> getTariffs() {
        return tariffs;
    }

    public void setTariffs(List<Tariffs> tariffs) {
        this.tariffs = tariffs;
    }

    @Override
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        final Customs customs = (Customs) object;

        return new EqualsBuilder()
                .append(commodityCode, customs.commodityCode)
                .append(tariffs, customs.tariffs)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(commodityCode)
                .append(tariffs)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "Customs{"
                + "commodityCode='" + commodityCode + '\''
                + "tariffs='" + tariffs + '\''
                + '}';
    }

}
