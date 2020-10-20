package com.marksandspencer.dataextract.domain;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.marksandspencer.dataextract.enums.RecordTypeEnum;
import com.marksandspencer.dataextract.enums.RecordTypeDescriptionEnum;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "function",
        "countryCode",
        "recordType",
        "recordTypeDescription",
        "tariff"
        })
public class Tariffs {

    @JsonProperty("function")
    @JsonPropertyDescription("Function of Tariff Code Mapped from I0016/ArticleHeader.Article.TariffType/Function")
    private String function;

    @JsonProperty("countryCode")
    @JsonPropertyDescription("Country for which Tariff code are maintained")
    private String countryCode;

    @JsonProperty("recordType")
    @JsonPropertyDescription("Tariff belongs to COMMODITY CODE - International agreed code for classifying a product")
    private RecordTypeEnum recordTypeEnum;

    @JsonProperty("recordTypeDescription")
    @JsonPropertyDescription("Description of each Tariff Type For eg:Commodity Data of a UPC by Country Mapped from I0016/ArticleHeader.Article.TariffType/RecordTypeDescription")
    private RecordTypeDescriptionEnum recordTypeDescriptionEnum;

    @JsonProperty("tariff")
    @JsonPropertyDescription("TariffCode indicates the actual commodity code Mapped from I0016/ArticleHeader.Article.TariffType/tariffCode ")
    private List<Tariff> tariff;

    public String getFunction() {
        return function;
    }

    public void setFunction(String function) {
        this.function = function;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
    }

    public RecordTypeEnum getRecordTypeEnum() {
        return recordTypeEnum;
    }

    public void setRecordTypeEnum(RecordTypeEnum recordTypeEnum) {
        this.recordTypeEnum = recordTypeEnum;
    }

    public RecordTypeDescriptionEnum getRecordTypeDescriptionEnum() {
        return recordTypeDescriptionEnum;
    }

    public void setRecordTypeDescriptionEnum(RecordTypeDescriptionEnum recordTypeDescriptionEnum) {
        this.recordTypeDescriptionEnum = recordTypeDescriptionEnum;
    }

    public List<Tariff> getTariff() {
        return tariff;
    }

    public void setTariff(List<Tariff> tariff) {
        this.tariff = tariff;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Tariffs tariffs = (Tariffs) o;
        return Objects.equals(function, tariffs.function)
                && Objects.equals(countryCode, tariffs.countryCode)
                && recordTypeEnum == tariffs.recordTypeEnum
                && recordTypeDescriptionEnum == tariffs.recordTypeDescriptionEnum
                && Objects.equals(tariff, tariffs.tariff);
    }

    @Override
    public int hashCode() {
        return Objects.hash(function, countryCode, recordTypeEnum, recordTypeDescriptionEnum, tariff);
    }

    @Override
    public String toString() {
        return "Tariffs{"
                + "function='" + function + '\''
                + ", countryCode='" + countryCode + '\''
                + ", recordTypeEnum=" + recordTypeEnum
                + ", recordTypeDescriptionEnum=" + recordTypeDescriptionEnum
                + ", tariff=" + tariff
                + '}';
    }
}