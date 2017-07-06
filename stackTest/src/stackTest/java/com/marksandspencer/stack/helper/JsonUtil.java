package com.marksandspencer.stack.helper;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import junit.framework.TestCase;

import java.io.IOException;
import java.net.URL;

/*
 * Utility file for all common Json function
 */
public class JsonUtil {

    public static JsonNode getJsonTreeFromUri(final URL url) {
        final ObjectMapper objectMapper = new ObjectMapper();
        JsonNode nodeTree = null;
        try {
            nodeTree = objectMapper.readTree(url);
        } catch (IOException e) {
            e.printStackTrace();
            TestCase.fail();
        }
        return nodeTree;
    }

    public static String getJsonField(final JsonNode nodeTree , final String fieldName) {
        return nodeTree.get(fieldName).asText();
    }

}
