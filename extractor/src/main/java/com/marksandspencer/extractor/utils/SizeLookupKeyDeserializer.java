package com.marksandspencer.extractor.utils;

import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.KeyDeserializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeLookupKey;

import java.io.IOException;

public class SizeLookupKeyDeserializer extends KeyDeserializer {

    public SizeLookupKeyDeserializer() {
    }

    @Override
    public SizeLookupKey deserializeKey(String key, DeserializationContext ctxt) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(key, SizeLookupKey.class);
    }
}
