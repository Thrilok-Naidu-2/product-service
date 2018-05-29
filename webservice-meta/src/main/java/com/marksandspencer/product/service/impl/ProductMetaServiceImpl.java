package com.marksandspencer.product.service.impl;

import com.google.common.collect.Iterators;
import com.google.common.collect.PeekingIterator;
import com.marksandspencer.product.domain.ProductIntegrityData;
import com.marksandspencer.product.domain.response.MessageResponse;
import com.marksandspencer.product.domain.response.ProductCountResponse;
import com.marksandspencer.product.domain.wrappers.response.SourceTransactionIds;
import com.marksandspencer.product.helper.CSVUtils;
import com.marksandspencer.product.repository.ProductIntegrityDataRepository;
import com.marksandspencer.product.repository.ProductRepository;
import com.marksandspencer.product.service.ProductMetaService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Scanner;

@Service
public class ProductMetaServiceImpl implements ProductMetaService {

	private final ProductRepository productRepository;

	private final ProductIntegrityDataRepository productIntegrityDataRepository;


	public ProductMetaServiceImpl(final ProductRepository productRepository, final ProductIntegrityDataRepository productIntegrityDataRepository) {
		this.productRepository = productRepository;
		this.productIntegrityDataRepository = productIntegrityDataRepository;
	}

	@Override
	public ProductCountResponse getProductsCount() {
		return new ProductCountResponse(productRepository.count());
	}

	@Override
	public ProductIntegrityData reconcileProductData(final String fromDate, final String toDate, final MultipartFile multipartFile) throws IOException, ParseException {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
		LocalDate dateFrom = LocalDate.parse(fromDate, formatter);
		LocalDate dateTo = LocalDate.parse(toDate, formatter);
		List<String> sourceTransactionIds = new ArrayList<String>();
		List<String> presentInCSVnotInDB = new ArrayList<String>();
		List<String> presentInDBnotInCSV = new ArrayList<String>();
		MessageResponse message = new MessageResponse();
		List<String> iDocNumberList = getCSVContents(multipartFile);
		iDocNumberList.sort(null);
		List<SourceTransactionIds> productsList = productRepository.findSourceTransactionIdsBetweenDates(dateFrom, dateTo);
		productsList.forEach(product -> {
			sourceTransactionIds.add(product.getSourceTransactionId());
		});

		compareSortedLists(
				iDocNumberList, sourceTransactionIds,
				presentInCSVnotInDB, presentInDBnotInCSV);
		ProductIntegrityData productIntegrityData = new ProductIntegrityData(dateFrom, dateTo, presentInCSVnotInDB, presentInDBnotInCSV, getStatus(presentInCSVnotInDB, presentInDBnotInCSV));
		productIntegrityDataRepository.save(productIntegrityData);

		return productIntegrityData;
	}

	private String getStatus(final List<String> presentInCSVnotInDB, final List<String> presentInDBnotInCSV) {
		String message = "";
		message = !presentInCSVnotInDB.isEmpty() ? "Additional IDocs Present in CSV" : "";
		if (!message.isEmpty()) {
			message += !presentInDBnotInCSV.isEmpty() ? ",Additional IDocs Present in DB" : "";
		} else {
			message += !presentInDBnotInCSV.isEmpty() ? "Additional IDocs Present in DB" : "";
		}

		return message;
	}

	private List<String> getCSVContents(final MultipartFile multipartFile) throws IOException {
		final Scanner scanner;
		scanner = new Scanner(multipartFile.getInputStream());
		List<String> iDocNumberList = new ArrayList<String>();


		while (scanner.hasNext()) {
			List<String> line = CSVUtils.parseLine(scanner.nextLine());
			iDocNumberList.add(line.get(0));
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

