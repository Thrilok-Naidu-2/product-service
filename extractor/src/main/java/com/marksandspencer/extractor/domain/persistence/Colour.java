package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.List;


/**
 * Class for the Colour object which is a new view that holds attributes for Product Colour.
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class Colour {

    private ProductEnums.Chart chart;

    private String code;

    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<ColourDescription> descriptions;

    public ProductEnums.Chart getChart() {
        return chart;
    }

    public void setChart(ProductEnums.Chart chart) {
        this.chart = chart;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public List<ColourDescription> getDescriptions() {
        return descriptions;
    }

    public void setDescriptions(List<ColourDescription> descriptions) {
        this.descriptions = descriptions;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        Colour colour = (Colour) o;

        return new EqualsBuilder()
                .append(chart, colour.chart)
                .append(code, colour.code)
                .append(descriptions, colour.descriptions)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(chart)
                .append(code)
                .append(descriptions)
                .toHashCode();
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ColourDescription {

        private String description;

        private String language;

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getLanguage() {
            return language;
        }

        public void setLanguage(String language) {
            this.language = language;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;

            if (o == null || getClass() != o.getClass()) return false;

            ColourDescription that = (ColourDescription) o;

            return new EqualsBuilder()
                    .append(description, that.description)
                    .append(language, that.language)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(description)
                    .append(language)
                    .toHashCode();
        }

        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("description", description)
                    .append("language", language)
                    .toString();
        }
    }


}
