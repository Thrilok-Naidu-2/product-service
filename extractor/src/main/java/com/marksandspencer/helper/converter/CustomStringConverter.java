package com.marksandspencer.helper.converter;

import com.marksandspencer.extractor.logging.LoggingConstants;
import com.thoughtworks.xstream.converters.basic.StringConverter;
import groovy.lang.Singleton;
import org.apache.commons.lang3.StringUtils;

import static com.marksandspencer.helper.common.CommonUtils.trimField;

@Singleton
public class CustomStringConverter extends StringConverter {

	public String toString(final Object source) {
		return trimField(source.toString());
	}

	public Object fromString(final String str) {
		if (str == null) {
			return null;
		}
		return trimField(str);
	}

	public static String requiredStringPopulation(final String xmlValue, final String attributeName) {
		if (StringUtils.isBlank(xmlValue)) {
			LoggingConstants.logRequiredAttributeMsg(attributeName);
			return LoggingConstants.STRING_NOT_DEFINED;
		}

		return xmlValue;
	}

	public static String requiredShortStringPopulation(final String xmlValue, final String attributeName) {
		if (StringUtils.isBlank(xmlValue)) {
			LoggingConstants.logRequiredAttributeMsg(attributeName);
			return LoggingConstants.STRING_SHORT_NOT_DEFINED;
		}

		return xmlValue;
	}
}
