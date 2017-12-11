package com.marksandspencer.helper.common;

import com.marksandspencer.extractor.configuration.ApplicationConfig;
import com.marksandspencer.helper.converter.CustomStringConverter;
import com.sun.org.apache.xalan.internal.xsltc.compiler.util.Type;

import java.time.Instant;
import java.util.Collection;

/**
 * Utility file for common reusable functions.
 * Note how this is service agnostic - it will move into the common whisks library.
 */
public class CommonUtils {

	public static boolean notEmptyCollection(final Collection collection) {
		return (collection != null && !collection.isEmpty());
	}

	public static String trimField(final String field) {
		return (field == null || field.isEmpty()) ? field : field.trim();
	}

	/*
	Default value will set as a string.
	 */
	public Object requiredFieldConversion(final String xmlValue, final String attributeName) {
		return requiredFieldConversion(xmlValue, attributeName, String.class);
	}

	public Object requiredFieldConversion(final String xmlValue, final String attributeName, Class clazz) {
		if (clazz == null) {
			clazz = String.class;
		}
		// Set default to string
		switch (clazz.getTypeName()) {
			case Type.STRING_CLASS:
				return CustomStringConverter.requiredStringPopulation(xmlValue, attributeName);
			case Type.INTEGER_CLASS:
				return ApplicationConfig.CUSTOM_INT_CONVERTER.requiredIntPopulation(xmlValue, attributeName);
			case Type.DOUBLE_CLASS:
				return ApplicationConfig.CUSTOM_DOUBLE_CONVERTER.requiredDoublePopulation(xmlValue, attributeName);
			default:
				if (clazz.equals(Instant.class)) {
					return ApplicationConfig.CUSTOM_INSTANT_CONVERTER.requiredInstantPopulation(xmlValue, attributeName);
				}
				return xmlValue;
		}
	}

	public String requiredShortFieldConversion(final String xmlValue, final String attributeName) {
		return CustomStringConverter.requiredShortStringPopulation(xmlValue, attributeName);
	}
}
