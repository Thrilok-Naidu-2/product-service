package com.marksandspencer.helper.converter;

import com.marksandspencer.extractor.logging.LoggingConstants;
import com.thoughtworks.xstream.converters.basic.DoubleConverter;

public class CustomDoubleConverter extends DoubleConverter {

	public Object fromString(final String num) {
		if (num == null) { return null; }
		return convertToDouble(num);
	}

	private double convertToDouble(final String number) {
		try {
			return (double) super.fromString(number);
		} catch (NumberFormatException e) {
			return LoggingConstants.DOUBLE_NOT_DEFINED;
		}
	}

	public Object doubleConvert(final String num, final boolean isRequired) {
		final Object result = fromString(num);
		return isRequired && result == null ? LoggingConstants.DOUBLE_NOT_DEFINED : result;
	}
}
