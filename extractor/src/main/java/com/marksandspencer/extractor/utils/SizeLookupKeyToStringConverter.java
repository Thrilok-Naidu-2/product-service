package com.marksandspencer.extractor.utils;

import com.marksandspencer.extractor.domain.persistence.referencedata.SizeLookupKey;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.WritingConverter;
import org.springframework.stereotype.Component;

@Component
@WritingConverter
public class SizeLookupKeyToStringConverter implements Converter<SizeLookupKey, String> {

    @Override
    public String convert(SizeLookupKey sizeLookupKey) {
        return sizeLookupKey.toString();
    }
}