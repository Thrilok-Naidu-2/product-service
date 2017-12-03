package com.marksandspencer.helper.converter;

import com.marksandspencer.extractor.logging.LoggingConstants;
import com.thoughtworks.xstream.converters.basic.IntConverter;

public class CustomIntConverter extends IntConverter {

	public Object fromString(final String num) {
		if (num == null) { return null; }
		return convertToInteger(num);
	}

	private int convertToInteger(final String number) {
		try {
			return (int) super.fromString(number);
		} catch (NumberFormatException e) {
			return LoggingConstants.INT_NOT_DEFINED;
		}
	}
}
