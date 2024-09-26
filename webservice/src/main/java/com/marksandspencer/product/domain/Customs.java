package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.List;

@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
public class Customs {

    @JsonProperty
    @Schema(description = "The value for an associated import classification type.. CCN. Mapping I0016/Header/Article/CommodityCode")
    private String commodityCode;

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

    public void setTariffs(final List<Tariffs> tariffs) {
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
                .append(tariffs, customs.getTariffs())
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

