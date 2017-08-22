package com.marksandspencer.dataextract.helper;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;
import java.time.Instant;

/**
 * This custom serializer provides the ISO-8601 format of an Instant time.
 * Custom serializer is used because while Jackson can serialize Instant but the format is not what we want.
 * Also could not achieve the required result with the @JsonFormat annotation.
 */
public class CustomInstantSerializer extends JsonSerializer<Instant> {

    @Override
    public void serialize(final Instant value, final JsonGenerator gen, final SerializerProvider serializers) throws IOException, JsonProcessingException {
        //Instant.toString() provides the ISO-8601 format by contract
        gen.writeString(value.toString());
    }
}
