package com.marksandspencer.dataextract.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.util.List;
import java.util.Objects;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "function",
        "countryCode",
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

    @JsonProperty("recordTypeDescription")
    @JsonPropertyDescription("Description of each Tariff Type For eg:Commodity Data of a UPC by Country Mapped from I0016/ArticleHeader.Article.TariffType/RecordTypeDescription")
    private String recordTypeDescription;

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

    public String getRecordTypeDescription() {
        return recordTypeDescription;
    }

    public void setRecordTypeDescription(String recordTypeDescription) {
        this.recordTypeDescription = recordTypeDescription;
    }

    public List<Tariff> getTariff() {
        return tariff;
    }

    public void setTariff(List<Tariff> tariff) {
        this.tariff = tariff;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || getClass() != object.getClass()) {
            return false;
        }
        Tariffs tariffs = (Tariffs) object;
        return Objects.equals(function, tariffs.function)
                && Objects.equals(countryCode, tariffs.countryCode)
                && Objects.equals(recordTypeDescription, tariffs.recordTypeDescription)
                && Objects.equals(tariff, tariffs.tariff);
    }

    @Override
    public int hashCode() {
        return Objects.hash(function, countryCode, recordTypeDescription, tariff);
    }

    @Override
    public String toString() {
        return "Tariffs{"
                + "function='" + function + '\''
                + ", countryCode='" + countryCode + '\''
                + ", recordTypeDescription=" + recordTypeDescription
                + ", tariff=" + tariff
                + '}';
    }
}