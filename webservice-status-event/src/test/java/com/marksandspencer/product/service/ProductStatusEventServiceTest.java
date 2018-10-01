package com.marksandspencer.product.service;

import com.marksandspencer.product.domain.ProductStatusEvent;
import com.marksandspencer.product.exception.NoProductFoundException;
import com.marksandspencer.product.factory.ProductStatusEventFactory;
import com.marksandspencer.product.repository.ProductStatusEventRepository;
import com.marksandspencer.product.service.impl.ProductStatusEventServiceImpl;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ProductStatusEventServiceTest {

	@Rule
	public ExpectedException thrown = ExpectedException.none();

	private static final String PRODUCT_ID = "1234";

	private static final String STATUS = "05";

	private static final String NOT_FOUND = " could not be found.";

	private final ProductStatusEvent defaultProduct = ProductStatusEventFactory.getProductStatusEvent();

	private final ProductStatusEventRepository productStatusEventRepository = mock(ProductStatusEventRepository.class);

	private ProductStatusEventService productStatusEventService;

	@Before
	public void setup() {
		productStatusEventService = new ProductStatusEventServiceImpl(productStatusEventRepository);
	}

	@Test
	public void shouldGetProductByProductId() {
		when(productStatusEventRepository.findByProductIdAndStatusAndFirstStatusEvent(PRODUCT_ID, STATUS, true)).thenReturn(defaultProduct);

		final ProductStatusEvent product = productStatusEventService.getFirstProductStatusEventByProductIdAndStatus(PRODUCT_ID, STATUS);

		assertNotNull(product);
		assertThat(product.getProductId(), is(PRODUCT_ID));
		assertThat(product.getStatus(), is(STATUS));
		assertThat(product.getAssortmentListType(), is("Outlet"));
		assertThat(product.isFirstStatusEvent(), is(true));
	}

	@Test
	public void shouldThrowNoProductFoundException() {
		final String id = ProductStatusEventFactory.getProductStatusEvent().getProductId();
		when(productStatusEventRepository.findByProductIdAndStatusAndFirstStatusEvent(id, STATUS, true)).thenReturn(null);
		thrown.expect(NoProductFoundException.class);
		thrown.expectMessage("Product with id " + id + NOT_FOUND);
		productStatusEventService.getFirstProductStatusEventByProductIdAndStatus(id, STATUS);
	}

}
