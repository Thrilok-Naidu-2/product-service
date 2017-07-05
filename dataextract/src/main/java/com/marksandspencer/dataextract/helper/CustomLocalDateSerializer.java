package com.marksandspencer.dataextract.helper;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;
import java.time.LocalDate;

/**
 * This custom serializer provides the ISO-8601 format of an LocalDate time.
 * Custom serializer is used because while Jackson can serialize LocalDate but the format is not what we want.
 * Also could not achieve the required result with the @JsonFormat annotation.
 */
public class CustomLocalDateSerializer extends JsonSerializer<LocalDate> {

    @Override
    public void serialize(final LocalDate value, final JsonGenerator gen, final SerializerProvider serializers) throws IOException, JsonProcessingException {
        //LocalDate.toString() provides the ISO-8601 format by contract
        gen.writeString(value.toString());
    }
}
