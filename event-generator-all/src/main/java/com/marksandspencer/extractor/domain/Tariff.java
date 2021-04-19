package com.marksandspencer.extractor.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.extractor.utils.CustomLocalDateEpochDeserializer;
import com.marksandspencer.extractor.utils.CustomLocalDateIso1Serializer;
//import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.time.LocalDate;

public class Tariff {

    @JsonProperty
    @JsonDeserialize(using = CustomLocalDateEpochDeserializer.class)
    @JsonSerialize(using = CustomLocalDateIso1Serializer.class)
    private LocalDate startDate;

    @JsonProperty
    @JsonDeserialize(using = CustomLocalDateEpochDeserializer.class)
    @JsonSerialize(using = CustomLocalDateIso1Serializer.class)
    private LocalDate endDate;

    @JsonProperty
    private String tariffCode;

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(final LocalDate startDate) {
        this.startDate = startDate;
    }

    public String getTariffCode() {
        return tariffCode;
    }

    public void setTariffCode(final String tariffCode) {
        this.tariffCode = tariffCode;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof Tariff)) {
            return false;
        }

        final Tariff tariff = (Tariff) o;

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
