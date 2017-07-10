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

import static java.lang.Math.max;
import static java.lang.Math.min;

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

	public List<Pageable> getChunkRequests() {
		long count = productRepository.count();
		logger.debug("Count: " + count);

		int chunkSize = productConfig.getChunkSize();
		logger.debug("Chunk size: " + chunkSize);

		long numberOfChunks = count / chunkSize;

		long lastChunkSize = count % chunkSize;

		numberOfChunks = lastChunkSize > 0 ? numberOfChunks + 1 : numberOfChunks;

		int offset = 0; //This will take effect only if test mode is enabled. Not the nicest mixing with prod code, would be good to improve later

		if (productConfig.isTestMode()) {
			offset = productConfig.getFirstChunkNo();
			int maxNumOfChunks = productConfig.getMaxNumOfChunks();

			numberOfChunks = min(maxNumOfChunks, max(0, numberOfChunks - offset));

			logger.debug("Test mode enabled; firstChunkNo: " + offset + "; maxNumOfChunks: " +  maxNumOfChunks);
		}

		logger.debug("Number of chunks: " + numberOfChunks + ", starting from: " + offset);

		List<Pageable> chunkRequests = new ArrayList<>((int) numberOfChunks);

		for (int index = 0; index < numberOfChunks; index++) {
			chunkRequests.add(new PageRequest(offset + index, chunkSize));
		}

		return chunkRequests;
	}
}
