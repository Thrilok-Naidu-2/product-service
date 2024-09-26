package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.List;

public class Tariffs {

    @JsonProperty
    @Schema(description = "Function of Tariff Code Mapped from I0016/ArticleHeader/Article/TariffType/Function")
    private String function;

    @JsonProperty
    @Schema(description = "Country for which Tariff code are maintained. 2 byte Country / group Code ‘GB’ or ‘EU’ Mapped from I0016/ArticleHeader/Article/TariffType/CountryCode")
    private String countryCode;

    @JsonProperty
    @Schema(description = "Description of each Tariff Type For eg:Commodity Data of a UPC by Country Mapped from I0016/ArticleHeader/Article/TariffType/RecordTypeDescription Tariff belongs to COMMODITY CODE - International agreed code for classifying a product’s trade status, "
            + "MEURSING code = An additional code for determining trade tariffs on sweets and biscuits,EXCISE DUTY CODE = Code for classifying the excise duty due on the product in importing country")
    private ProductEnums.RecordTypeDescription recordTypeDescription;

    @JsonProperty
    @Schema(description = "TariffCode indicates the actual commodity code Mapped from I0016/ArticleHeader/Article/TariffType/tariffCode ")
    private List<Tariff> tariff;

    public String getFunction() {
        return function;
    }

    public void setFunction(final String function) {
        this.function = function;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(final String countryCode) {
        this.countryCode = countryCode;
    }

    public ProductEnums.RecordTypeDescription getRecordTypeDescription() {
        return recordTypeDescription;
    }

    public void setRecordTypeDescription(final ProductEnums.RecordTypeDescription recordTypeDescription) {
        this.recordTypeDescription = recordTypeDescription;
    }

    public List<Tariff> getTariff() {
        return tariff;
    }

    public void setTariff(final List<Tariff> tariff) {
        this.tariff = tariff;
    }

    @Override
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof Tariffs)) {
            return false;
        }

        final Tariffs tariffs = (Tariffs) object;

        return new EqualsBuilder()
                .append(getFunction(), tariffs.getFunction())
                .append(getCountryCode(), tariffs.getCountryCode())
                .append(getRecordTypeDescription(), tariffs.getRecordTypeDescription())
                .append(getTariff(), tariffs.getTariff())
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(getFunction())
                .append(getCountryCode())
                .append(getRecordTypeDescription())
                .append(getTariff())
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("function", function)
                .append("countryCode", countryCode)
                .append("recordTypeDescription", recordTypeDescription)
                .append("tariff", tariff)
                .toString();
    }
}