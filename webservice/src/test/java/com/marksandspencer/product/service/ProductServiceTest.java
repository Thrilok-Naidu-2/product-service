package com.marksandspencer.product.service;

import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductListing;
import com.marksandspencer.product.exception.ProductAlreadyExistsException;
import com.marksandspencer.product.exception.NoProductFoundException;
import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.repository.ProductRepository;
import com.marksandspencer.product.service.impl.ProductServiceImpl;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;


import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;

public class ProductServiceTest {
	
    private static final String productId = "1234";

    private static final String productType = "General";

    private static final String productDescription = "Trousers";

    private static final String active = "Active";

    private static final String barcode = "999999";


    private static final Pageable pageable = null;

	private final String productNo2 = "5678";

	private final List<String> productNos =  Arrays.asList(productId, productNo2);


	@Ignore
	@Test
	public void shouldGetProductListing() {
		final ProductRepository productRepository = mock(ProductRepository.class);
		final ProductServiceImpl productService = new ProductServiceImpl(productRepository);
		when(productRepository.findAll()).thenReturn(Collections.singletonList(ProductFactory.getProduct()));

		final PageImpl<ProductListing> listing = (PageImpl<ProductListing>) productService.getProductsListings(pageable);

		assertThat(listing.getSize(), is(1));
		assertThat(listing.getContent().get(0).getProductId(), is(productId));
		assertThat(listing.getContent().get(0).getProductType(), is(productType));
		assertThat(listing.getContent().get(0).getProductDescription(), is(productDescription));
	}

	@Test
	public void shouldGetProductByProductId() {
		final ProductRepository productRepository = mock(ProductRepository.class);
		final ProductServiceImpl productService = new ProductServiceImpl(productRepository);
		when(productRepository.findByProductId(productId)).thenReturn(ProductFactory.getProduct());

		final Product product = productService.getProductByProductId(productId);

		assertNotNull(product);
        assertThat(product.getProductId(), is(productId));
        assertThat(product.getProductType(), is(productType));
        assertThat(product.getProductDescription(), is(productDescription));
        assertThat(product.getProductCategory(), is("Casual Wear"));
    }

	@Test
	public void shouldThrowNoProductFoundException() {
		final ProductRepository productRepository = mock(ProductRepository.class);
		final ProductServiceImpl productService = new ProductServiceImpl(productRepository);
		final String id = ProductFactory.getProduct().getProductId();
		when(productRepository.findByProductId(id)).thenReturn(null);

		try {
			productService.getProductByProductId(id);
			fail("Expected an exception to be thrown as the product does not exist" );
		} catch (NoProductFoundException e) {
			assertTrue(e.getMessage().equalsIgnoreCase("Product with id " + id + " could not be found."));
		}
	}

	@Test
	public void shouldAddProductToRepository() {
        final ProductRepository productRepository = mock(ProductRepository.class);
        final ProductServiceImpl productService = new ProductServiceImpl(productRepository);
        when(productRepository.save(ProductFactory.getProduct())).thenReturn(ProductFactory.getProduct());

        final Product product = productService.addProduct(ProductFactory.getProduct());

        assertNotNull(product);
        assertThat(product.getProductId(), is(productId));
        assertThat(product.getProductType(), is(productType));
        assertThat(product.getProductDescription(), is(productDescription));
        assertThat(product.getProductCategory(), is("Casual Wear"));
	}

	@Test
	public void shouldUpdateProduct() {
        final ProductRepository productRepository = mock(ProductRepository.class);
        final ProductServiceImpl productService = new ProductServiceImpl(productRepository);
        final Product product = ProductFactory.getProduct();
        when(productRepository.findByProductId(productId)).thenReturn(product);

        productService.updateProduct(product);
		verify(productRepository, times(1)).save(product);
    }

	@Test
	public void shouldDeleteProductByProductId() {
        final ProductRepository productRepository = mock(ProductRepository.class);
        final ProductServiceImpl productService = new ProductServiceImpl(productRepository);
        when(productRepository.findByProductId(productId)).thenReturn(ProductFactory.getProduct());

        productService.deleteByProductId(productId);

        verify(productRepository, atLeastOnce()).delete(productId);
	}

	@Test
	public void shouldCheckIfProductExistsByProductId_IsTrue() {
	    final ProductRepository productRepository = mock(ProductRepository.class);
        final ProductServiceImpl productService = new ProductServiceImpl(productRepository);
        when(productRepository.findByProductId(productId)).thenReturn(ProductFactory.getProduct());

        final boolean exists = productService.existsByProductId(productId);

        assertThat(exists, is(true));
    }

    @Test
    public void shouldCheckIfProductExistsByProductId_IsFalse() {
        final ProductRepository productRepository = mock(ProductRepository.class);
        final ProductServiceImpl productService = new ProductServiceImpl(productRepository);
        when(productRepository.findByProductId(productId)).thenReturn(null);

        final boolean exists = productService.existsByProductId(productId);

        assertThat(exists, is(false));
    }

