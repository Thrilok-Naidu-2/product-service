package com.marksandspencer.product.service;


import com.marksandspencer.product.domain.projections.ProductWithDeliveryData;
import com.marksandspencer.product.exception.NoProductFoundException;
import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.repository.ProductRepository;
import com.marksandspencer.product.service.impl.SupplyChainServiceImpl;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import static org.junit.Assert.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class SupplyChainServiceTest {

	@Rule
	public ExpectedException thrown = ExpectedException.none();

	private final ProductWithDeliveryData defaultProduct = ProductFactory.getProductWithDeliveryData();

	private static final String PRODUCT_ID = "1234";

	private final ProductRepository productRepository = mock(ProductRepository.class);

	private SupplyChainService supplyChainService;

	private static final String NOT_FOUND = " could not be found.";

	@Before
	public void setup() {
		supplyChainService = new SupplyChainServiceImpl(productRepository);
	}


	@Test
	public void shouldGetDeliveryDataByProductId() {
		when(productRepository.findDeliveryDataByProductId(PRODUCT_ID)).thenReturn(defaultProduct);
		final ProductWithDeliveryData productWithDeliveryData = supplyChainService.getDeliveryDataByProductId(PRODUCT_ID);
		assertNotNull(productWithDeliveryData);
	}

	@Test
	public void shouldGetProductByProductId() {
		when(productRepository.findDeliveryDataByProductId(PRODUCT_ID)).thenReturn(defaultProduct);
		final ProductWithDeliveryData productWithDeliveryData = supplyChainService.getDeliveryDataByProductId(PRODUCT_ID);
		assertNotNull(productWithDeliveryData);
		assertThat(productWithDeliveryData.getProductId(), is("1234"));
		assertEquals(productWithDeliveryData.getDeliveryData().getDeliveryMethod(), "A");
		assertEquals(productWithDeliveryData.getDeliveryData().getDelMethDesc(), "Ambient");
		assertEquals(productWithDeliveryData.getDeliveryData().getFutureDeliveryMethod(), "A");
		assertEquals(productWithDeliveryData.getDeliveryData().getFutDelMethDesc(), "Ambient");
		assertNotNull(productWithDeliveryData.getDeliveryData().getFutDelMethDate());
	}

	@Test
	public void shouldThrowNoProductFoundException() {
		final String id = ProductFactory.getProduct().getProductId();
		when(productRepository.findByProductId(id)).thenReturn(null);
		thrown.expect(NoProductFoundException.class);
		thrown.expectMessage("deliverydata with id " + id + NOT_FOUND);
		supplyChainService.getDeliveryDataByProductId(id);
	}
}
