package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.exception.ValidationException;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class ProductRequestValidator {

    public void validateDate(String dateText) {
        Instant instant = validateDateFormat(dateText);
        if (instant.isAfter(Instant.now())) {
            throw new ValidationException("Date cannot be in future. Date: " + dateText);
        }
    }

    private Instant validateDateFormat(String dateText) {
        Instant instant = null;
        try {
            instant = DateTimeFormatter.ISO_OFFSET_DATE_TIME.parse(dateText, Instant::from);
        } catch (DateTimeParseException e) {
            throw new ValidationException(dateText + " is an unsupported Date/DateTime Format. Only following ISO Format is supported [yyyy-MM-dd'T'HH:mm:ss.SSSZ].");
        }
        return instant;
    }
}
