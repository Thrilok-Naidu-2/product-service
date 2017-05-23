package com.marksandspencer.product.repository;

import com.marksandspencer.product.domain.Product;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface ProductRepository extends PagingAndSortingRepository<Product, String> {

	Product findByProductId(String productId);

	List<Product> findByProductIdIn(List<String> productIds);

	@Query("{?0:{$in:?1}}")
	List<Product> findByAttributeIn(String attribute, List<String> values);

	Product findProductByBarcodeAndStatus(String barcode, String status);

	PageImpl<Product> findByProductDescriptionMatchesRegex(Pageable pageable, String regex);

    PageImpl<Product> findByProductIdMatchesRegex(Pageable pageable, String regex);

	PageImpl<Product> findByProductDescriptionMatchesRegexAndProductIdMatchesRegex(Pageable pageable, String descriptionRegex, String productIdRegex);
}
