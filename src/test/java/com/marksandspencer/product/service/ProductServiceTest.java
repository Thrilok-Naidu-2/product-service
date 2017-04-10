package com.marksandspencer.product.service;

import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductListing;
import com.marksandspencer.product.exception.ProductAlreadyExistsException;
import com.marksandspencer.product.exception.NoProductFoundException;
import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.repository.ProductRepository;
import com.marksandspencer.product.service.impl.ProductServiceImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class ProductServiceTest {
	
    private static final String PRODUCT_ID = "1234";

	@Test
	public void shouldGetProductListing() {
		final ProductRepository productRepository = mock(ProductRepository.class);
		final ProductServiceImpl productService = new ProductServiceImpl(productRepository);
		when(productRepository.findAll()).thenReturn(Collections.singletonList(ProductFactory.getProduct()));

		final ArrayList<ProductListing> listing = productService.getProductsListings();

		assertThat(listing.size(), is(1));
		assertThat(listing.get(0).getProductId(), is(PRODUCT_ID));
		assertThat(listing.get(0).getName(), is("Black Dress"));
		assertThat(listing.get(0).getDescription(), is("Lovely black dress"));
	}

	@Test
	public void shouldGetProductByProductId() {
		final ProductRepository productRepository = mock(ProductRepository.class);
		final ProductServiceImpl productService = new ProductServiceImpl(productRepository);
		when(productRepository.findByProductId(PRODUCT_ID)).thenReturn(ProductFactory.getProduct());

		final Product product = productService.getProductById(PRODUCT_ID);

		assertNotNull(product);
        assertThat(product.getProductId(), is(PRODUCT_ID));
        assertThat(product.getName(), is("Black Dress"));
        assertThat(product.getDescription(), is("Lovely black dress"));
        assertThat(product.getDepartment(), is("Womenswear"));

    }

	@Test
	public void shouldAddProductToRepository() {
        final ProductRepository productRepository = mock(ProductRepository.class);
        final ProductServiceImpl productService = new ProductServiceImpl(productRepository);
        when(productRepository.save(ProductFactory.getProduct())).thenReturn(ProductFactory.getProduct());

        final Product product = productService.addProduct(ProductFactory.getProduct());

        assertNotNull(product);
        assertThat(product.getProductId(), is(PRODUCT_ID));
        assertThat(product.getName(), is("Black Dress"));
        assertThat(product.getDescription(), is("Lovely black dress"));
        assertThat(product.getDepartment(), is("Womenswear"));
	}

	@Test
	public void shouldUpdateProduct() {
        final ProductRepository productRepository = mock(ProductRepository.class);
        final ProductServiceImpl productService = new ProductServiceImpl(productRepository);
        when(productRepository.findByProductId(ProductFactory.getProduct().getProductId())).thenReturn(ProductFactory.getProduct());

        productService.updateProduct(ProductFactory.getProduct());
		verify(productRepository, times(1)).save(ProductFactory.getProduct());
    }

	@Test
	public void shouldDeleteProductByProductId() {
        final ProductRepository productRepository = mock(ProductRepository.class);
        final ProductServiceImpl productService = new ProductServiceImpl(productRepository);
        when(productRepository.findByProductId(PRODUCT_ID)).thenReturn(ProductFactory.getProduct());

        productService.deleteByProductId(PRODUCT_ID);

        verify(productRepository, atLeastOnce()).delete(PRODUCT_ID);
	}

	@Test
	public void shouldCheckIfProductExistsByProductId_IsTrue() {
	    final ProductRepository productRepository = mock(ProductRepository.class);
        final ProductServiceImpl productService = new ProductServiceImpl(productRepository);
        when(productRepository.findByProductId(PRODUCT_ID)).thenReturn(ProductFactory.getProduct());

        final boolean exists = productService.existsByProductId(PRODUCT_ID);

        assertThat(exists, is(true));
    }

    @Test
    public void shouldCheckIfProductExistsByProductId_IsFalse() {
        final ProductRepository productRepository = mock(ProductRepository.class);
        final ProductServiceImpl productService = new ProductServiceImpl(productRepository);
        when(productRepository.findByProductId("999999")).thenReturn(null);

        final boolean exists = productService.existsByProductId("999999");

        assertThat(exists, is(false));
    }

	@Test
	public void shouldThrowProductAlreadyExistsException() {
		final ProductRepository productRepository = mock(ProductRepository.class);
		final ProductServiceImpl productService = new ProductServiceImpl(productRepository);
		final Product product = new Product();
		product.setProductId(PRODUCT_ID);
		when(productRepository.findByProductId(PRODUCT_ID)).thenReturn(product);
		try {
			productService.addProduct(product);
			fail("Expected an exception to be thrown as the service already exists" );
		} catch (ProductAlreadyExistsException e) {
			assertTrue(e.getMessage().equalsIgnoreCase("The given product already exists"));
		}

	}

	@Test
	public void shouldThrowProductNotFoundException() {
		final ProductRepository productRepository = mock(ProductRepository.class);
		final ProductServiceImpl productService = new ProductServiceImpl(productRepository);
		final Product product = new Product();
		product.setProductId(PRODUCT_ID);
		when(productRepository.findByProductId(PRODUCT_ID)).thenReturn(null);
		try {
			productService.updateProduct(product);
			fail("Expected an exception to be thrown as unable to find the service" );
		} catch (NoProductFoundException e) {
			assertTrue(e.getMessage().equalsIgnoreCase("Unable to find the given Product:1234"));
		}

	}
}
