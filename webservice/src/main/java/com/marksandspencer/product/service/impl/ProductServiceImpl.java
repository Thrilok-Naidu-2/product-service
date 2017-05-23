package com.marksandspencer.product.service.impl;

import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductListing;
import com.marksandspencer.product.exception.NoProductFoundException;
import com.marksandspencer.product.exception.ProductAlreadyExistsException;
import com.marksandspencer.product.repository.ProductRepository;
import com.marksandspencer.product.service.ProductService;
import org.apache.commons.lang.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

	private final ProductRepository productRepository;


	public ProductServiceImpl(final ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	@Override
	public Page<ProductListing> getProductsListings(final Pageable pageable) {
		final Page<Product> pageProduct = productRepository.findAll(pageable);
		final Page<ProductListing> pageProductListing = pageProduct.map(r -> new ProductListing(r.getProductId(), r.getProductDescription(), r.getProductType()));
		return pageProductListing;
	}

	@Override
	public Product getProductByProductId(final String productId) {
		final Product product = productRepository.findByProductId(productId);
		if (product == null) {
			throw new NoProductFoundException("Product with id " + productId + " could not be found.");
		}
		return product;
	}

	public List<Product> getProductByAttribute(final String attribute, final List<String> values) {
		return productRepository.findByAttributeIn(attribute, values);
	}

	@Override
	public Product addProduct(final Product product) {
		if (this.existsByProductId(product.getProductId())) {
			throw new ProductAlreadyExistsException("The given product already exists");
		}
		save(product);
		return product;
	}

	@Override
	public Product updateProduct(final Product product) {
		if (this.existsByProductId(product.getProductId())) {
			product.setProductId(this.getProductByProductId(product.getProductId()).getProductId());
			save(product);
		} else {
			throw new NoProductFoundException("Unable to find the given Product:" + product.getProductId());
		}
		return product;
	}

	@Override
	public boolean existsByProductId(final String productId) {
		return productRepository.findByProductId(productId) != null && StringUtils.isNotEmpty(productRepository.findByProductId(productId).getProductId());
	}

	@Override
	public void deleteByProductId(final String productId) {
		productRepository.delete(productRepository.findByProductId(productId).getProductId());
	}

	@Override
	public Product getProductByBarcodeAndStatus(final String barcode, final String status) {
		return productRepository.findProductByBarcodeAndStatus(barcode, status);
	}

	@Override
	public PageImpl<ProductListing> searchProducts(final String productDescription, final String productCode, final Pageable pageable) {

		PageImpl<Product> pageProduct = new PageImpl<>(new ArrayList<>());
		if (StringUtils.isNotEmpty(productDescription) && StringUtils.isNotEmpty(productCode)) {
			pageProduct = productRepository.findByProductDescriptionMatchesRegexAndProductIdMatchesRegex(pageable, productDescription, productCode);
		} else if (StringUtils.isNotEmpty(productDescription) && StringUtils.isEmpty(productCode)) {
			pageProduct = productRepository.findByProductDescriptionMatchesRegex(pageable, productDescription);
		} else if (StringUtils.isEmpty(productDescription) && StringUtils.isNotEmpty(productCode)) {
			pageProduct = productRepository.findByProductIdMatchesRegex(pageable, productCode);
		}
		final Page<ProductListing> pageProductListing = pageProduct.map(r -> new ProductListing(r.getProductId(), r.getProductDescription(), r.getProductType()));
		return (PageImpl<ProductListing>) pageProductListing;

	}

	private void save(final Product Product) {
        productRepository.save(Product);
    }
}
