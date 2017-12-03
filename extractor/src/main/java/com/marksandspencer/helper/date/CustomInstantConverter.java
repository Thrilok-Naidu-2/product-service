package com.marksandspencer.helper.date;

import com.marksandspencer.extractor.logging.LoggingConstants;
import com.thoughtworks.xstream.converters.ConversionException;
import com.thoughtworks.xstream.converters.time.InstantConverter;

import java.time.Instant;

public class CustomInstantConverter extends InstantConverter {

	public Instant fromString(final String str) {
		if (str == null) { return null; }
		try {
			return super.fromString(str);
		} catch (final ConversionException ex) {
			return LoggingConstants.INSTANT_NOT_DEFINED;
		}
	}

}
