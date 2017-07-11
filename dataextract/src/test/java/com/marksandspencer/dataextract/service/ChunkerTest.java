package com.marksandspencer.dataextract.service;


import com.marksandspencer.dataextract.configuration.ProductConfig;
import com.marksandspencer.dataextract.repository.ProductRepository;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.springframework.data.domain.Pageable;

import java.util.List;

import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertThat;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ChunkerTest {

	private static final int CHUNK_SIZE = 100;

	@Mock
	private ProductRepository productRepository;

	@Mock
	private ProductConfig productConfig;

	@InjectMocks
	private Chunker chunker;

	@Before
	public void setup() {
		when(productConfig.getChunkSize()).thenReturn(CHUNK_SIZE);
	}

	@Test
	public void noChunkIfNoProduct() {
		when(productRepository.count()).thenReturn(0L);

		List<Pageable> pageRequests = chunker.getChunkRequests();

		assertThat(pageRequests.size(), is(0));
	}

	@Test
	public void lessProductsThenChunkSize() {
		int numberOfProducts = 57;

		when(productRepository.count()).thenReturn((long) numberOfProducts);

		List<Pageable> pageRequests = chunker.getChunkRequests();

		assertThat(pageRequests.size(), is(1));
	}

	@Test
	public void allProductsAreMultipleOfChunkSize() {
		int multiple = 3;

		when(productRepository.count()).thenReturn((long) multiple * CHUNK_SIZE);

		List<Pageable> pageRequests = chunker.getChunkRequests();

		assertThat(pageRequests.size(), is(multiple));
	}

	@Test
	public void lastPageIsNotFull() {
		int multiple = 3;

		int numberOfProducts = (CHUNK_SIZE * multiple) + 2;

		when(productRepository.count()).thenReturn((long) numberOfProducts);

		List<Pageable> pageRequests = chunker.getChunkRequests();

		assertThat(pageRequests.size(), is(multiple + 1));
	}

	@Test
	public void pageSizeAndNumberIsSetProperly() {
		int multiple = 3;

		int numberOfProducts = (CHUNK_SIZE * multiple) + 2;

		when(productRepository.count()).thenReturn((long) numberOfProducts);

		List<Pageable> pageRequests = chunker.getChunkRequests();

		int numberOfPageRequests = pageRequests.size();

		assertThat(numberOfPageRequests, is(multiple + 1));

		for (int index = 0; index < numberOfPageRequests; index++) {
			Pageable pageable = pageRequests.get(index);
			assertThat(pageable.getPageNumber(), is(index));
			assertThat(pageable.getPageSize(), is(CHUNK_SIZE));
		}
	}

	//TODO additional test

}