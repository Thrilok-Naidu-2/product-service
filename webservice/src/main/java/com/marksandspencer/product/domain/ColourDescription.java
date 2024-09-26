package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
public class ColourDescription {

    @JsonProperty
    @Schema(description = "Colour Definition. Mapping I0022 W1RFNOD/W1RFOBJ/Z1MD_W1RFOBJT/OBJ_DESC, where Z1MD_CABNM/CHARTYP = 0 and Z1MD_CABNM/W1RFNOD/NODE_LEVEL = 02 and Z1MD_W1RFNOD/Z1MD_W1RFOBJ/OBJ_NAME = colourCode and "
            + "language (W1RFNOD/W1RFOBJ/Z1MD_W1RFOBJT/SPRAS = E) for EN (based of middleware table M030 table ). Else create extra description/lang combination")
    private String description;

    @JsonProperty
    @Schema(description = "Language ISO used for Communication or Description. Mapping LangKeyISO. based of middleware table M030 table")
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
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        ColourDescription that = (ColourDescription) object;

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
