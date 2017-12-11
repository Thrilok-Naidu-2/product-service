package com.marksandspencer.helper.converter;

import com.marksandspencer.extractor.logging.LoggingConstants;
import com.thoughtworks.xstream.converters.basic.DoubleConverter;
import groovy.lang.Singleton;
import org.apache.commons.lang3.StringUtils;

@Singleton
public class CustomDoubleConverter extends DoubleConverter {

	public Object fromString(final String num) {
		if (num == null) {
			return null;
		}
		return convertToDouble(num, "XML");
	}

	private double convertToDouble(final String number, final String attributeName) {
		try {
			return (double) super.fromString(number);
		} catch (NumberFormatException e) {
			LoggingConstants.logRequiredAttributeMsg(attributeName);
			return LoggingConstants.DOUBLE_NOT_DEFINED;
		}
	}

	public double requiredDoublePopulation(final String xmlValue, final String attributeName) {
		if (StringUtils.isBlank(xmlValue)) {
			LoggingConstants.logRequiredAttributeMsg(attributeName);
			return LoggingConstants.DOUBLE_NOT_DEFINED;
		}

		return convertToDouble(xmlValue, attributeName);
	}
}
