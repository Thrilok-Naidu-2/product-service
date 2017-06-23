package com.marksandspencer.helper.product;

import org.apache.commons.lang.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/*
 Utility file for all date related activities
 */
public class DateParserUtils {

    public static LocalDate formatDate(final String dateString) {
        if (StringUtils.equals(dateString, "00000000")) {
            return null;
        } else {
            try {
                return LocalDate.parse(dateString, DateTimeFormatter.BASIC_ISO_DATE);
            } catch (DateTimeParseException parseException) {
                return null;
            }
        }
    }

    public static LocalDateTime formatDateTime(final String dateTimeString) {
        if (StringUtils.equals(dateTimeString, "00000000")) {
            return null;
        } else {
            try {
                return LocalDateTime.parse(dateTimeString, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            } catch (DateTimeParseException parseException) {
                return null;
            }
        }
    }
}
