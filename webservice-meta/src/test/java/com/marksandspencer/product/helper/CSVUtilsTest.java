package com.marksandspencer.product.helper;

import org.hamcrest.core.IsNull;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.core.Is.is;

// TO BE MOVED TO COMMON_UTILS
public class CSVUtilsTest {

	public static final String AU = "AU";

	public static final String VALUE_10 = "10";

	@Test
	public void testNoQuoteInColumn() {

		String line = "10,AU,Australia";
		List<String> result = CSVUtils.parseLine(line);

		assertThat(result, IsNull.notNullValue());
		assertThat(result.size(), is(3));
		assertThat(result.get(0), is(VALUE_10));
		assertThat(result.get(1), is(AU));
		assertThat(result.get(2), is("Australia"));

	}



	@Test
	public void shouldReturnNoQuotesWhereQuotesInColumn() throws Exception {

		String line = "10,AU,Aus\"\"tralia";

		List<String> result = CSVUtils.parseLine(line);
		assertThat(result, IsNull.notNullValue());
		assertThat(result.size(), is(3));
		assertThat(result.get(0), is(VALUE_10));
		assertThat(result.get(1), is(AU));
		assertThat(result.get(2), is("Aus\"tralia"));

	}

	@Test
	public void shouldIgnoreDoubleQuotes() {

		String line = "\"10\",\"AU\",\"Australia\"";
		List<String> result = CSVUtils.parseLine(line);

		assertThat(result, IsNull.notNullValue());
		assertThat(result.size(), is(3));
		assertThat(result.get(0), is(VALUE_10));
		assertThat(result.get(1), is(AU));
		assertThat(result.get(2), is("Australia"));

	}

	@Test
	public void shouldReturnDoubleQuotes() {

		String line = "\"10\",\"AU\",\"Aus\"\"tralia\"";
		List<String> result = CSVUtils.parseLine(line);

		assertThat(result, IsNull.notNullValue());
		assertThat(result.size(), is(3));
		assertThat(result.get(0), is(VALUE_10));
		assertThat(result.get(1), is(AU));
		assertThat(result.get(2), is("Aus\"tralia"));

	}

	@Test
	public void shouldReturnCommaInColumn() {

		String line = "\"10\",\"AU\",\"Aus,tralia\"";
		List<String> result = CSVUtils.parseLine(line);

		assertThat(result, IsNull.notNullValue());
		assertThat(result.size(), is(3));
		assertThat(result.get(0), is(VALUE_10));
		assertThat(result.get(1), is(AU));
		assertThat(result.get(2), is("Aus,tralia"));

	}

}
