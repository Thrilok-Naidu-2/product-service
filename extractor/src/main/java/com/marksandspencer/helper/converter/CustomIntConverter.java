package com.marksandspencer.helper.converter;

import com.marksandspencer.extractor.logging.LoggingConstants;
import com.thoughtworks.xstream.converters.basic.IntConverter;
import groovy.lang.Singleton;
import org.apache.commons.lang3.StringUtils;

@Singleton
public class CustomIntConverter extends IntConverter {

	public Object fromString(final String num) {
		if (num == null) {
			return null;
		}
		return convertToInteger(num, "XML");
	}

	private int convertToInteger(final String number, final String attributeName) {
		try {
			return (int) super.fromString(number);
		} catch (NumberFormatException e) {
			LoggingConstants.logRequiredAttributeMsg(attributeName);
			return LoggingConstants.INT_NOT_DEFINED;
		}
	}

	public int requiredIntPopulation(final String xmlValue, final String attributeName) {
		if (StringUtils.isBlank(xmlValue)) {
			LoggingConstants.logRequiredAttributeMsg(attributeName);
			return LoggingConstants.INT_NOT_DEFINED;
		}

		return convertToInteger(xmlValue, attributeName);
	}
}
