package com.marksandspencer.product.domain;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
public class ProductDescription {

    @JsonProperty
    @Schema(description = "Description of text type - i.e. package label, till receipt, ecom description. Mapping - based on segment used")
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private ProductEnums.TextDescType textDescType;

    @JsonProperty
    @Schema(description = "Mapping Desc in appropriate segment from I0016/ArticleHeader/Article/ArticleDescription/ArticleDesc")
    private String textDesc;

    @JsonProperty
    @Schema(description = "Language ISO used for Communication or Description. Mapping I0016/ArticleHeader/Article/ArticleDescription/LangKeyISO")
    private String textLanguage;

    public ProductEnums.TextDescType getTextDescType() {
        return textDescType;
    }

    public void setTextDescType(final ProductEnums.TextDescType textDescType) {
        this.textDescType = textDescType;
    }

    public String getTextDesc() {
        return textDesc;
    }

    public void setTextDesc(final String textDesc) {
        this.textDesc = textDesc;
    }

    @Override
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        final ProductDescription description = (ProductDescription) object;

        return new EqualsBuilder()
                .append(textDescType, description.textDescType)
                .append(textDesc, description.textDesc)
                .append(textLanguage, description.textLanguage)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(textDescType)
                .append(textDesc)
                .append(textLanguage)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "ProductDescription{"
                + "textDescType='" + textDescType + '\''
                + ", textDesc='" + textDesc + '\''
                + ", textLanguage='" + textLanguage + '\''
                + '}';
    }

    public String getTextLanguage() {
        return textLanguage;
    }

    public void setTextLanguage(final String textLanguage) {
        this.textLanguage = textLanguage;
    }
}

