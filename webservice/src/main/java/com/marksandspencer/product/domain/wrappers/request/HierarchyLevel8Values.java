package com.marksandspencer.product.domain.wrappers.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "hierarchyLevel8"
        })
@XmlType(propOrder = {
        "hierarchyLevel8"
        })
@XmlRootElement(name = "products")
public class HierarchyLevel8Values implements SearchableValues {
    private final String searchAttribute = "hierarchyLevel8";

    @JsonProperty("hierarchyLevel8")
    private List<String> hierarchyLevel8;

    public List<String> getHierarchyLevel8() {
        return hierarchyLevel8;
    }

    public void setHierarchyLevel8(final List<String> hierarchyLevel8) {
        this.hierarchyLevel8 = hierarchyLevel8;
    }

    public String getSearchAttribute() {
        return searchAttribute;
    }

    public List<String> getSearchValues() {
        return getHierarchyLevel8();
    }

    @Override
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        final HierarchyLevel8Values that = (HierarchyLevel8Values) object;

        return new EqualsBuilder()
                .append(hierarchyLevel8, that.hierarchyLevel8)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(hierarchyLevel8)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "HierarchyLevel8Values{"
                + "hierarchyLevel8="
                + hierarchyLevel8
                + '}';
    }
}