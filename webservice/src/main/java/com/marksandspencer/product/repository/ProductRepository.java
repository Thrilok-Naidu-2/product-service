package com.marksandspencer.product.repository;

import com.marksandspencer.product.domain.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * This class is the list of mongo queries that return Product objects.
 * NOTE: The @Query annotations will stop working if the attribute name changes in the database.
 */
@Repository
public interface ProductRepository extends MongoRepository<Product, String> {

	Product findByProductId(String productId);

	List<Product> findByProductIdIn(List<String> productIds);

	@Query("{?0:{$in:?1}}")
	List<Product> findByAttributeIn(String attribute, List<String> values);

	@Query("{?0:{$in:?1}}")
	Page<Product> findByAttributeIn(Pageable pageable, String attribute, List<String> values);

	/**
	 * Get a list of products from a list of barcodes.
	 *
	 * @param barcodes
	 * 		list of barcodes to search for
	 * @return list of products that contain the barcodes
	 */
	List<Product> findByBarcodeIn(List<String> barcodes);

	Product findProductByBarcodeAndStatus(String barcode, String status);

	@Query(value = "{_id : {$regex: ?0}, productDescription : {$regex: ?1}, barcode : {$regex: ?2}, strokeNumber : {$regex: ?3}, colourCode : {$regex: ?4}}")
	Page<Product> findByParamsMatchRegex(String productIdRegex, String descriptionRegex, String barcodeRegex, String strokeNumberRegex, String colourCodeRegex, Pageable pageable);

	/**
	 * Get a list of products that match a barcode and the stroke passed.
	 *
	 * @param barcodes
	 * 		a list of barcodes to search for
	 * @param stroke
	 * 		the stroke to filter by
	 * @return products that match barcode and stroke
	 */
	@Query(value = "{ barcode: { $in: ?0 } , strokeNumber: { $regex: ?1 } }")
	List<Product> findByBarcodeInAndStrokeNumber(List<String> barcodes, String stroke);

}
