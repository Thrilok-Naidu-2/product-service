package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.Product;
import com.marksandspencer.dataextract.exception.RuntimeExceptionWrapper;
import com.marksandspencer.dataextract.helper.DataExtractUtils;
import com.marksandspencer.dataextract.repository.ProductRepository;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ChunkExtractorTest {

	private static final String JSON_EXTRACT_FILE_PATH = "JSON_EXTRACT_FILE_PATH";

	@Mock
	private ProductRepository productRepository;

	@Mock
	private DataExtractUtils dataExtractUtils;

	@InjectMocks
	private ChunkExtractor chunkExtractor;

	@Mock
	private	Pageable chunkRequest;

	@Mock
	private Page<Product> productsChunk;

	@Mock
	private List<Product> products;

	private ConcurrentHashMap<Pageable, String> chunksWithExtractFiles = new ConcurrentHashMap<>();

	@Test
	public void extractChunk_success() throws IOException {
		when(productRepository.findAll(chunkRequest)).thenReturn(productsChunk);
		when(productsChunk.getContent()).thenReturn(products);
		when(dataExtractUtils.createJsonFile(products)).thenReturn(JSON_EXTRACT_FILE_PATH);

		chunkExtractor.extractChunk(chunkRequest, chunksWithExtractFiles);

		assertEquals(1, chunksWithExtractFiles.size());
		assertEquals(JSON_EXTRACT_FILE_PATH, chunksWithExtractFiles.get(chunkRequest));
	}

	@Test(expected = RuntimeExceptionWrapper.class)
	public void extractChunk_throwsRuntimeExceptionForCheckedExceptions() throws IOException {
		when(productRepository.findAll(chunkRequest)).thenReturn(productsChunk);
		when(productsChunk.getContent()).thenReturn(products);
		when(dataExtractUtils.createJsonFile(products)).thenThrow(new IOException("Test"));

		chunkExtractor.extractChunk(chunkRequest, chunksWithExtractFiles);
	}

}