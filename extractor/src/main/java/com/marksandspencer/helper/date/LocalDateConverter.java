package com.marksandspencer.helper.date;

import com.marksandspencer.extractor.logging.LoggingConstants;
import groovy.lang.Singleton;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

@Singleton
public class LocalDateConverter extends com.thoughtworks.xstream.converters.time.LocalDateConverter {

    public boolean canConvert(final Class type) {
        return (type != null) && type.equals(LocalDate.class);
    }

    public String toString(final Object source) {
        return source.toString();
    }

    public Object fromString(final String str) {
        if (str == null) {
            return null;
        }
        try {
            return LocalDate.parse(str, DateTimeFormatter.BASIC_ISO_DATE);
        } catch (final DateTimeParseException e) {
            return LoggingConstants.LOCAL_DATE_NOT_DEFINED;
        }
    }
}