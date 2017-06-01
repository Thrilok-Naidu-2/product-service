package com.marksandspencer.product.domain.wrappers.response;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import java.io.IOException;
import java.util.List;

@JsonSerialize(using = GroupedProductIdsWrapper.CustomSerializer.class)
public class GroupedProductIdsWrapper {

    private String group;

    private List<GroupedProductIds> groupedProductIds;

    private String groupName;

    public GroupedProductIdsWrapper() {
    }

    public String getGroup() {
        return group;
    }

    public void setGroup(final String group) {
        this.group = group;
    }

    public List<GroupedProductIds> getGroupedProductIds() {
        return groupedProductIds;
    }

    public void setGroupedProductIds(final GroupedProductIds productIds) {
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
        return "GroupedProductIdsWrapper{"
                + "group=" + group
                + "groupedProductIds" + groupedProductIds
                + "groupName=" + groupName
                + '}';
    }

    public static class CustomSerializer extends JsonSerializer<Object> {
        public void serialize(final Object value, final JsonGenerator jgen, final SerializerProvider provider) throws IOException {
            if (value instanceof GroupedProductIdsWrapper) {
                final GroupedProductIdsWrapper o = (GroupedProductIdsWrapper) value;
                jgen.writeStartObject();

                jgen.writeObjectField(o.getGroupName(), o.getGroup());
                jgen.writeArrayFieldStart("colourCodes");
                for (GroupedProductIds e : o.getGroupedProductIds()) {
                    jgen.writeObject(e);
                }
                jgen.writeEndArray();
                jgen.writeEndObject();
            }
        }
    }
}
