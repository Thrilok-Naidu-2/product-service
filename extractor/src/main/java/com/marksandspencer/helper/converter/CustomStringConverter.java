package com.marksandspencer.helper.converter;

import com.thoughtworks.xstream.converters.basic.StringConverter;

import static com.marksandspencer.helper.common.CommonUtils.trimField;

public class CustomStringConverter extends StringConverter {

	public String toString(final Object source) {
		return trimField(source.toString());
	}

	public Object fromString(final String str) {
		if (str == null) { return null; }
		return trimField(str);
	}
}
