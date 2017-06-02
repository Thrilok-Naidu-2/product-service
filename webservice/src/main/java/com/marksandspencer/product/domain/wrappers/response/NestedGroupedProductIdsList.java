package com.marksandspencer.product.domain.wrappers.response;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import java.io.IOException;
import java.util.List;

@JsonSerialize(using = NestedGroupedProductIdsList.CustomSerializer.class)
public class NestedGroupedProductIdsList {
    private List<NestedGroupedProductIds> nestedGroupedProductIds;

    private String groupName;

    public NestedGroupedProductIdsList() {

    }

    public NestedGroupedProductIdsList(final List<NestedGroupedProductIds> nestedGroupedProductIds, final String groupName) {
        this.nestedGroupedProductIds = nestedGroupedProductIds;
        this.groupName = groupName;
    }

    public List<NestedGroupedProductIds> getNestedGroupedProductIds() {
        return nestedGroupedProductIds;
    }

    public void setNestedGroupedProductIds(final List<NestedGroupedProductIds> nestedGroupedProductIds) {
        this.nestedGroupedProductIds = nestedGroupedProductIds;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(final String groupName) {
        this.groupName = groupName;
    }

    @Override
    public String toString() {
        return "NestedGroupedProductIdsList{"
                + "nestedGroupedProductIds=" + nestedGroupedProductIds
                + "groupName=" + groupName
                + '}';
    }

    public static class CustomSerializer extends JsonSerializer<Object> {
        public void serialize(final Object value, final JsonGenerator jgen, final SerializerProvider provider) throws IOException {
            if (value instanceof NestedGroupedProductIdsList) {
                final NestedGroupedProductIdsList o = (NestedGroupedProductIdsList) value;
                jgen.writeStartObject();
                // labels the groupedProductIds field with the name given in groupName
                jgen.writeObjectField(o.getGroupName(), o.getNestedGroupedProductIds());
                jgen.writeEndObject();
            }
        }
    }
}
