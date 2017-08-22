package com.marksandspencer.helper.product;

import com.marksandspencer.utils.time.InstantUtils;
import org.apache.commons.lang.StringUtils;

import java.time.Instant;
import java.time.LocalDate;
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

    public static Instant formatDateTime(final String dateTimeString) {
        if (StringUtils.equals(dateTimeString, "00000000")) {
            return null;
        } else {
            try {
                return InstantUtils.fromIsoDateTime(dateTimeString);
            } catch (DateTimeParseException parseException) {
                return null;
            }
        }
    }
}
