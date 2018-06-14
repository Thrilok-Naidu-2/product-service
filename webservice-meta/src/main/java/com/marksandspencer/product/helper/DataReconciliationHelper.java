package com.marksandspencer.product.helper;

import com.google.common.collect.Iterators;
import com.google.common.collect.PeekingIterator;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Scanner;


public class DataReconciliationHelper {

	public static List<String> getCSVContents(final MultipartFile multipartFile) throws IOException {
		final Scanner scanner;
		scanner = new Scanner(multipartFile.getInputStream());
		List<String> iDocNumberList = new ArrayList<String>();


		while (scanner.hasNext()) {
			List<String> line = CSVUtils.parseLine(scanner.nextLine());
			if (StringUtils.isNumeric(line.get(0))) {
				// Format Idoc number to 16 digit string with preceding zeros to make it equal with data in mongodb
				String formatted = String.format("%016d", Integer.parseUnsignedInt(line.get(0)));
				iDocNumberList.add(formatted);
			}
		}
		scanner.close();
		return iDocNumberList;
	}

	public static <T extends Comparable<? super T>> void compareSortedLists(
			Iterable<T> list1, Iterable<T> list2,
			Collection<T> onlyInList1, Collection<T> onlyInList2) {
		PeekingIterator<T> it1 = Iterators.peekingIterator(list1.iterator());
		PeekingIterator<T> it2 = Iterators.peekingIterator(list2.iterator());
		while (it1.hasNext() && it2.hasNext()) {
			int comp = it1.peek().compareTo(it2.peek());
			if (comp < 0) {
				onlyInList1.add(it1.next());
			} else if (comp > 0) {
				onlyInList2.add(it2.next());
			} else /* comp == 0 */ {
				it1.next();
				it2.next();
			}
		}
		it1.forEachRemaining(onlyInList1::add);
		it2.forEachRemaining(onlyInList2::add);
	}
}
