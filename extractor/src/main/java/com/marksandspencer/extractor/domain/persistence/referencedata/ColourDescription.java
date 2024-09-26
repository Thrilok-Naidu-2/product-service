package com.marksandspencer.extractor.domain.persistence.referencedata;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

public class ColourDescription {

    private String language;

    private String description;

    private String id;

    public ColourDescription() {
    }

    public ColourDescription(final String language, final String description, final String id) {
        this.language = language;
        this.description = description;
        this.id = id;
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

    public String getId() {
        return id;
    }

    public void setId(final String id) {
        this.id = id;
    }

    @Override
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        final ColourDescription that = (ColourDescription) object;

        return new EqualsBuilder()
                .append(language, that.language)
                .append(description, that.description)
                .append(id, that.id)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(language)
                .append(description)
                .append(id)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("language", language)
                .append("description", description)
                .append("id", id)
                .toString();
    }
}