	@Test
	public void shouldGetProductByBarcodeAndStatus() {
		final ProductRepository productRepository = mock(ProductRepository.class);
		final ProductServiceImpl productService = new ProductServiceImpl(productRepository);
        final Product product = ProductFactory.getProduct();

		when(productRepository.findProductByBarcodeAndStatus(barcode, active)).thenReturn(product);

		productService.getProductByBarcodeAndStatus(barcode, active);
        verify(productRepository, times(1)).findProductByBarcodeAndStatus(barcode, active);
	}

	@Test
	public void shouldThrowProductAlreadyExistsException() {
		final ProductRepository productRepository = mock(ProductRepository.class);
		final ProductServiceImpl productService = new ProductServiceImpl(productRepository);
		final Product product = new Product();
		product.setProductId(productId);
		when(productRepository.findByProductId(productId)).thenReturn(product);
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
		product.setProductId(productId);
		when(productRepository.findByProductId(productId)).thenReturn(null);
		try {
			productService.updateProduct(product);
			fail("Expected an exception to be thrown as unable to find the service" );
		} catch (NoProductFoundException e) {
			assertTrue(e.getMessage().equalsIgnoreCase("Unable to find the given Product:1234"));
		}
	}

	@Test
	public void shouldGetProductListingForDescriptionAndCodeRegex() {
		final ProductRepository productRepository = mock(ProductRepository.class);
		final ProductServiceImpl productService = new ProductServiceImpl(productRepository);
		final String description = "myProduct";
		final String code = "123";
		final PageRequest pageRequest = new PageRequest(0, 2);
		when(productRepository.findByProductDescriptionMatchesRegexAndProductIdMatchesRegex(pageRequest, description, code)).thenReturn(ProductFactory.getPageProductsList());

		final PageImpl<ProductListing> listing = productService.searchProducts(description, code, pageRequest);

		verify(productRepository, times(1)).findByProductDescriptionMatchesRegexAndProductIdMatchesRegex(pageRequest, description, code);
		assertThat(listing.getContent().size(), is(2));
		assertThat(listing.getContent().get(0).getProductId(), is(productId));
		assertThat(listing.getContent().get(0).getProductType(), is(productType));
		assertThat(listing.getContent().get(0).getProductDescription(), is(productDescription));

	}

	@Test
	public void shouldGetProductListingForDescriptionRegex() {
		final ProductRepository productRepository = mock(ProductRepository.class);
		final ProductServiceImpl productService = new ProductServiceImpl(productRepository);
		final String description = "myProduct";
		final String code = "";
		final PageRequest pageRequest = new PageRequest(0, 2);
		when(productRepository.findByProductDescriptionMatchesRegex(pageRequest, description)).thenReturn(ProductFactory.getPageProductsList());

		final PageImpl<ProductListing> listing = productService.searchProducts(description, code, pageRequest);

		verify(productRepository, times(1)).findByProductDescriptionMatchesRegex(pageRequest, description);
		assertThat(listing.getContent().size(), is(2));
		assertThat(listing.getContent().get(0).getProductId(), is(productId));
		assertThat(listing.getContent().get(0).getProductType(), is(productType));
		assertThat(listing.getContent().get(0).getProductDescription(), is(productDescription));

	}

	@Test
	public void shouldGetProductListingForCodeRegex() {
		final ProductRepository productRepository = mock(ProductRepository.class);
		final ProductServiceImpl productService = new ProductServiceImpl(productRepository);
		final String description = "";
		final String code = "123";
		final PageRequest pageRequest = new PageRequest(0, 2);
		when(productRepository.findByProductIdMatchesRegex(pageRequest, code)).thenReturn(ProductFactory.getPageProductsList());

		final PageImpl<ProductListing> listing = productService.searchProducts(description, code, pageRequest);

		verify(productRepository, times(1)).findByProductIdMatchesRegex(pageRequest, code);
		assertThat(listing.getContent().size(), is(2));
		assertThat(listing.getContent().get(0).getProductId(), is(productId));
		assertThat(listing.getContent().get(0).getProductType(), is(productType));
		assertThat(listing.getContent().get(0).getProductDescription(), is(productDescription));

	}

	@Test
	public void shouldGetProductListingForEmptyDescriptionAndCodeRegex() {
		final ProductRepository productRepository = mock(ProductRepository.class);
		final ProductServiceImpl productService = new ProductServiceImpl(productRepository);
		final String description = "";
		final String code = "";
		final PageRequest pageRequest = new PageRequest(0, 2);

		final PageImpl<ProductListing> listing = productService.searchProducts(description, code, pageRequest);

		assertTrue(listing.getContent().size() == 0);

		verifyZeroInteractions(productRepository);
	}

	@Test
	public void shouldGetProductByProductIdList() {
		final ProductRepository productRepository = mock(ProductRepository.class);
		final ProductServiceImpl productService = new ProductServiceImpl(productRepository);
		when(productRepository.findByProductIdIn(productNos)).thenReturn(ProductFactory.getProductsList());

		final List<Product> listing = productService.getProductByProductId(productNos);

		assertTrue(listing.size() == 2);
	}
}
