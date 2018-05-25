package com.marksandspencer.product.service;

import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.response.ProductCountResponse;
import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.repository.ProductRepository;
import com.marksandspencer.product.service.impl.ProductMetaServiceImpl;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ProductMetaServiceTest {

	@Rule
	public ExpectedException thrown = ExpectedException.none();

	private final Product defaultProduct = ProductFactory.getProduct();

	private ProductMetaService productMetaService;

	private final ProductRepository productRepository = mock(ProductRepository.class);

	@Before
	public void setup() {
		productMetaService = new ProductMetaServiceImpl(productRepository);
	}

	@Test
	@Ignore
	public void shouldGetProductsCount() {
		when(productRepository.count()).thenReturn(100L);
		final ProductCountResponse response = productMetaService.getProductsCount();
		assertThat(response.getCount(), is(100L));
	}

}
