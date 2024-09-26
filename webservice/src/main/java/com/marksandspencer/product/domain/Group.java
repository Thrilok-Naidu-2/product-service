package com.marksandspencer.product.domain;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import java.io.IOException;
import java.util.List;

/**
 * A set of product IDs, or grouped product IDs, grouped by an attribute.
 */
@JsonSerialize(using = Group.CustomSerializer.class)
public class Group {
    /**
     * The group of these product IDs.
     * The custom serializer for this class essentially plugs in a @JsonProperty(groupName) here.
     */
    private String group;

    /**
     * Any nested groups that may come under this group.
     * The custom serializer for this class essentially plugs in a @JsonProperty(nestedGroupName) here.
     */
    private List<Group> nestedGroups;

    /**
     * All product IDs for products that are sorted into this group.
     * Empty, at the current stage, if there are nested groups under this group.
     */
    private List<String> productIds;

    /**
     * The name of the group the product IDs are sorted into.
     * Used in serialization.
     */
    private String grouping;

    /**
     * The name of the nested group the product IDs are sorted into.
     * Used in serialization.
     */
    private String nestedGrouping;

    public Group() {
    }

    public Group(final String group, final String grouping) {
        this.group = group;
        this.grouping = grouping;
    }

    public String getGroup() {
        return group;
    }

    public void setGroup(final String group) {
        this.group = group;
    }

    public List<Group> getNestedGroups() {
        return nestedGroups;
    }

    public void setNestedGroups(final List<Group> nestedGroups) {
        this.nestedGroups = nestedGroups;
    }

    public List<String> getProductIds() {
        return productIds;
    }

    public void setProductIds(final List<String> productIds) {
        this.productIds = productIds;
    }

    public String getGrouping() {
        return grouping;
    }

    public void setGrouping(final String grouping) {
        this.grouping = grouping;
    }

    public String getNestedGrouping() {
        return nestedGrouping;
    }

    public void setNestedGrouping(final String nestedGrouping) {
        this.nestedGrouping = nestedGrouping;
    }

    @Override
    public String toString() {
        return "Group{"
                + "group=" + group
                + "nestedGroups=" + nestedGroups
                + "productIds=" + productIds
                + "grouping=" + grouping
                + "nestedGrouping=" + nestedGrouping
                + '}';
    }

    public static class CustomSerializer extends JsonSerializer<Object> {
        public void serialize(final Object value, final JsonGenerator jgen, final SerializerProvider provider) throws IOException {
            if (value instanceof Group) {
                final Group o = (Group) value;
                jgen.writeStartObject();

                // use the value of group name as the label for the group these product IDs are in
                jgen.writeObjectField(o.getGrouping(), o.getGroup());
                // if we have nested groups, use that nested group's name as the label
                // otherwise we can just display the product IDs in this group
                final String arrayFieldName = o.getNestedGroups() == null ? "productIds" : o.getNestedGrouping();
                jgen.writeArrayFieldStart(arrayFieldName);
                if (o.getNestedGroups() == null) {
                    for (String productId : o.getProductIds()) {
                        jgen.writeObject(productId);
                    }
                } else {
                    for (Group group : o.getNestedGroups()) {
                        jgen.writeObject(group);
                    }
                }
                jgen.writeEndArray();
                jgen.writeEndObject();
            }
        }
    }
}
