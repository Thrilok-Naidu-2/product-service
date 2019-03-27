package com.marksandspencer.product.helper;

import org.hamcrest.core.IsNull;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.core.Is.is;

public class DataReconciliationHelperTest {

	public static final String TEST_FILE_WITH_TWO_RECORDS = "0000001643171231\n0000001643171232";

	public static final String TEST_FILE_WITH_TWO_RECORDS_WITHOUT_PADDING = "1643171231\n1643171232";

	public static final String TEST_FILE_WITH_TWO_RECORDS_WITH_STRING = "1643171231\nabcd\n1643171232";

	public static final String TEXT_PLAIN = "text/plain";

	public static final String IDOC_NUMBER1 = "0000001643171231";

	public static final String IDOC_NUMBER2 = "0000001643171232";

	public static final String IDOC_NUMBER3 = "0000001643171331";

	public static final String IDOC_NUMBER4 = "0000001643171431";

	public static final String IDOC_NUMBER5 = "0000001643171531";

	public static final String IDOC_NUMBER6 = "0000001643171631";

	MockMultipartFile file;

	@Test
	public void shouldGetCSVContents() throws IOException {
		file = new MockMultipartFile("data", "filename.txt", TEXT_PLAIN, TEST_FILE_WITH_TWO_RECORDS.getBytes());

		final List<String> resultList = DataReconciliationHelper.getCSVContents(file);
		assertThat(resultList, IsNull.notNullValue());
		assertThat(resultList.size(), is(2));
		assertThat(resultList.get(0), is(IDOC_NUMBER1));
		assertThat(resultList.get(1), is(IDOC_NUMBER2));
	}

	@Test
	public void shouldGetCSVContentsAfterPaddingZeros() throws IOException {
		file = new MockMultipartFile("data", "filename.txt", TEXT_PLAIN, TEST_FILE_WITH_TWO_RECORDS_WITHOUT_PADDING.getBytes());

		final List<String> resultList = DataReconciliationHelper.getCSVContents(file);
		assertThat(resultList, IsNull.notNullValue());
		assertThat(resultList.size(), is(2));
		assertThat(resultList.get(0), is(IDOC_NUMBER1));
		assertThat(resultList.get(1), is(IDOC_NUMBER2));
	}

	@Test
	public void shouldGetCSVContentsIgnoreString() throws IOException {
		file = new MockMultipartFile("data", "filename.txt", TEXT_PLAIN, TEST_FILE_WITH_TWO_RECORDS_WITH_STRING.getBytes());

		final List<String> resultList = DataReconciliationHelper.getCSVContents(file);
		assertThat(resultList, IsNull.notNullValue());
		assertThat(resultList.size(), is(2));
		assertThat(resultList.get(0), is(IDOC_NUMBER1));
		assertThat(resultList.get(1), is(IDOC_NUMBER2));
	}


	@Test
	public void shouldReturnAdditionalRecordsFromLists() throws IOException, ParseException {
		List<String> list1;
		List<String> list2;
		List<String> onlyInList1;
		List<String> onlyInList2;
		list1 = new ArrayList<>();
		onlyInList1 = new ArrayList<>();
		onlyInList2 = new ArrayList<>();
		list1.add(IDOC_NUMBER1);
		list1.add(IDOC_NUMBER3);
		list1.add(IDOC_NUMBER4);
		list1.add(IDOC_NUMBER5);

		list2 = new ArrayList<>();
		list2.add(IDOC_NUMBER1);
		list2.add(IDOC_NUMBER3);
		list2.add(IDOC_NUMBER4);
		list2.add(IDOC_NUMBER6);
		DataReconciliationHelper.compareSortedLists(list1, list2, onlyInList1, onlyInList2);
		assertThat(onlyInList1.size(), is(1));
		assertThat(onlyInList1.get(0), is(IDOC_NUMBER5));

		assertThat(onlyInList2.size(), is(1));
		assertThat(onlyInList2.get(0), is(IDOC_NUMBER6));

	}


	@Test
	public void shouldReturnNoAdditionalRecordsData() throws IOException, ParseException {
		List<String> list1;
		List<String> list2;
		List<String> onlyInList1;
		List<String> onlyInList2;
		list1 = new ArrayList<>();
		onlyInList1 = new ArrayList<>();
		onlyInList2 = new ArrayList<>();
		list1.add(IDOC_NUMBER1);
		list1.add(IDOC_NUMBER3);
		list1.add(IDOC_NUMBER4);
		list1.add(IDOC_NUMBER6);

		list2 = new ArrayList<>();
		list2.add(IDOC_NUMBER1);
		list2.add(IDOC_NUMBER3);
		list2.add(IDOC_NUMBER4);
		list2.add(IDOC_NUMBER6);
		DataReconciliationHelper.compareSortedLists(list1, list2, onlyInList1, onlyInList2);
		assertThat(onlyInList1.size(), is(0));
		assertThat(onlyInList1.size(), is(0));
	}
}
