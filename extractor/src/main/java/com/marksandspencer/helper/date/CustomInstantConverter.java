package com.marksandspencer.helper.date;

import com.marksandspencer.extractor.logging.LoggingConstants;
import com.thoughtworks.xstream.converters.ConversionException;
import com.thoughtworks.xstream.converters.time.InstantConverter;
import groovy.lang.Singleton;
import org.apache.commons.lang3.StringUtils;

import java.time.Instant;

import static com.marksandspencer.helper.product.DateParserUtils.formatDateTime;

@Singleton
public class CustomInstantConverter extends InstantConverter {

	public Instant fromString(final String str) {
		if (str == null) {
			return null;
		}
		return convertToInstant(str, "XML");
	}

	private Instant convertToInstant(final String date, final String attributeName) {
		try {
			return (Instant) formatDateTime(date);
		} catch (ConversionException e) {
			LoggingConstants.logRequiredAttributeMsg(attributeName);
			return LoggingConstants.INSTANT_NOT_DEFINED;
		}
	}

	public Instant requiredInstantPopulation(final String xmlValue, final String attributeName) {
		if (StringUtils.isBlank(xmlValue)) {
			LoggingConstants.logRequiredAttributeMsg(attributeName);
			return LoggingConstants.INSTANT_NOT_DEFINED;
		}

		return convertToInstant(xmlValue, attributeName);
	}

}
