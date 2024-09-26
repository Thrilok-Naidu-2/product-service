package com.marksandspencer.extractor.domain.persistence.referencedata;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

public class AttributeValueDescription {

    private String language;

    private String description;

    public AttributeValueDescription() {
    }

    public AttributeValueDescription(final String language, final String description) {
        this.language = language;
        this.description = description;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(final String language) {
        this.language = language;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(final String description) {
        this.description = description;
    }

    @Override
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        final AttributeValueDescription that = (AttributeValueDescription) object;

        return new EqualsBuilder()
                .append(language, that.language)
                .append(description, that.description)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(language)
                .append(description)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("language", language)
                .append("description", description)
                .toString();
    }
}
