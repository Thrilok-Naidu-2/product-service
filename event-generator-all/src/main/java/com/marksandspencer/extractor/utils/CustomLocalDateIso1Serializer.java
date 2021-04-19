package com.marksandspencer.extractor.utils;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import java.io.IOException;
import java.time.LocalDate;

public class CustomLocalDateIso1Serializer extends JsonSerializer<LocalDate> {
    public CustomLocalDateIso1Serializer() {
    }

    public void serialize(LocalDate value, JsonGenerator gen, SerializerProvider serializers) throws IOException, JsonProcessingException {
        System.out.println("value.tostring" + value.toString());
        gen.writeString(value.toString());
        System.out.println("hhkjj");
    }
}
