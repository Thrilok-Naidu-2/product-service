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
	
    private static final String articleNo = "1234";

    private static final String articleType = "General";

    private static final String articleDescription = "Trousers";

    private static final String active = "Active";

    private static final String barcode = "999999";


    private static final Pageable pageable = null;

	private final String articleNo2 = "5678";

	private final List<String> articleNos =  Arrays.asList(articleNo, articleNo2);


	@Ignore
	@Test
	public void shouldGetProductListing() {
		final ProductRepository productRepository = mock(ProductRepository.class);
		final ProductServiceImpl productService = new ProductServiceImpl(productRepository);
		when(productRepository.findAll()).thenReturn(Collections.singletonList(ProductFactory.getProduct()));

		final PageImpl<ProductListing> listing = (PageImpl<ProductListing>) productService.getProductsListings(pageable);

		assertThat(listing.getSize(), is(1));
		assertThat(listing.getContent().get(0).getArticleNo(), is(articleNo));
		assertThat(listing.getContent().get(0).getArticleType(), is(articleType));
		assertThat(listing.getContent().get(0).getArticleDescription(), is("Trousers"));
	}

	@Test
	public void shouldGetProductByArticleNo() {
		final ProductRepository productRepository = mock(ProductRepository.class);
		final ProductServiceImpl productService = new ProductServiceImpl(productRepository);
		when(productRepository.findByArticleNo(articleNo)).thenReturn(ProductFactory.getProduct());

		final Product product = productService.getProductByArticleNo(articleNo);

		assertNotNull(product);
        assertThat(product.getArticleNo(), is(articleNo));
        assertThat(product.getArticleType(), is(articleType));
        assertThat(product.getArticleDescription(), is(articleDescription));
        assertThat(product.getArticleCategory(), is("Casual Wear"));
    }

	@Test
	public void shouldAddProductToRepository() {
        final ProductRepository productRepository = mock(ProductRepository.class);
        final ProductServiceImpl productService = new ProductServiceImpl(productRepository);
        when(productRepository.save(ProductFactory.getProduct())).thenReturn(ProductFactory.getProduct());

        final Product product = productService.addProduct(ProductFactory.getProduct());

        assertNotNull(product);
        assertThat(product.getArticleNo(), is(articleNo));
        assertThat(product.getArticleType(), is(articleType));
        assertThat(product.getArticleDescription(), is(articleDescription));
        assertThat(product.getArticleCategory(), is("Casual Wear"));
	}

	@Test
	public void shouldUpdateProduct() {
        final ProductRepository productRepository = mock(ProductRepository.class);
        final ProductServiceImpl productService = new ProductServiceImpl(productRepository);
        final Product product = ProductFactory.getProduct();
        when(productRepository.findByArticleNo(articleNo)).thenReturn(product);

        productService.updateProduct(ProductFactory.getProduct());
		verify(productRepository, times(1)).save(product);
    }

	@Test
	public void shouldDeleteProductByProductId() {
        final ProductRepository productRepository = mock(ProductRepository.class);
        final ProductServiceImpl productService = new ProductServiceImpl(productRepository);
        when(productRepository.findByArticleNo(articleNo)).thenReturn(ProductFactory.getProduct());

        productService.deleteByArticleNo(articleNo);

        verify(productRepository, atLeastOnce()).delete(articleNo);
	}

	@Test
	public void shouldCheckIfProductExistsByProductId_IsTrue() {
	    final ProductRepository productRepository = mock(ProductRepository.class);
        final ProductServiceImpl productService = new ProductServiceImpl(productRepository);
        when(productRepository.findByArticleNo(articleNo)).thenReturn(ProductFactory.getProduct());

        final boolean exists = productService.existsByArticleNo(articleNo);

        assertThat(exists, is(true));
    }

    @Test
    public void shouldCheckIfProductExistsByProductId_IsFalse() {
        final ProductRepository productRepository = mock(ProductRepository.class);
        final ProductServiceImpl productService = new ProductServiceImpl(productRepository);
        when(productRepository.findByArticleNo(articleNo)).thenReturn(null);

        final boolean exists = productService.existsByArticleNo(articleNo);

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
		product.setArticleNo(articleNo);
		when(productRepository.findByArticleNo(articleNo)).thenReturn(product);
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
		product.setArticleNo(articleNo);
		when(productRepository.findByArticleNo(articleNo)).thenReturn(null);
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
		when(productRepository.findByArticleDescriptionMatchesRegexAndArticleNoMatchesRegex(pageRequest, description, code)).thenReturn(ProductFactory.getPageProductsList());

		final PageImpl<ProductListing> listing = productService.searchProducts(description, code, pageRequest);

		verify(productRepository, times(1)).findByArticleDescriptionMatchesRegexAndArticleNoMatchesRegex(pageRequest, description, code);
		assertThat(listing.getContent().size(), is(2));
		assertThat(listing.getContent().get(0).getArticleNo(), is(articleNo));
		assertThat(listing.getContent().get(0).getArticleType(), is(articleType));
		assertThat(listing.getContent().get(0).getArticleDescription(), is(articleDescription));



	}

	@Test
	public void shouldGetProductListingForDescriptionRegex() {
		final ProductRepository productRepository = mock(ProductRepository.class);
		final ProductServiceImpl productService = new ProductServiceImpl(productRepository);
		final String description = "myProduct";
		final String code = "";
		final PageRequest pageRequest = new PageRequest(0, 2);
		when(productRepository.findByArticleDescriptionMatchesRegex(pageRequest, description)).thenReturn(ProductFactory.getPageProductsList());


		final PageImpl<ProductListing> listing = productService.searchProducts(description, code, pageRequest);

		verify(productRepository, times(1)).findByArticleDescriptionMatchesRegex(pageRequest, description);
		assertThat(listing.getContent().size(), is(2));
		assertThat(listing.getContent().get(0).getArticleNo(), is(articleNo));
		assertThat(listing.getContent().get(0).getArticleType(), is(articleType));
		assertThat(listing.getContent().get(0).getArticleDescription(), is("Trousers"));

	}

	@Test
	public void shouldGetProductListingForCodeRegex() {
		final ProductRepository productRepository = mock(ProductRepository.class);
		final ProductServiceImpl productService = new ProductServiceImpl(productRepository);
		final String description = "";
		final String code = "123";
		final PageRequest pageRequest = new PageRequest(0, 2);
		when(productRepository.findByArticleNoMatchesRegex(pageRequest, code)).thenReturn(ProductFactory.getPageProductsList());

		final PageImpl<ProductListing> listing = productService.searchProducts(description, code, pageRequest);

		verify(productRepository, times(1)).findByArticleNoMatchesRegex(pageRequest, code);
		assertThat(listing.getContent().size(), is(2));
		assertThat(listing.getContent().get(0).getArticleNo(), is(articleNo));
		assertThat(listing.getContent().get(0).getArticleType(), is(articleType));
		assertThat(listing.getContent().get(0).getArticleDescription(), is("Trousers"));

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
	public void shouldGetProductByProductId() {
		final ProductRepository productRepository = mock(ProductRepository.class);
		final ProductServiceImpl productService = new ProductServiceImpl(productRepository);
		when(productRepository.findByArticleNoIn(articleNos)).thenReturn(ProductFactory.getProductsList());

		final List<Product> listing = productService.getProductByArticleNo(articleNos);

		assertTrue(listing.size() == 2);
	}
}
