package com.marksandspencer.product.domain.wrappers.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "itemId"
        })
@XmlType(propOrder = {
        "itemId"
        })
@XmlRootElement(name = "products")
public class ItemIds implements SearchableValues {
    private final String SEARCH_ATTRIBUTE = "itemId";

    @JsonProperty("itemId")
    private List<String> itemId;

    public List<String> getItemId() {
        return itemId;
    }

    public void setItemId(final List<String> itemId) {
        this.itemId = itemId;
    }

    public String getSearchAttribute() {
        return SEARCH_ATTRIBUTE;
    }

    public List<String> getSearchValues() {
        return getItemId();
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final ItemIds that = (ItemIds) o;

        return new EqualsBuilder()
                .append(itemId, that.itemId)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(itemId)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "ItemIds{"
                + "itemId="
                + itemId
                + '}';
    }
}