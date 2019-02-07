package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.ProductRequest;
import com.marksandspencer.dataextract.testutils.QueryFactory;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.runners.MockitoJUnitRunner;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;


@RunWith(MockitoJUnitRunner.class)
public class ParallelProductQueryHelperTest {

	@InjectMocks
	ParallelProductQueryHelper parallelProductQueryHelper;

	private ProductRequest productRequest;

	@Before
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
