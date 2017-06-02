package com.marksandspencer.product.domain.wrappers.response;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import java.io.IOException;
import java.util.List;

/**
 * A set of product IDs, or grouped product IDs, grouped by an attribute.
 */
@JsonSerialize(using = GroupedProductIds.CustomSerializer.class)
public class GroupedProductIds {
    /**
     * The group of these product IDs.
     * The custom serializer for this class essentially plugs in a
     * @JsonProperty(groupName) here.
     */
    private String group;

    /**
     * Any nested groups that may come under this group.
     * The custom serializer for this class essentially plugs in a
     * @JsonProperty(nestedGroupName) here.
     */
    private List<GroupedProductIds> nestedGroups;

    /**
     * All product IDs for products that are sorted into this group.
     * Empty, at the current stage, if there are nested groups under this group.
     */
    private List<String> productIds;

    /**
     * The name of the group the product IDs are sorted into.
     * Used in serialization.
     */
    private String groupName;

    /**
     * The name of the nested group the product IDs are sorted into.
     * Used in serialization.
     */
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

                // use the value of group name as the label for the group these product IDs are in
                jgen.writeObjectField(o.getGroupName(), o.getGroup());
                // if we have nested groups, use that nested group's name as the label
                // otherwise we can just display the product IDs in this group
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
