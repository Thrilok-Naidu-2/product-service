package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.configuration.ProductConfig;
import com.marksandspencer.dataextract.exception.ChunkExtractException;
import com.marksandspencer.dataextract.repository.ProductRepository;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static java.lang.Math.max;
import static java.lang.Math.min;
import static java.util.stream.Collectors.toList;
import static org.springframework.util.Assert.notNull;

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

		int chunkSize = productConfig.getChunkSize();

		long numberOfChunks = count / chunkSize;

		long lastChunkSize = count % chunkSize;

		numberOfChunks = lastChunkSize > 0 ? numberOfChunks + 1 : numberOfChunks;

		int firstChunkNo = 0;

		//TODO test code should not be mixed with production code. Should be refactored.
		if (productConfig.isTestMode()) {
			firstChunkNo = productConfig.getFirstChunkNo();
			int maxNumOfChunks = productConfig.getMaxNumOfChunks();
			logger.debug("Test mode enabled; firstChunkNo: " + firstChunkNo + "; maxNumOfChunks: " +  maxNumOfChunks);

			numberOfChunks = min(maxNumOfChunks, max(0, numberOfChunks - firstChunkNo));
		}

		logger.debug("Count: " + count + "; Chunk size: " + chunkSize + "; Starting from: " + firstChunkNo + "; Number of chunks: " + numberOfChunks);

		List<Pageable> chunkRequests = new ArrayList<>((int) numberOfChunks);

		for (int index = 0; index < numberOfChunks; index++) {
			chunkRequests.add(new PageRequest(firstChunkNo + index, chunkSize));
		}

		return chunkRequests;
	}

	public void verifyAllChunksSucceeded(List<Pageable> chunkRequests, Map<Pageable, String> chunksWithExtractFiles) {
		notNull(chunkRequests);
		notNull(chunksWithExtractFiles);

		if (chunkRequests.size() != chunksWithExtractFiles.size()) {
			List<Pageable> failedChunks = getFailedChunks(chunkRequests, chunksWithExtractFiles);
			List<Integer> failedChunkIds = failedChunks.stream().map(Pageable::getPageNumber).sorted().collect(toList());
			throw new ChunkExtractException("The following chunk(s) failed: " + failedChunkIds);
		}
	}

	private List<Pageable> getFailedChunks(List<Pageable> chunkRequests, Map<Pageable, String> chunksWithExtractFiles) {
		Set<Pageable> processedChunks = chunksWithExtractFiles.keySet();
		return chunkRequests.stream().filter(pr -> !processedChunks.contains(pr)).collect(toList());
	}


	public List<String> getChunkExtractFilesInOrder(Map<Pageable, String> chunksWithExtractFiles) {
		notNull(chunksWithExtractFiles);

		List<Pageable> chunksInOrder = getChunksInOrder(chunksWithExtractFiles);
		return chunksInOrder.stream().map(chunksWithExtractFiles::get).collect(toList());
	}

	private List<Pageable> getChunksInOrder(Map<Pageable, String> chunksWithExtractFiles) {
		return chunksWithExtractFiles.keySet().stream().sorted(Comparator.comparing(Pageable::getPageNumber)).collect(toList());
	}

}
