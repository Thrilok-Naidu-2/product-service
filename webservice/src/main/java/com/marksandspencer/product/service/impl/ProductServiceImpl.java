package com.marksandspencer.product.service.impl;

import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductListing;
import com.marksandspencer.product.exception.NoProductFoundException;
import com.marksandspencer.product.exception.ProductAlreadyExistsException;
import com.marksandspencer.product.repository.ProductRepository;
import com.marksandspencer.product.service.ProductService;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl implements ProductService {

	private final ProductRepository productRepository;


	public ProductServiceImpl(final ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	@Override
	public ArrayList<ProductListing> getProductsListings() {
		return getProductListings(new ArrayList<>(productRepository.findAll()));
	}

	@Override
	public Product getProductByProductId(final String productId) {
		return productRepository.findByProductId(productId);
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
	public ArrayList<ProductListing> searchProducts(final String productDescription, final String productId) {

		if (StringUtils.isNotEmpty(productDescription) && StringUtils.isNotEmpty(productId)) {
			return getProductListings(new ArrayList<>(productRepository.findByProductDescriptionMatchesRegexAndProductIdMatchesRegex(productDescription, productId)));
		} else if (StringUtils.isNotEmpty(productDescription) && StringUtils.isEmpty(productId)) {
			return getProductListings(new ArrayList<>(productRepository.findByProductDescriptionMatchesRegex(productDescription)));
		} else if (StringUtils.isEmpty(productDescription) && StringUtils.isNotEmpty(productId)) {
			return getProductListings(new ArrayList<>(productRepository.findByProductIdMatchesRegex(productId)));
		} else return new ArrayList<ProductListing>();

	}

	private void save(final Product Product) {
        productRepository.save(Product);
    }

	private ArrayList<ProductListing> getProductListings(final ArrayList<Product> products) {
		return products.stream()
				.map(r -> new ProductListing(r.getProductId(), r.getProductDescription(), r.getProductType()))
				.collect(Collectors.toCollection(ArrayList::new));
	}
}
