package com.marksandspencer.dataextract.helper;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;

import java.io.IOException;
import java.time.LocalDateTime;

/**
 * This custom deserializer provides the ISO-8601 format of an LocalDateTime time.
 * Custom deserializer is used because while Jackson can deserialize LocalDateTime but the format is not what we want.
 * Also could not achieve the required result with the @JsonFormat annotation.
 */
public class CustomLocalDateTimeDeserializer extends JsonDeserializer<LocalDateTime> {

    @Override
    public LocalDateTime deserialize(final JsonParser p, final DeserializationContext ctxt) throws IOException, JsonProcessingException {
        JsonNode node = p.getCodec().readTree(p);
        String text = node.asText();
        return LocalDateTime.parse(text);
    }
}
