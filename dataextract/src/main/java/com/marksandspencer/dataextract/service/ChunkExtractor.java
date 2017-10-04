package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.Product;
import com.marksandspencer.dataextract.exception.RuntimeExceptionWrapper;
import com.marksandspencer.dataextract.helper.DataExtractUtils;
import com.marksandspencer.dataextract.repository.ProductRepository;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ChunkExtractor {

	private final Log logger = LogFactory.getLog(getClass());

	private final ProductRepository productRepository;

	private final DataExtractUtils dataExtractUtils;

	@Autowired
	public ChunkExtractor(final ProductRepository productRepository, final DataExtractUtils dataExtractUtils) {
		this.productRepository = productRepository;
		this.dataExtractUtils = dataExtractUtils;
	}

	public void extractChunk(Pageable chunkRequest, ConcurrentHashMap<Pageable, String> chunksWithExtractFiles) {
		try {
			Page<Product> productsChunk = productRepository.findAll(chunkRequest);

			List<Product> products = productsChunk.getContent();

			String jsonExtractFilePath = dataExtractUtils.createJsonFile(products);
			logger.debug("Extract file for chunk [" + chunkRequest.getPageNumber() + "]: " + jsonExtractFilePath);

			chunksWithExtractFiles.put(chunkRequest, jsonExtractFilePath);

		} catch (Throwable throwable) {
			//Need to re-throw the exception as RuntimeException because the caller cannot handle methods references with checked exceptions
			throw new RuntimeExceptionWrapper(throwable);
		}
	}

}
