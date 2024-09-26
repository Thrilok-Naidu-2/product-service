package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.List;


/**
 * Class for the Colour object which is a new view  that holds attributes for Product Colour.
 */

@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
public class Colour {

    @JsonProperty
    @Schema(description = "Defines which colour chart is used MandS, Pantone")
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private ProductEnums.ColourChart chart;

    @JsonProperty
    @Schema(description = "Colour code ID. For MandS mapping I0016/ArticleHeader/Article/ColourCode")
    private String code;

    @JsonProperty
    @Schema(description = "Enables multi-lingual descriptions")
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<ColourDescription> descriptions;

    public ProductEnums.ColourChart getChart() {
        return chart;
    }

    public void setChart(ProductEnums.ColourChart chart) {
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
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        Colour colour = (Colour) object;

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

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("chart", chart)
                .append("code", code)
                .append("descriptions", descriptions)
                .toString();
    }
}
