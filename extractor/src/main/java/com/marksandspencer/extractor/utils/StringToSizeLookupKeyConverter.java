package com.marksandspencer.extractor.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeLookupKey;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@ReadingConverter
public class StringToSizeLookupKeyConverter implements Converter<String, SizeLookupKey> {

    @Override
    public SizeLookupKey convert(String sizeLookupKeyString) {
        ObjectMapper mapper = new ObjectMapper();
        try {
            return mapper.readValue(sizeLookupKeyString, SizeLookupKey.class);
        } catch (IOException e) {
            return new SizeLookupKey();
        }
    }
}