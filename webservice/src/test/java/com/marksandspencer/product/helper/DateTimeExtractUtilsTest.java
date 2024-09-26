package com.marksandspencer.product.helper;

import com.marksandspencer.product.exception.ValidationException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.MatcherAssert.assertThat;

public class DateTimeExtractUtilsTest {

    private static final String ISO_LOCAL_DATE_STRING = "2018-07-20";

    private static final String INVALID_SINCE_UPDATED_STRING = "20180720";

    private static final String ISO_LOCAL_DATE_TIME_STRING = "2018-07-20T00:00:00Z";

    private static LocalDate ISO_LOCAL_DATE = LocalDate.parse(ISO_LOCAL_DATE_STRING);

    private static Instant SINCE_UPDATED_INSTANT = ISO_LOCAL_DATE.atStartOfDay().toInstant(ZoneOffset.UTC);

    @Test
    public void shouldGetNullWhenSinceUpdatedIsNull() {
        Instant instant = DateTimeExtractUtils.getInstantFromParsedDate(null);
        assertThat(instant, nullValue());
    }

    @Test
    public void shouldGetNullWhenSinceUpdatedIsEmpty() {
        Instant instant = DateTimeExtractUtils.getInstantFromParsedDate("");
        assertThat(instant, nullValue());
    }

    @Test
    public void shouldGetInstantWhenSinceUpdatedIsDate() {
        Instant instant = DateTimeExtractUtils.getInstantFromParsedDate(ISO_LOCAL_DATE_STRING);
        assertThat(instant, is(SINCE_UPDATED_INSTANT));
    }

    @Test
    public void shouldGetInstantWhenSinceUpdatedIsDateTime() {
        Instant instant = DateTimeExtractUtils.getInstantFromParsedDate(ISO_LOCAL_DATE_TIME_STRING);
        assertThat(instant, is(SINCE_UPDATED_INSTANT));
    }

    @Test
    public void shouldThrowValidationExceptionWhenSinceUpdatedIsInUnsupportedFormat() {
        ValidationException ex = Assertions.assertThrows(ValidationException.class, () -> {
            DateTimeExtractUtils.getInstantFromParsedDate(INVALID_SINCE_UPDATED_STRING);
        });
        Assertions.assertTrue(ex.getMessage().contains(INVALID_SINCE_UPDATED_STRING + " is an unsupported Date/DateTime Format. Only following ISO Formats are supported [yyyy-MM-dd, yyyy-MM-dd'T'HH:mm:ss.SSSZ]."));
    }

}
