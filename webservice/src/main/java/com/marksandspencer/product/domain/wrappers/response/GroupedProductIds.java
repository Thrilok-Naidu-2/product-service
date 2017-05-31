package com.marksandspencer.product.domain.wrappers.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder( {
        "groupName"
        })
@JsonRootName(value = "groupName")
public class GroupedProductIds {

    @JsonProperty("groupName")
    private List<GroupedProductId> groupedProductIds;

    public GroupedProductIds() {
    }

    public GroupedProductIds(final List<GroupedProductId> groupedProductIds) {
        this.groupedProductIds = groupedProductIds;
    }

    public List<GroupedProductId> getGroupedProductIds() {
        return groupedProductIds;
    }

    public void setGroupedProductIds(final List<GroupedProductId> groupedProductId) {
        this.groupedProductIds = groupedProductIds;
    }

    @Override
    public String toString() {
        return "GroupedProductIds{"
                + "groupedProductIds=" + groupedProductIds
                + '}';
    }
}
