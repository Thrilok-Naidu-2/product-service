package com.marksandspencer.helper.date;

import com.thoughtworks.xstream.converters.basic.AbstractSingleValueConverter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class LocalDateConverter extends AbstractSingleValueConverter {
    public boolean canConvert(final Class type) {
        return (type != null) && LocalDate.class.getPackage().equals(type.getPackage());
    }

    public String toString(final Object source) {
        return source.toString();
    }

    public Object fromString(final String str) {
        return LocalDate.parse(str, DateTimeFormatter.ISO_DATE);
    }
}