package com.marksandspencer.extractor.logging;

import java.time.Instant;
import java.time.LocalDate;

/**
 * We want to keep to the schema as much as possible but some values will not be found in the XML messages.
 * For required fields we need to save a string, not null.
 */
public class LoggingConstants {

	public static final String STRING_NOT_DEFINED = "NotDefined";

	public static final int INT_NOT_DEFINED = -1;

	public static final double DOUBLE_NOT_DEFINED = -1.0;

	public static final Instant INSTANT_NOT_DEFINED = Instant.EPOCH;

	public static final LocalDate LOCAL_DATE_NOT_DEFINED = LocalDate.ofEpochDay(0);
}
