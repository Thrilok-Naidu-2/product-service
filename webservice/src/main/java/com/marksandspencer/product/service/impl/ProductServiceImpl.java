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
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl implements ProductService {

	private final ProductRepository productRepository;

	public ProductServiceImpl(final ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	@Override
	public ArrayList<ProductListing> getProductsListings() {
		return productRepository.findAll().stream()
				.map(r -> new ProductListing(r.getArticleNo(), r.getArticleDescription(), r.getArticleType()))
				.collect(Collectors.toCollection(ArrayList::new));
	}

	@Override
	public Product getProductByArticleNo(final String articleNo) {
		return productRepository.findByArticleNo(articleNo);
	}

	@Override
	public List<Product> getProductByArticleNo(final List<String> articleNos) {
		return productRepository.findByArticleNoIn(articleNos);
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
	public String getArticleNoByUoM(final String UoM, final String creationStatus) {
		return "Product-id-1234";
	}

	private void save(final Product Product) {
        productRepository.save(Product);
    }
}
