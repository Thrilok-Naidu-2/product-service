package com.marksandspencer.dataextract.helper;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;
import java.time.LocalDateTime;

/**
 * This custom serializer provides the ISO-8601 format of an LocalDateTime time.
 * Custom serializer is used because while Jackson can serialize LocalDateTime but the format is not what we want.
 * Also could not achieve the required result with the @JsonFormat annotation.
 */
public class CustomLocalDateTimeSerializer extends JsonSerializer<LocalDateTime> {

    @Override
    public void serialize(final LocalDateTime value, final JsonGenerator gen, final SerializerProvider serializers) throws IOException, JsonProcessingException {
        //LocalDateTime.toString() provides the ISO-8601 format by contract
        gen.writeString(value.toString());
    }
}
