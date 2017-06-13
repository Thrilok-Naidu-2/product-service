package com.marksandspencer.product.repository.cube;

import com.marksandspencer.product.domain.Group;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CubeResponseHandler {
    private static String HEADER_ID = "_id_uniqueValues";

    private static boolean jsonArrayIsEmpty(final JSONArray array) {
        return array.length() == 0;
    }

    private static JSONArray getJsonFromCube(final JSONObject cubeResponse) {
        return cubeResponse.getJSONObject("savedCube").getJSONArray("cellsAsCSVStyleArray");
    }

    private static List<String> convertJsonArrayToList(final JSONArray jsonArray) {
        final List<String> list = new ArrayList<>();
        for (int i = 0; i < jsonArray.length(); i++) {
            list.add((String) jsonArray.get(i));
        }
        return list;
    }

    private static Map<String, Integer> convertJsonArrayToMap(final JSONArray jsonArray) {
        final Map<String, Integer> map = new HashMap<>();
        for (int i = 0; i < jsonArray.length(); i++) {
            map.put(jsonArray.getString(i), i);
        }
        return map;
    }

    private static Group getGroupByValue(final HashMap<String, Group> groups, final String groupValue, final String grouping) {
        Group group = groups.get(groupValue);
        if (group == null) {
            group = new Group(groupValue, grouping);
            groups.put(groupValue, group);
        }
        return group;
    }

    private static Group addNestedGroupToGroup(final Group topGroup, final JSONArray nestedGroupJson, final Map<String, Integer> headers, final String nestedGrouping) {
        if (topGroup.getNestedGrouping() == null) {
            topGroup.setNestedGrouping(nestedGrouping);
            topGroup.setNestedGroups(new ArrayList<Group>());
        }
        final String nestedGroupValue = nestedGroupJson.getString(headers.get(nestedGrouping));
        final Group nestedGroup = new Group(nestedGroupValue, nestedGrouping);
        topGroup.getNestedGroups().add(nestedGroup);
        return nestedGroup;
    }

    private static void addGroupJsonToGroups(final HashMap<String, Group> groups, final Map<String, Integer> headers, final String topGrouping, final String nestedGrouping, final JSONArray groupJson) {
        final String groupValue = groupJson.getString(headers.get(topGrouping));
        final Group existingGroup = getGroupByValue(groups, groupValue, topGrouping);
        final Group bottomGroup = nestedGrouping == null ? existingGroup : addNestedGroupToGroup(existingGroup, groupJson, headers, nestedGrouping);
        final JSONArray productIds = groupJson.getJSONArray(headers.get(HEADER_ID));
        bottomGroup.setProductIds(convertJsonArrayToList(productIds));
    }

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
}
