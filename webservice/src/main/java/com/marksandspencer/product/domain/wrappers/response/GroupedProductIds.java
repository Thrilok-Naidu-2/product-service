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

    private List<GroupedProductIds> nestedGroups;

    private List<String> productIds;

    private String groupName;

    private String nestedGroupName;

    public GroupedProductIds() {
    }

    public String getGroup() {
        return group;
    }

    public void setGroup(final String group) {
        this.group = group;
    }

    public List<GroupedProductIds> getNestedGroups() {
        return nestedGroups;
    }

    public void setNestedGroups(final List<GroupedProductIds> nestedGroups) {
        this.nestedGroups = nestedGroups;
    }

    public List<String> getProductIds() {
        return productIds;
    }

    public void setProductIds(final List<String> productIds) {
        this.productIds = productIds;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(final String groupName) {
        this.groupName = groupName;
    }

    public String getNestedGroupName() {
        return nestedGroupName;
    }

    public void setNestedGroupName(final String nestedGroupName) {
        this.nestedGroupName = nestedGroupName;
    }

    @Override
    public String toString() {
        return "GroupedProductIds{"
                + "group=" + group
                + "nestedGroups=" + nestedGroups
                + "productIds=" + productIds
                + "groupName=" + groupName
                + "nestedGroupName=" + nestedGroupName
                + '}';
    }

    public static class CustomSerializer extends JsonSerializer<Object> {
        public void serialize(final Object value, final JsonGenerator jgen, final SerializerProvider provider) throws IOException {
            if (value instanceof GroupedProductIds) {
                final GroupedProductIds o = (GroupedProductIds) value;
                jgen.writeStartObject();

                jgen.writeObjectField(o.getGroupName(), o.getGroup());
                final String arrayFieldName = o.getNestedGroups() == null ? "productIds" : o.getNestedGroupName();
                jgen.writeArrayFieldStart(arrayFieldName);
                if (o.getNestedGroups() == null) {
                    for (String e : o.getProductIds()) {
                        jgen.writeObject(e);
                    }
                } else {
                    for (GroupedProductIds e : o.getNestedGroups()) {
                        jgen.writeObject(e);
                    }
                }
                jgen.writeEndArray();
                jgen.writeEndObject();
            }
        }
    }
}
