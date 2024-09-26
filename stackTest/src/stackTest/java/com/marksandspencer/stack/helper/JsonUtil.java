package com.marksandspencer.stack.helper;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;

import static org.junit.jupiter.api.Assertions.fail;

/*
 * Utility file for all common Json function
 */
public class JsonUtil {

    private static final Logger log = LoggerFactory.getLogger(JsonUtil.class);

    private JsonUtil() {

    }

    public static JsonNode getJsonFromHttpResponse(final HttpResponse response) throws IOException {
        final String resultString = getStringFromHttpResponse(response);
        return getJsonNodeFromString(resultString);
    }

    private static String getStringFromHttpResponse(final HttpResponse httpResponse) throws IOException {
        final HttpEntity entity = httpResponse.getEntity();
        String result = null;
        if (entity != null) {
            final InputStream inputstream = entity.getContent();
            result = convertStreamToString(inputstream);
            inputstream.close();
        }
        return result;
    }

    private static String convertStreamToString(final InputStream inputStream) {
        final BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
        final StringBuilder stringBuilder = new StringBuilder();
        String line;
        try {
            while ((line = reader.readLine()) != null) {
                stringBuilder.append(line).append("\n");
            }
        } catch (IOException e) {
            log.error(e.getMessage());
        } finally {
            try {
                inputStream.close();
            } catch (IOException e) {
                log.error(e.getMessage());
            }
        }
        return stringBuilder.toString();
    }

    public static JsonNode getJsonTreeFromUri(final URL url) {
        final ObjectMapper objectMapper = new ObjectMapper();
        JsonNode nodeTree = null;
        try {
            nodeTree = objectMapper.readTree(url);
        } catch (IOException e) {
            log.error(e.getMessage());
            fail();
        }
        return nodeTree;
    }

    public static String getJsonField(final JsonNode nodeTree, final String fieldName) {
        final JsonNode jsonNode = nodeTree.get(fieldName);
        return (jsonNode != null) ? nodeTree.get(fieldName).asText() :  null;
    }

    public static JsonNode getJsonNodeFromString(final String jsonString) {
        final ObjectMapper mapper = new ObjectMapper();
        JsonNode jsonNode = null;
        try {
            jsonNode = mapper.readTree(jsonString);
        } catch (IOException e) {
            log.error(e.getMessage());
        }
        return jsonNode;
    }
}
