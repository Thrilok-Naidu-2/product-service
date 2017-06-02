package com.marksandspencer.product.domain.wrappers.response;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.product.domain.GroupedProductIds;

import java.io.IOException;
import java.util.List;

/**
 * Wrapper for grouped product IDs.
 */
@JsonSerialize(using = GroupedProductIdsList.CustomSerializer.class)
public class GroupedProductIdsList {

    /**
     * The grouped product IDs.
     * The custom serializer for this class essentially plugs in a
     * @JsonProperty(groupName) here.
     */
    private List<GroupedProductIds> groupedProductIds;

    /**
     * The name of the top-level group the product IDs are sorted into.
     * Used in serialization.
     */
    private String groupName;

    public GroupedProductIdsList() {
    }

    public GroupedProductIdsList(final List<GroupedProductIds> groupedProductIds, final String groupName) {
        this.groupedProductIds = groupedProductIds;
        this.groupName = groupName;
    }

    public List<GroupedProductIds> getGroupedProductIds() {
        return groupedProductIds;
    }

    public void setGroupedProductIds(final List<GroupedProductIds> groupedProductIds) {
        this.groupedProductIds = groupedProductIds;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(final String groupName) {
        this.groupName = groupName;
    }

    @Override
    public String toString() {
        return "GroupedProductIdsList{"
                + "groupedProductIds=" + groupedProductIds
                + "groupName=" + groupName
                + '}';
    }

    public static class CustomSerializer extends JsonSerializer<Object> {
        public void serialize(final Object value, final JsonGenerator jgen, final SerializerProvider provider) throws IOException {
            if (value instanceof GroupedProductIdsList) {
                final GroupedProductIdsList o = (GroupedProductIdsList) value;
                jgen.writeStartObject();
                // labels the groupedProductIds field with the name given in groupName
                jgen.writeObjectField(o.getGroupName(), o.getGroupedProductIds());
                jgen.writeEndObject();
            }
        }
    }
}
