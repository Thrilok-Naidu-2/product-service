package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.List;

@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
public class Tax {

    @JsonProperty
    @Schema(description = "Country where tax rates apply ISO2. Tax rates apply per country")
    private String country;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<OutputTax> outputTax;

    @JsonProperty
    @Schema(description = "Used to define split tax rates")
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<SplitTaxRate> splitTaxRate;

    @JsonProperty
    @Schema(description = "Mapped from I0016/Header/Article/Tax/InputTaxInd for correct country")
    private String inputTaxIndicator;

    @JsonProperty
    @Schema(description = "Identifies the agency responsible for the tax code list, for example 96 (CA, Revenue Canada, Customs and Excise).")
    private String agencyCode;

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public List<Tax.OutputTax> getOutputTax() {
        return outputTax;
    }

    public void setOutputTax(final List<Tax.OutputTax> outputTax) {
        this.outputTax = outputTax;
    }

    public List<SplitTaxRate> getSplitTaxRate() {
        return splitTaxRate;
    }

    public void setSplitTaxRate(List<SplitTaxRate> splitTaxRate) {
        this.splitTaxRate = splitTaxRate;
    }

    public String getInputTaxIndicator() {
        return inputTaxIndicator;
    }

    public void setInputTaxIndicator(String inputTaxIndicator) {
        this.inputTaxIndicator = inputTaxIndicator;
    }

    public String getAgencyCode() {
        return agencyCode;
    }

    public void setAgencyCode(String agencyCode) {
        this.agencyCode = agencyCode;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        Tax tax = (Tax) object;

        return new EqualsBuilder()
                .append(country, tax.country)
                .append(outputTax, tax.outputTax)
                .append(splitTaxRate, tax.splitTaxRate)
                .append(inputTaxIndicator, tax.inputTaxIndicator)
                .append(agencyCode, tax.agencyCode)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(country)
                .append(outputTax)
                .append(splitTaxRate)
                .append(inputTaxIndicator)
                .append(agencyCode)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "Tax{"
                + "country='" + country + '\''
                + ", outputTax='" + outputTax + '\''
                + ", splitTaxRate='" + splitTaxRate + '\''
                + ", inputTaxIndicator='" + inputTaxIndicator + '\''
                + ", agencyCode='" + agencyCode + '\''
                + '}';
    }

    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    public static class OutputTax {

        @JsonProperty
        @Schema(description = "Reference number - Mapped from I0016/Header/Article/Tax/OutputTaxCategory*, where * is the reference number")
        private Integer outputTaxType;

        @JsonProperty
        @Schema(description = "Identification of the type of duty or tax or fee applicable to the trade item. This will vary by target market. http://www.gs1.org/gdsn/local-code-lists. Mapped from I0016/Header/Article/Tax/OutputTaxCat*, where * matches the number in the array")
        private String category;

        @JsonProperty
        @Schema(description = "Depicts the applicability of the tax rate or amount for a trade item for example zero, low or exempt. Multiple are used when setting up split tax rates. Mapped from I0016/Header/Article/Tax/OutputTaxClass*, where * matches the number in the array")
        private String classification;

        public Integer getOutputTaxType() {
            return outputTaxType;
        }

        public void setOutputTaxType(final Integer outputTaxType) {
            this.outputTaxType = outputTaxType;
        }

        public String getCategory() {
            return category;
        }

        public void setCategory(String category) {
            this.category = category;
        }

        public String getClassification() {
            return classification;
        }

        public void setClassification(String classification) {
            this.classification = classification;
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }

            if (object == null || getClass() != object.getClass()) {
                return false;
            }

            OutputTax outputTax = (OutputTax) object;

            return new EqualsBuilder()
                    .append(category, outputTax.outputTaxType)
                    .append(category, outputTax.category)
                    .append(classification, outputTax.classification)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(outputTaxType)
                    .append(category)
                    .append(classification)
                    .toHashCode();
        }

        @Override
        public String toString() {
            return "OutputTax{"
                    + "outputTaxType='" + outputTaxType + '\''
                    + ", category='" + category + '\''
                    + ", classification='"
                    + classification + '\''
                    + '}';
        }
    }

    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    public static class SplitTaxRate {

        @JsonProperty
        @Schema(description = "Mapped from I0016/Header/Article/Tax/SplitRateTax/TaxCategory for each instance")
        private String categoryValue;

        @JsonProperty
        @Schema(description = "Mapped from I0016/Header/Article/Tax/SplitRateTax/TaxClassification for each instance")
        private String classificationValue;

        @JsonProperty
        @Schema(description = "percentage of classification value that is used to calculate the splitrate tax. Mapped from I0016/Header/Article/Tax/SplitRateTax/ProductPercentage")
        private Double percentage;

        public String getCategoryValue() {
            return categoryValue;
        }

        public void setCategoryValue(String categoryValue) {
            this.categoryValue = categoryValue;
        }

        public String getClassificationValue() {
            return classificationValue;
        }

        public void setClassificationValue(String classificationValue) {
            this.classificationValue = classificationValue;
        }

        public Double getPercentage() {
            return percentage;
        }

        public void setPercentage(Double percentage) {
            this.percentage = percentage;
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }

            if (object == null || getClass() != object.getClass()) {
                return false;
            }

            SplitTaxRate that = (SplitTaxRate) object;

            return new EqualsBuilder()
                    .append(percentage, that.percentage)
                    .append(categoryValue, that.categoryValue)
                    .append(classificationValue, that.classificationValue)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(categoryValue)
                    .append(classificationValue)
                    .append(percentage)
                    .toHashCode();
        }

        @Override
        public String toString() {
            return "SplitTaxRate{"
                    + "categoryValue='" + categoryValue + '\''
                    + ", classificationValue='"
                    + classificationValue + '\''
                    + ", percentage='" + percentage + '\''
                    + '}';
        }
    }

}