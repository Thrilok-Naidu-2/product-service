package com.marksandspencer.extractor.utils;

import com.marksandspencer.extractor.domain.persistence.referencedata.SizeLookupKey;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SizeLookupKeyConverterTest {

    private static final String SIZE_LOOKUP_KEY_STRING = "{\"rangeCode\":\"ZC\", \"sizeIndex\":\"05\"}";

    private static final SizeLookupKey SIZE_LOOKUP_KEY = new SizeLookupKey("ZC", "05");

    @Test
    public void testSizeLookupKeyToStringConverter() {
        SizeLookupKeyToStringConverter sizeLookupKeyToStringConverter = new SizeLookupKeyToStringConverter();
        String sizeLookupKeyString = sizeLookupKeyToStringConverter.convert(SIZE_LOOKUP_KEY);
        assertEquals(SIZE_LOOKUP_KEY_STRING, sizeLookupKeyString);
    }

    @Test
    public void testStringToSizeLookupKeyConverter() {
        StringToSizeLookupKeyConverter stringToSizeLookupKeyConverter = new StringToSizeLookupKeyConverter();
        SizeLookupKey sizeLookupKey = stringToSizeLookupKeyConverter.convert(SIZE_LOOKUP_KEY_STRING);
        assertEquals(SIZE_LOOKUP_KEY, sizeLookupKey);
    }
}
