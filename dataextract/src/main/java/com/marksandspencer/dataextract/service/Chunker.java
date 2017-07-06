package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.repository.ProductRepository;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class Chunker {

	private final Log logger = LogFactory.getLog(getClass());

	private int chunkSize = 10000;

	private final ProductRepository productRepository;

	public Chunker(final ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	public List<Pageable> getPageRequests() {
		long count = productRepository.count();
		logger.debug("Count: " + count);
		logger.debug("Chunk size: " + chunkSize);

		long numberOfpages = count / chunkSize;

		long lastPageSize = count % chunkSize;

		numberOfpages = lastPageSize > 0 ? numberOfpages + 1 : numberOfpages;

		int max = 20;
		numberOfpages = numberOfpages > max ? max : numberOfpages;

		logger.debug("Number of pages: " + numberOfpages);

		List<Pageable> pageRequests = new ArrayList<>((int) numberOfpages);

		for (int index = 0; index < numberOfpages; index++) {
			pageRequests.add(new PageRequest(index, chunkSize));
		}

		return pageRequests;
	}
}
