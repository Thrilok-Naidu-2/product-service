package com.marksandspencer.extractor.utils;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;

import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.Instant;


public class CustomLocalDateEpochDeserializer extends JsonDeserializer<LocalDate> {
    public CustomLocalDateEpochDeserializer() {
    }

    public LocalDate deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {
        JsonNode node = (JsonNode) p.getCodec().readTree(p);
        String text = node.asText();
        System.out.println("text" + text);
        LocalDate ld = Instant.ofEpochMilli(Long.parseLong(text)).atZone(ZoneOffset.UTC).toLocalDate();
        System.out.println("ld" + ld);
        return ld;
    }
}
