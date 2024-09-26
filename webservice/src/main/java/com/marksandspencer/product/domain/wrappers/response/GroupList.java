package com.marksandspencer.product.domain.wrappers.response;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.product.domain.Group;

import java.io.IOException;
import java.util.List;

/**
 * Wrapper for grouped product IDs.
 */
@JsonSerialize(using = GroupList.CustomSerializer.class)
public class GroupList implements GroupListing {

    /**
     * The grouped product IDs.
     * The custom serializer for this class essentially plugs in a @JsonProperty(groupName) here.
     */
    private List<Group> groups;

    /**
     * The name of the top-level group the product IDs are sorted into.
     * Used in serialization.
     */
    private String groupName;

    public GroupList() {
    }

    public GroupList(final List<Group> groups, final String groupName) {
        this.groups = groups;
        this.groupName = groupName;
    }

    public List<Group> getGroups() {
        return groups;
    }

    public void setGroups(final List<Group> groups) {
        this.groups = groups;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(final String groupName) {
        this.groupName = groupName;
    }

    @Override
    public String toString() {
        return "GroupList{"
                + "groups=" + groups
                + "groupName=" + groupName
                + '}';
    }

    public static class CustomSerializer extends JsonSerializer<Object> {
        public void serialize(final Object value, final JsonGenerator jgen, final SerializerProvider provider) throws IOException {
            if (value instanceof GroupList) {
                final GroupList o = (GroupList) value;
                jgen.writeStartObject();
                // labels the groups field with the name given in groupName
                jgen.writeObjectField(o.getGroupName(), o.getGroups());
                jgen.writeEndObject();
            }
        }
    }
}
