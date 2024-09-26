package com.marksandspencer.eventgenerator.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.marksandspencer.eventgenerator.domain.enums.ProductEnums;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class Description {

    @JsonProperty("textDescType")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private ProductEnums.TextDescType textDescType;

    @JsonProperty("textDesc")
    private String textDesc;

    @JsonProperty("textLanguage")
    private String textLanguage;


    @Override
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof Description)) {
            return false;
        }

        final Description that = (Description) object;

        if (getTextDescType() != that.getTextDescType()) {
            return false;
        }
        if (!getTextDesc().equals(that.getTextDesc())) {
            return false;
        }
        return getTextLanguage().equals(that.getTextLanguage());
    }

    @Override
    public int hashCode() {
        int result = getTextDescType().hashCode();
        result = 31 * result + getTextDesc().hashCode();
        result = 31 * result + getTextLanguage().hashCode();
        return result;
    }

    @Override
    public String toString() {
        return "Description{"
                + "textDescType="
                + textDescType
                + ", textDesc='" + textDesc + '\''
                + ", textLanguage='" + textLanguage + '\''
                + '}';
    }

    public ProductEnums.TextDescType getTextDescType() {
        return textDescType;
    }

    public void setTextDescType(ProductEnums.TextDescType textDescType) {
        this.textDescType = textDescType;
    }

    public String getTextDesc() {
        return textDesc;
    }

    public void setTextDesc(String textDesc) {
        this.textDesc = textDesc;
    }

    public String getTextLanguage() {
        return textLanguage;
    }

    public void setTextLanguage(String textLanguage) {
        this.textLanguage = textLanguage;
    }
}
