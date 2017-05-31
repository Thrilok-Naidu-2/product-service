package com.marksandspencer.product.domain.wrappers.response;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import java.io.IOException;
import java.util.List;

@JsonSerialize(using = GroupedProductId.CustomSerializer.class)
public class GroupedProductId {

    private String group;

    private List<String> productIds;

    private String groupName;

    public GroupedProductId() {
    }

    public GroupedProductId(final UnnamedGroupedProductId unnamedGroupedProductId, final String groupName) {
        this.groupName = groupName;
        this.group = unnamedGroupedProductId.getGroup();
        this.productIds = unnamedGroupedProductId.getProductIds();
    }

    public String getGroup() {
        return group;
    }

    public void setGroup(final String group) {
        this.group = group;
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

    @Override
    public String toString() {
        return "GroupedProductId{"
                + "group=" + group
                + "productIds" + productIds
                + "groupName=" + groupName
                + '}';
    }

    public static class CustomSerializer extends JsonSerializer<Object> {
        public void serialize(final Object value, final JsonGenerator jgen, final SerializerProvider provider) throws IOException {
            if (value instanceof GroupedProductId) {
                final GroupedProductId o = (GroupedProductId) value;
                jgen.writeStartObject();
                jgen.writeObjectField(o.getGroupName(), o.getGroup());
                jgen.writeArrayFieldStart("productIds");
                for (String e : o.getProductIds()) {
                    jgen.writeObject(e);
                }
                jgen.writeEndArray();
                //jgen.writeNumberField("length", o.length());
                jgen.writeEndObject();
            }
        }
    }
}
