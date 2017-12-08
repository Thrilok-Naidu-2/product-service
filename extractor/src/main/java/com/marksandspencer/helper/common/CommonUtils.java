package com.marksandspencer.helper.common;

import com.marksandspencer.helper.converter.CustomDoubleConverter;
import com.marksandspencer.helper.converter.CustomIntConverter;
import com.marksandspencer.helper.converter.CustomStringConverter;
import com.marksandspencer.helper.date.CustomInstantConverter;
import com.sun.org.apache.xalan.internal.xsltc.compiler.util.Type;

import java.time.Instant;
import java.util.Collection;

/*
 Utility file for common reusable functions
 */

public class CommonUtils {

	private CustomIntConverter customIntConverter = new CustomIntConverter();

	private CustomDoubleConverter customDoubleConverter = new CustomDoubleConverter();

	private CustomInstantConverter customInstantConverter = new CustomInstantConverter();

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
				return customIntConverter.requiredIntPopulation(xmlValue, attributeName);
			case Type.DOUBLE_CLASS:
				return customDoubleConverter.requiredDoublePopulation(xmlValue, attributeName);
			default:
				if (clazz.equals(Instant.class)) {
					return customInstantConverter.requiredInstantPopulation(xmlValue, attributeName);
				}
				return xmlValue;
		}
	}

	public String requiredShortFieldConversion(final String xmlValue, final String attributeName) {
		return CustomStringConverter.requiredShortStringPopulation(xmlValue, attributeName);
	}
}
