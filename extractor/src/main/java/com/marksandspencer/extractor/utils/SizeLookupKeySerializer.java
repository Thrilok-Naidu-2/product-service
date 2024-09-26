package com.marksandspencer.extractor.utils;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeLookupKey;

import java.io.IOException;

public class SizeLookupKeySerializer extends JsonSerializer<SizeLookupKey> {

    public SizeLookupKeySerializer() {
    }

    @Override
    public void serialize(SizeLookupKey sizeLookupKey, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        gen.writeFieldName(sizeLookupKey.toString());
    }
}
