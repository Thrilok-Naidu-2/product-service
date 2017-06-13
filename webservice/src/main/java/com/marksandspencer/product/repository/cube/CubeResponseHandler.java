package com.marksandspencer.product.repository.cube;

import com.marksandspencer.product.domain.Group;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Methods to transform the response received by documentdb-lumenize
 * into POJOs.
 */
public class CubeResponseHandler {
    private static String HEADER_ID = "_id_uniqueValues";

    /**
     * Transform a documentdb-lumenize response into (nested, if required) groups.
     */
    public static List<Group> transformResponseWithNestedGroups(final JSONObject response, final String topGrouping, final String nestedGrouping) {
        final JSONArray groupJson = getJsonFromCube(response);
        final HashMap<String, Group> groups = new HashMap<>();
        if (!jsonArrayIsEmpty(groupJson)) {
            final Map<String, Integer> headers = convertJsonArrayToMap(groupJson.getJSONArray(0));
            // running sequentially as we can't update 'groups' in parallel
            for (int i = 1; i < groupJson.length(); i++) {
                addGroupJsonToGroups(groups, headers, topGrouping, nestedGrouping, groupJson.getJSONArray(i));
            }
        }
        return new ArrayList<Group>(groups.values());
    }

    private static JSONArray getJsonFromCube(final JSONObject cubeResponse) {
        return cubeResponse.getJSONObject("savedCube").getJSONArray("cellsAsCSVStyleArray");
    }

    private static boolean jsonArrayIsEmpty(final JSONArray array) {
        return array.length() == 0;
    }

    /**
     * Convert a JSON array to a map, mapping values to their indexes in the array.
     */
    private static Map<String, Integer> convertJsonArrayToMap(final JSONArray jsonArray) {
        final Map<String, Integer> map = new HashMap<>();
        for (int i = 0; i < jsonArray.length(); i++) {
            map.put(jsonArray.getString(i), i);
        }
        return map;
    }

    private static void addGroupJsonToGroups(final HashMap<String, Group> groups, final Map<String, Integer> headers, final String topGrouping, final String nestedGrouping, final JSONArray groupJson) {
        final String groupValue = groupJson.getString(headers.get(topGrouping));
        final Group existingGroup = getAndPutGroupByValue(groups, groupValue, topGrouping);
        // grab the lowest group, ie. the one that will have grouped product ids associated with it
        final Group bottomGroup = nestedGrouping == null ? existingGroup : addNestedGroupJsonToGroup(existingGroup, groupJson, headers, nestedGrouping);
        final JSONArray productIds = groupJson.getJSONArray(headers.get(HEADER_ID));
        bottomGroup.setProductIds(convertJsonArrayToList(productIds));
    }

    /**
     * Get the group with a given group value from the map of groups.
     * If it doesn't exist, create it and add it to the map.
     * @param groups The map of groups to search, mapped by group value -> group.
     * @param groupValue The value of the group to find.
     * @param grouping The grouping value of the group.
     * @return The group with this value.
     */
    private static Group getAndPutGroupByValue(final HashMap<String, Group> groups, final String groupValue, final String grouping) {
        Group group = groups.get(groupValue);
        if (group == null) {
            group = new Group(groupValue, grouping);
            groups.put(groupValue, group);
        }
        return group;
    }

    private static Group addNestedGroupJsonToGroup(final Group topGroup, final JSONArray nestedGroupJson, final Map<String, Integer> headers, final String nestedGrouping) {
        // initialize a group's nested groups if needed
        if (topGroup.getNestedGrouping() == null) {
            topGroup.setNestedGrouping(nestedGrouping);
            topGroup.setNestedGroups(new ArrayList<Group>());
        }
        final String nestedGroupValue = nestedGroupJson.getString(headers.get(nestedGrouping));
        final Group nestedGroup = new Group(nestedGroupValue, nestedGrouping);
        topGroup.getNestedGroups().add(nestedGroup);
        return nestedGroup;
    }

    private static List<String> convertJsonArrayToList(final JSONArray jsonArray) {
        final List<String> list = new ArrayList<>();
        for (int i = 0; i < jsonArray.length(); i++) {
            list.add((String) jsonArray.get(i));
        }
        return list;
    }
}
