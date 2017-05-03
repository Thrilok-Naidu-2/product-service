package com.marksandspencer.product.service.impl;

import com.marksandspencer.product.domain.PageWrapper;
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
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl implements ProductService {

	private final ProductRepository productRepository;


	public ProductServiceImpl(final ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	@Override
	public Page<ProductListing> getProductsListings(final Pageable pageable) {
		final Page<Product> pageProduct = productRepository.findAll(pageable);
		// now make the page ProductListing object
		final Page<ProductListing> pageProductListing = pageProduct.map(r -> new ProductListing(r.getArticleNo(), r.getArticleDescription(), r.getArticleType()));
		//final PageImpl pageImpl = (PageImpl<ProductListing>) pageProductListing;
		//final PageWrapper pageImpl = (PageWrapper<ProductListing>) pageProductListing;
		return pageProductListing;
	}

	@Override
	public Product getProductByArticleNo(final String articleNo) {
		return productRepository.findByArticleNo(articleNo);
	}

	@Override
	public Product addProduct(final Product product) {
		if (this.existsByArticleNo(product.getArticleNo())) {
			throw new ProductAlreadyExistsException("The given product already exists");
		}
		save(product);
		return product;
	}

	@Override
	public Product updateProduct(final Product product) {
		if (this.existsByArticleNo(product.getArticleNo())) {
			product.setArticleNo(this.getProductByArticleNo(product.getArticleNo()).getArticleNo());
			save(product);
		} else {
			throw new NoProductFoundException("Unable to find the given Product:" + product.getArticleNo());
		}
		return product;
	}

	@Override
	public boolean existsByArticleNo(final String articleNo) {
		return productRepository.findByArticleNo(articleNo) != null && StringUtils.isNotEmpty(productRepository.findByArticleNo(articleNo).getArticleNo());
	}

	@Override
	public void deleteByArticleNo(final String articleNo) {
		productRepository.delete(productRepository.findByArticleNo(articleNo).getArticleNo());
	}

	@Override
	public Product getProductByBarcodeAndStatus(final String barcode, final String status) {
		return productRepository.findProductByBarcodeAndStatus(barcode, status);
	}

	/*@Override
	public ArrayList<ProductListing> searchProducts(final Pageable pageable, final String productDescription, final String productCode) {

		if (StringUtils.isNotEmpty(productDescription) && StringUtils.isNotEmpty(productCode)) {
			return getProductListings(new ArrayList<>(productRepository.findByArticleDescriptionMatchesRegexAndArticleNoMatchesRegex(productDescription, productCode)));
		} else if (StringUtils.isNotEmpty(productDescription) && StringUtils.isEmpty(productCode)) {
			return getProductListings(new ArrayList<>(productRepository.findByArticleDescriptionMatchesRegex(productDescription)));
		} else if (StringUtils.isEmpty(productDescription) && StringUtils.isNotEmpty(productCode)) {
			return getProductListings(new ArrayList<>(productRepository.findByArticleNoMatchesRegex(productCode)));
		} else return new ArrayList<ProductListing>();

	}*/

	@Override
	public PageImpl<ProductListing> searchProducts(final String productDescription, final String productCode, final Pageable pageable) {

		PageImpl<Product> pageProduct = null;
		if (StringUtils.isNotEmpty(productDescription) && StringUtils.isNotEmpty(productCode)) {
			pageProduct = productRepository.findByArticleDescriptionMatchesRegexAndArticleNoMatchesRegex(pageable, productDescription, productCode);
		} else if (StringUtils.isNotEmpty(productDescription) && StringUtils.isEmpty(productCode)) {
			pageProduct = productRepository.findByArticleDescriptionMatchesRegex(pageable, productDescription);
		} else if (StringUtils.isEmpty(productDescription) && StringUtils.isNotEmpty(productCode)) {
			pageProduct = productRepository.findByArticleNoMatchesRegex(pageable, productCode);
		}
		final Page<ProductListing> pageProductListing = pageProduct.map(r -> new ProductListing(r.getArticleNo(), r.getArticleDescription(), r.getArticleType()));
		return (PageImpl<ProductListing>) pageProductListing;

	}

	private void save(final Product Product) {
        productRepository.save(Product);
    }

	private ArrayList<ProductListing> getProductListings(final ArrayList<Product> products) {
		return products.stream()
				.map(r -> new ProductListing(r.getArticleNo(), r.getArticleDescription(), r.getArticleType()))
				.collect(Collectors.toCollection(ArrayList::new));
	}
}
