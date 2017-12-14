package com.marksandspencer.helper.product;


import com.marksandspencer.extractor.logging.LoggingConstants;
import com.marksandspencer.helper.common.CommonUtils;
import org.junit.Test;

import static junit.framework.TestCase.assertEquals;
import static junit.framework.TestCase.assertTrue;

public class HelperConverterTest {

	private CommonUtils commonUtils = new CommonUtils();

	private static final String MY_STRING = "myString";

	private static final int MY_INT = 5;

	private static final String MY_INT_STRING = "5";

	private static final double MY_DOUBLE = 5.0;

	private static final String MY_DOUBLE_STRING = "5.0";

	@Test
	public void stringShouldGetStringResponse() {
		String result = (String) commonUtils.requiredFieldConversion(MY_STRING, MY_STRING);
		assertTrue(MY_STRING.equals(result));
		result = (String) commonUtils.requiredFieldConversion(MY_STRING, MY_STRING, String.class);
		assertTrue(MY_STRING.equals(result));
	}

	@Test
	public void nullStringShouldGetStringNotDefinedResponse() {
		String result = (String) commonUtils.requiredFieldConversion(null, MY_STRING);
		assertTrue(LoggingConstants.STRING_NOT_DEFINED.equals(result));
		result = (String) commonUtils.requiredFieldConversion(null, MY_STRING, String.class);
		assertTrue(LoggingConstants.STRING_NOT_DEFINED.equals(result));
	}

	@Test(expected = ClassCastException.class)
	public void stringIntWrongMethodShouldGetError() {
		int result = (int) commonUtils.requiredFieldConversion(MY_INT_STRING, MY_INT_STRING);
	}

	@Test
	public void stringIntShouldGetIntResponse() {
		int result = (int) commonUtils.requiredFieldConversion(MY_INT_STRING, MY_INT_STRING, Integer.class);
		assertEquals(MY_INT, result);
	}

	@Test
	public void unparseableStringIntShouldGetIntNotDefinedResponse() {
		int result = (int) commonUtils.requiredFieldConversion(null, MY_INT_STRING, Integer.class);
		assertEquals(LoggingConstants.INT_NOT_DEFINED, result);
		result = (int) commonUtils.requiredFieldConversion("", MY_INT_STRING, Integer.class);
		assertEquals(LoggingConstants.INT_NOT_DEFINED, result);
		result = (int) commonUtils.requiredFieldConversion("notInt", MY_INT_STRING, Integer.class);
		assertEquals(LoggingConstants.INT_NOT_DEFINED, result);
	}

	@Test(expected = ClassCastException.class)
	public void stringDoubleWrongMethodShouldGetError() {
		double result = (double) commonUtils.requiredFieldConversion(MY_DOUBLE_STRING, MY_DOUBLE_STRING);
	}

	@Test
	public void stringDoubleShouldGetDoubleResponse() {
		double result = (double) commonUtils.requiredFieldConversion(MY_DOUBLE_STRING, MY_DOUBLE_STRING, Double.class);
		assertEquals(MY_DOUBLE, result);
	}

	@Test
	public void unparseableStringDoubleShouldGetDoubleNotDefinedResponse() {
		double result = (double) commonUtils.requiredFieldConversion(null, MY_DOUBLE_STRING, Double.class);
		assertEquals(LoggingConstants.DOUBLE_NOT_DEFINED, result);
		result = (double) commonUtils.requiredFieldConversion("", MY_DOUBLE_STRING, Double.class);
		assertEquals(LoggingConstants.DOUBLE_NOT_DEFINED, result);
		result = (double) commonUtils.requiredFieldConversion("notDouble", MY_DOUBLE_STRING, Double.class);
		assertEquals(LoggingConstants.DOUBLE_NOT_DEFINED, result);
	}
}
