package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.ProductRequest;
import com.marksandspencer.dataextract.testutils.QueryFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

@ExtendWith(MockitoExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ParallelProductQueryHelperTest {

	@InjectMocks
	ParallelProductQueryHelper parallelProductQueryHelper;

	private ProductRequest productRequest;

	@BeforeEach
	public void setUp() {
		productRequest = new ProductRequest();
	}

	@Test
	public void testQueryForDeliveryData() {
		String actualQuery = parallelProductQueryHelper.getQueryForDeliveryData();
		String expectedQuery = QueryFactory.getQueryForDeliveryData();
		thenAssertDbQueryIsAsExpected(expectedQuery, actualQuery);
	}

	@Test
	public void testQueryForSupplyChainMethod() {
		String actualQuery = parallelProductQueryHelper.getQueryForSupplyChainMethod();
		String expectedQuery = QueryFactory.getQueryForSupplyChainMethod();
		thenAssertDbQueryIsAsExpected(expectedQuery, actualQuery);
	}

	private void thenAssertDbQueryIsAsExpected(String expectedQuery, String actualQuery) {
		assertThat(actualQuery, is(expectedQuery));
	}

}
