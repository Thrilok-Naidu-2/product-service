package com.marksandspencer.dataextract.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;

import java.time.LocalDate;
import java.util.Objects;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "startDate",
        "endDate",
        "tariffCode"
        })
public class Tariff {


    @JsonProperty("startDate")
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    @JsonPropertyDescription("Validity Start date Mapped from I0016/ArticleHeader.Article.TariffType/tariffCode/startDate ")
    private LocalDate startDate;

    @JsonProperty("endDate")
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    @JsonPropertyDescription("Validity End date Mapped from I0016/ArticleHeader.Article.TariffType/tariffCode/endDate ")
    private LocalDate endDate;

    @JsonProperty("tariffCode")
    @JsonPropertyDescription("\tTariffCode indicates the actual commodity code Mapped from I0016/ArticleHeader.Article.TariffType/tariffCode/tariffCode ")
    private String tariffCode;

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getTariffCode() {
        return tariffCode;
    }

    public void setTariffCode(String tariffCode) {
        this.tariffCode = tariffCode;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || getClass() != object.getClass()) {
            return false;
        }
        Tariff tariff = (Tariff) object;
        return Objects.equals(startDate, tariff.startDate)
                && Objects.equals(endDate, tariff.endDate)
                && Objects.equals(tariffCode, tariff.tariffCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(startDate, endDate, tariffCode);
    }

    @Override
    public String toString() {
        return "Tariff{"
                + "startDate='" + startDate + '\''
                + ", endDate='" + endDate + '\''
                + ", tariffCode='" + tariffCode + '\''
                + '}';
    }
}
