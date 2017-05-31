package com.marksandspencer.product.domain.wrappers.response;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import java.io.IOException;
import java.util.List;

@JsonSerialize(using = GroupedProductIds.CustomSerializer.class)
public class GroupedProductIds {

    private List<GroupedProductId> groupedProductIds;

    private String groupName;

    public GroupedProductIds() {
    }

    public GroupedProductIds(final List<GroupedProductId> groupedProductIds, final String groupName) {
        this.groupedProductIds = groupedProductIds;
        this.groupName = groupName;
    }

    public List<GroupedProductId> getGroupedProductIds() {
        return groupedProductIds;
    }

    public void setGroupedProductIds(final List<GroupedProductId> groupedProductId) {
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
        return "GroupedProductIds{"
                + "groupedProductIds=" + groupedProductIds
                + "groupName=" + groupName
                + '}';
    }

    public static class CustomSerializer extends JsonSerializer<Object> {
        public void serialize(final Object value, final JsonGenerator jgen, final SerializerProvider provider) throws IOException {
            if (value instanceof GroupedProductIds) {
                final GroupedProductIds o = (GroupedProductIds) value;
                jgen.writeStartObject();
                jgen.writeObjectField(o.getGroupName(), o.getGroupedProductIds());
                jgen.writeEndObject();
            }
        }
    }
}
