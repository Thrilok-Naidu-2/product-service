package com.marksandspencer.product.domain.wrappers.response;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import java.io.IOException;
import java.util.List;

@JsonSerialize(using = GroupedProductIds.CustomSerializer.class)
public class GroupedProductIds {

    private String group;

    private List<GroupedProductIds> groups;

    private List<String> groupValues;

    private String groupName;

    public GroupedProductIds() {
    }

    public String getGroup() {
        return group;
    }

    public void setGroup(final String group) {
        this.group = group;
    }

    public List<GroupedProductIds> getGroups() {
        return groups;
    }

    public void setGroups(final List<GroupedProductIds> groups) {
        this.groups = groups;
    }

    public List<String> getGroupValues() {
        return groupValues;
    }

    public void setGroupValues(final List<String> groupValues) {
        this.groupValues = groupValues;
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
                + "group=" + group
                + "groups=" + groups
                + "groupValues=" + groupValues
                + "groupName=" + groupName
                + '}';
    }

    public static class CustomSerializer extends JsonSerializer<Object> {
        public void serialize(final Object value, final JsonGenerator jgen, final SerializerProvider provider) throws IOException {
            if (value instanceof GroupedProductIds) {
                final GroupedProductIds o = (GroupedProductIds) value;
                jgen.writeStartObject();

                jgen.writeObjectField(o.getGroupName(), o.getGroup());
                final String arrayFieldName = o.getGroups() == null ? "groupValues" : "colourCodes";
                jgen.writeArrayFieldStart(arrayFieldName);
                if (o.getGroups() == null) {
                    for (String e : o.getGroupValues()) {
                        jgen.writeObject(e);
                    }
                } else {
                    for (GroupedProductIds e : o.getGroups()) {
                        jgen.writeObject(e);
                    }
                }
                jgen.writeEndArray();
                jgen.writeEndObject();
            }
        }
    }
}
