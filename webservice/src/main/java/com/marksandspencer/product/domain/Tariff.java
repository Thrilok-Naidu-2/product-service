package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.time.LocalDate;

public class Tariff {

    @JsonProperty
    @Schema(description = "Validity Start date Mapped from I0016/ArticleHeader/Article/TariffType/TariffCode/StartDate in the format YYYY-MM-DD ")
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    private LocalDate startDate;

    @JsonProperty
    @Schema(description = "Validity End date Mapped from I0016/ArticleHeader/Article/TariffType/TariffCode/EndDate in the format YYYY-MM-DD ")
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    private LocalDate endDate;

    @JsonProperty
    @Schema(description = "\tTariffCode indicates the actual commodity code Mapped from I0016/ArticleHeader/Article/TariffType/TariffCode/TariffCode")
    private String tariffCode;

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(final LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(final LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getTariffCode() {
        return tariffCode;
    }

    public void setTariffCode(final String tariffCode) {
        this.tariffCode = tariffCode;
    }

    @Override
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof Tariff)) {
            return false;
        }

        final Tariff tariff = (Tariff) object;

        return new EqualsBuilder()
                .append(getStartDate(), tariff.getStartDate())
                .append(getEndDate(), tariff.getEndDate())
                .append(getTariffCode(), tariff.getTariffCode())
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(getStartDate())
                .append(getEndDate())
                .append(getTariffCode())
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("startDate", startDate)
                .append("endDate", endDate)
                .append("tariffCode", tariffCode)
                .toString();
    }
}