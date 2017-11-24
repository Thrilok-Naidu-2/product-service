package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.List;

public class Tax {
    private String country;

    private OutputTax outputTax;

    private List<SplitTaxRate> splitTaxRate;

    private String inputTaxIndicator;

    private String agencyCode;

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public OutputTax getOutputTax() {
        return outputTax;
    }

    public void setOutputTax(OutputTax outputTax) {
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
                + ", outputTax=" + outputTax
                + ", splitTaxRate=" + splitTaxRate
                + ", inputTaxIndicator='" + inputTaxIndicator
                + '\'' + ", agencyCode='" + agencyCode
                + '\''
                + '}';
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class OutputTax {

        @JsonProperty("1")
        private OutputTaxType one;

        @JsonProperty("2")
        private OutputTaxType two;

        @JsonProperty("3")
        private OutputTaxType three;

        @JsonProperty("4")
        private OutputTaxType four;

        @JsonProperty("5")
        private OutputTaxType five;

        @JsonProperty("6")
        private OutputTaxType six;

        @JsonProperty("7")
        private OutputTaxType seven;

        public OutputTaxType getOne() {
            return one;
        }

        public void setOne(OutputTaxType one) {
            this.one = one;
        }

        public OutputTaxType getTwo() {
            return two;
        }

        public void setTwo(OutputTaxType two) {
            this.two = two;
        }

        public OutputTaxType getThree() {
            return three;
        }

        public void setThree(OutputTaxType three) {
            this.three = three;
        }

        public OutputTaxType getFour() {
            return four;
        }

        public void setFour(OutputTaxType four) {
            this.four = four;
        }

        public OutputTaxType getFive() {
            return five;
        }

        public void setFive(OutputTaxType five) {
            this.five = five;
        }

        public OutputTaxType getSix() {
            return six;
        }

        public void setSix(OutputTaxType six) {
            this.six = six;
        }

        public OutputTaxType getSeven() {
            return seven;
        }

        public void setSeven(OutputTaxType seven) {
            this.seven = seven;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;

            if (o == null || getClass() != o.getClass()) return false;

            OutputTax outputTax = (OutputTax) o;

            return new EqualsBuilder()
                    .append(one, outputTax.one)
                    .append(two, outputTax.two)
                    .append(three, outputTax.three)
                    .append(four, outputTax.four)
                    .append(five, outputTax.five)
                    .append(six, outputTax.six)
                    .append(seven, outputTax.seven)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(one)
                    .append(two)
                    .append(three)
                    .append(four)
                    .append(five)
                    .append(six)
                    .append(seven)
                    .toHashCode();
        }

        @Override
        public String toString() {
            return "OutputTax{"
                    + "one=" + one
                    + ", two=" + two
                    + ", three=" + three
                    + ", four=" + four
                    + ", five=" + five
                    + ", six=" + six
                    + ", seven=" + seven
                    + '}';
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class OutputTaxType {

        private String category;

        private String classification;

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

            OutputTaxType that = (OutputTaxType) o;

            return new EqualsBuilder()
                    .append(category, that.category)
                    .append(classification, that.classification)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(category)
                    .append(classification)
                    .toHashCode();
        }

        @Override
        public String toString() {
            return "OutputTaxType{"
                    + "category='" + category
                    + '\'' + ", classification='"
                    + classification + '\''
                    + '}';
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class SplitTaxRate {

        private String categoryValue;

        private String classificationValue;

        private double percentage;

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

        public double getPercentage() {
            return percentage;
        }

        public void setPercentage(double percentage) {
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
                    + "categoryValue='" + categoryValue
                    + '\'' + ", classificationValue='"
                    + classificationValue + '\''
                    + ", percentage=" + percentage
                    + '}';
        }
    }

}