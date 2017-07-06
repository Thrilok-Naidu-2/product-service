package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.configuration.ProductConfig;
import com.marksandspencer.dataextract.repository.ProductRepository;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class Chunker {

	private final Log logger = LogFactory.getLog(getClass());

	private final ProductRepository productRepository;

	private final ProductConfig productConfig;

	@Autowired
	public Chunker(final ProductRepository productRepository, ProductConfig productConfig) {
		this.productRepository = productRepository;
		this.productConfig = productConfig;
	}

	public List<Pageable> getPageRequests() {
		long count = productRepository.count();
		logger.debug("Count: " + count);

		int chunkSize = productConfig.getChunkSize();
		logger.debug("Chunk size: " + chunkSize);

		long numberOfpages = count / chunkSize;

		long lastPageSize = count % chunkSize;

		numberOfpages = lastPageSize > 0 ? numberOfpages + 1 : numberOfpages;

		//TODO: this is just for tests, remove after that
//		int max = 2;
//		numberOfpages = numberOfpages > max ? max : numberOfpages;

		logger.debug("Number of pages: " + numberOfpages);

		List<Pageable> pageRequests = new ArrayList<>((int) numberOfpages);

		for (int index = 0; index < numberOfpages; index++) {
			pageRequests.add(new PageRequest(index, chunkSize));
		}

		return pageRequests;
	}
}
