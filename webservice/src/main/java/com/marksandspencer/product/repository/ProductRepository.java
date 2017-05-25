package com.marksandspencer.product.repository;

import com.marksandspencer.product.domain.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface ProductRepository extends MongoRepository<Product, String> {

	Product findByProductId(String productId);

	List<Product> findByProductIdIn(List<String> productIds);

	@Query("{?0:{$in:?1}}")
	List<Product> findByAttributeIn(String attribute, List<String> values);

	@Query("{?0:{$in:?1}}")
	Page<Product> findByAttributeIn(Pageable pageable, String attribute, List<String> values);

	Product findProductByBarcodeAndStatus(String barcode, String status);

	@Query(value = "{_id : {$regex: ?0}, productDescription : {$regex: ?1}, barcode : {$regex: ?2}, strokeNumber : {$regex: ?3}, colourCode : {$regex: ?4}}")
	Page<Product> findByParamsMatchRegex(String productIdRegex, String descriptionRegex, String barcodeRegex, String strokeNumberRegex, String colourCodeRegex, Pageable pageable);
}
