package com.marksandspencer.extractor.handler.referencedata.delta.extractor;


import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;


@SuppressWarnings("MultipleStringLiterals")
public class DeltaExtractorUtilsTest {

    @Test
    public void itemsNotInOther() {

        Map<String, Integer> thisMap = new HashMap<>();
        thisMap.put("key1", 1);
        thisMap.put("key2", null);
        thisMap.put("key3", null);
        thisMap.put("key4", 4);
        thisMap.put("key5", 5);
        thisMap.put("key6", 6);
        thisMap.put("key7", null);

        Map<String, Integer> otherMap = new HashMap<>();
        otherMap.put("key1", 1);
        otherMap.put("key2", null);
        otherMap.put("key3", 3);
        otherMap.put("key4", null);
        otherMap.put("key5", 55);
        otherMap.put("key8", 8);
        otherMap.put("key9", null);

        Map<String, Integer> itemsNotInOther = DeltaExtractorUtils.itemsNotInOther(thisMap, otherMap);

        Map<String, Integer> expectedMap = new HashMap<>();
        expectedMap.put("key6", 6);
        expectedMap.put("key7", null);

        assertEquals(expectedMap, itemsNotInOther);
    }

    @Test
    public void changedItems() {

        Map<String, Integer> thisMap = new HashMap<>();
        thisMap.put("key1", 1);
        thisMap.put("key2", null);
        thisMap.put("key3", null);
        thisMap.put("key4", 4);
        thisMap.put("key5", 5);
        thisMap.put("key6", 6);
        thisMap.put("key7", null);

        Map<String, Integer> otherMap = new HashMap<>();
        otherMap.put("key1", 1);
        otherMap.put("key2", null);
        otherMap.put("key3", 3);
        otherMap.put("key4", null);
        otherMap.put("key5", 55);
        otherMap.put("key8", 8);
        otherMap.put("key9", null);

        final Map<String, Integer> itemsNotInOther = DeltaExtractorUtils.changedItems(thisMap, otherMap);

        Map<String, Integer> expectedMap = new HashMap<>();
        expectedMap.put("key3", 3);
        expectedMap.put("key4", null);
        expectedMap.put("key5", 55);

        assertEquals(expectedMap, itemsNotInOther);
    }

}