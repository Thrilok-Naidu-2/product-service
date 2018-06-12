package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.List;

@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
public class Tax {

    @JsonProperty
    private String country;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<OutputTax> outputTax;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<SplitTaxRate> splitTaxRate;

    @JsonProperty
    private String inputTaxIndicator;

    @JsonProperty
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
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        Tax tax = (Tax) o;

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
        @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
        private Integer outputTaxType;

        @JsonProperty
        private String category;

        @JsonProperty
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
        public boolean equals(Object o) {
            if (this == o) return true;

            if (o == null || getClass() != o.getClass()) return false;

            OutputTax outputTax = (OutputTax) o;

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
        private String categoryValue;

        @JsonProperty
        private String classificationValue;

        @JsonProperty
        @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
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
        public boolean equals(Object o) {
            if (this == o) return true;

            if (o == null || getClass() != o.getClass()) return false;

            SplitTaxRate that = (SplitTaxRate) o;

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