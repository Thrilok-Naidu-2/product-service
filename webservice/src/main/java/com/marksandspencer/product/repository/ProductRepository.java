package com.marksandspencer.product.repository;

import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.projections.ProductWithDeliveryData;
import com.marksandspencer.product.domain.projections.ProductWithBom;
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
public interface ProductRepository extends MongoRepository<Product, String>, ProductRepositoryGrouping, ProductRepositorySearch {


	Product findByProductId(String productId);

	ProductWithDeliveryData findDeliveryDataByProductId(String productId);

	List<Product> findByProductIdIn(List<String> productIds);

	ProductWithBom findBomByProductId(String productId);

	@Query("{?0:{$in:?1}}")
	List<Product> findByAttributeIn(String attribute, List<String> values);

	@Query("{?0:{$in:?1}}")
	Page<Product> findByAttributeIn(Pageable pageable, String attribute, List<String> values);

	@Query(value = "{?0 : {$in : ?1}, ?2: {$eq : ?3}}")
	Page<Product> findByFilteredAttributeIn(Pageable pageable, String attribute, List<String> values, String filterAttribute, String filterValue);

	@Query(value = "{?0 : {$in : ?1}, ?2: {$eq : ?3}, ?4: {$eq : ?5}}")
	Page<Product> findByFilteredAttributeIn(Pageable pageable, String attribute, List<String> values, String filterAttribute, String filterValue, String filterAttribute2, String filterValue2);

	@Query(value = "{?0 : {$in : ?1}, ?2: {$eq : ?3}, ?4: {$eq : ?5}, ?6: {$eq : ?7}}")
	Page<Product> findByFilteredAttributeIn(Pageable pageable, String attribute, List<String> values, String filterAttribute, String filterValue, String filterAttribute2, String filterValue2, String filterAttribute3, String filterValue3);

	@Query(value = "{?0 : {$in : ?1}, ?2: {$eq : ?3}, ?4: {$eq : ?5}}")
	List<Product> findByFilteredAttributeIn(String attribute, List<String> values, String filterAttribute, String filterValue, String filterAttribute2, String filterValue2);

	@Query(value = "{?0 : {$in : ?1}, ?2: {$eq : ?3}, ?4: {$eq : ?5}, ?6: {$eq : ?7}}")
	List<Product> findByFilteredAttributeIn(String attribute, List<String> values, String filterAttribute, String filterValue, String filterAttribute2, String filterValue2, String filterAttribute3, String filterValue3);

	@Query(value = "{?0 : {$in : ?1}, ?2: {$eq : ?3}}")
	List<Product> findByFilteredAttributeIn(String attribute, List<String> values, String filterAttribute, String filterValue);

	/**
	 * Get a list of products from a list of barcodes.
	 *
	 * @param barcodes
	 * 		list of barcodes to search for
	 * @return list of products that contain the barcodes
	 */
	@Query(value = "{ version.barcodes.upc: { $in: ?0 } }")
	List<Product> findByBarcodeIn(List<String> barcodes);

	@Query(value = "{ version.barcodes.upc: ?0 }")
	Product findProductByBarcode(String barcode);

	@Query(value = "{ version.barcodes.upc: ?0, status:  {$regex: ?1, $options: 'i'}}")
	Product findProductByBarcodeAndStatus(String barcode, String status);

	/**
	 * Get a list of products that match a barcode and the stroke passed.
	 *
	 * @param barcodes
	 * 		a list of barcodes to search for
	 * @param stroke
	 * 		the stroke to filter by
	 * @return products that match barcode and stroke
	 */
	@Query(value = "{ version.barcodes.upc: { $in: ?0 }, strokeNumber: { $eq: ?1 } }")
	List<Product> findByBarcodeInAndStrokeNumber(List<String> barcodes, String stroke);

	/**
	 * Get a list of products that match a barcode and the colourCode passed.
	 * NOTE: the colourCode is regex due to dodgy codes in the MongoDB. Expect this to be fixed, see ticket MFS-344
	 *
	 * @param barcodes
	 * 		a list of barcodes to search for
	 * @param colourCode
	 * 		the colourCode to filter by
	 * @return products that match barcode and stroke
	 */
	@Query(value = "{ version.barcodes.upc: { $in: ?0 }, colourCode: { $eq: ?1 } }")
	List<Product> findByBarcodeInAndColourCode(List<String> barcodes, String colourCode);

	/**
	 * Get a list of products that match a barcode and the stroke and the colourCode passed.
	 * NOTE: the colourCode is regex due to dodgy codes in the MongoDB. Expect this to be fixed, see ticket MFS-344
	 *
	 * @param barcodes
	 * 		a list of barcodes to search for
	 * @param stroke
	 * 		the stroke to filter by
	 * @param colourCode
	 * 		the colourCode to filter by
	 * @return products that match barcode and stroke
	 */
	@Query(value = "{ version.barcodes.upc: { $in: ?0 }, strokeNumber: { $eq: ?1 }, colourCode: { $eq: ?2} }")
	List<Product> findByBarcodeInAndStrokeNumberAndColourCode(List<String> barcodes, String stroke, String colourCode);

	List<Product> findByProductIdInAndStrokeNumberAndColourCode(List<String> productIds, String stroke, String colourCode);

	List<Product> findByProductIdInAndStrokeNumber(List<String> productIds, String stroke);

	List<Product> findByProductIdInAndColourCode(List<String> productIds, String colourCode);

}
