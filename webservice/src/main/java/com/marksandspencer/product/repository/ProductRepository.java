package com.marksandspencer.product.repository;

import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.projections.ProductWithBom;
import com.marksandspencer.product.domain.projections.ProductWithDeliveryData;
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

    @Query(value = "{'productId': {$eq : ?0}}")
    ProductWithDeliveryData findDeliveryDataByProductId(String productId);

    @Query(value = "{'productId': {$in : ?0}}")
    List<ProductWithDeliveryData> findDeliveryDataByProductIdIn(List<String> productIds);

    List<Product> findByProductIdIn(List<String> productIds);

    ProductWithBom findBomByProductId(String productId);

    @Query(value = "{'boms': {$ne : null}, 'boms.bomProductId' : {$eq : ?0}}")
    Page<Product> findByBomId(Pageable pageable, String bomId);

    @Query("{?0:{$in:?1}}")
    List<Product> findByAttributeIn(String attribute, List<String> values);

    @Query("{?0:{$in:?1}}")
    Page<Product> findByAttributeIn(Pageable pageable, String attribute, List<String> values);

    @Query(value = "{?0 : {$in : ?1}, ?2: {$eq : ?3}}")
    Page<Product> findByFilteredAttributeIn(Pageable pageable, String attribute, List<String> values, String filterAttribute, String filterValue);

    @Query(value = "{?0 : {$in : ?1}, ?2: {$eq : ?3}, ?4: {$eq : ?5}}")
    Page<Product> findByFilteredAttributeIn(Pageable pageable, String attribute, List<String> values, String filterAttribute, String filterValue, String filterAttribute2, String filterValue2);

    @Query(value = "{?0 : {$in : ?1}, ?2: {$eq : ?3}, ?4: {$eq : ?5}}")
    List<Product> findByFilteredAttributeIn(String attribute, List<String> values, String filterAttribute, String filterValue, String filterAttribute2, String filterValue2);

    @Query(value = "{?0 : {$in : ?1}, ?2: {$eq : ?3}, ?4: {$eq : ?5}, ?6: {$eq : ?7}}")
    List<Product> findByFilteredAttributeIn(String attribute, List<String> values, String filterAttribute, String filterValue, String filterAttribute2, String filterValue2, String filterAttribute3, String filterValue3);

    @Query(value = "{?0 : {$in : ?1}, ?2: {$eq : ?3}}")
    List<Product> findByFilteredAttributeIn(String attribute, List<String> values, String filterAttribute, String filterValue);

    @Query(value = "{?0:{ $elemMatch: { 'barcodes.upc': {$in : ?1} } }, ?2: {$eq : ?3}, ?4: {$eq : ?5}, ?6: {$eq : ?7}}")
    List<Product> findByBarcodeStrokeColourCodeAndRM(String version, List<String> values, String filterAttribute, String filterValue, String filterAttribute2, String filterValue2, String filterAttribute3, String filterValue3);

    @Query(value = "{?0:{ $elemMatch: { ?1: {$in : ?2} } }, ?3: {$eq : ?4}, ?5: {$eq : ?6}, ?7: {$eq : ?8}}")
    List<Product> findByAll(String version, String barcodeType, List<String> values, String filterAttribute, String filterValue, String filterAttribute2, String filterValue2, String filterAttribute3, String filterValue3);

    @Query(value = "{?0:{ $elemMatch: { ?1: {$in : ?2} } }, ?3: {$eq : ?4}, ?5: {$eq : ?6}}")
    List<Product> findByBarcodeAndFilteredAttributeIn(String version, String barcodeType, List<String> values, String filterAttribute, String filterValue, String filterAttribute2, String filterValue2);

    @Query(value = "{?0:{ $elemMatch: { ?1: {$in : ?2} } }}")
    List<Product> findByBarcodeAndFilteredAttributeIn(String version, String barcodeType, List<String> values);

    /**
     * Get a list of products from a list of barcodes.
     *
     * @param barcodes
     *         list of barcodes to search for
     * @return list of products that contain the barcodes
     */
    @Query(value = "{?0:{ $elemMatch: { ?1: {$in : ?2} } }}")
    List<Product> findByBarcodeIn(String version, String barcodeType, List<String> barcodes);

    @Query(value = "{ 'version.barcodes.upc': ?0 }")
    Product findProductByBarcode(String barcode);

    @Query(value = "{ ?0:{ $elemMatch: { 'barcodes.upc': ?1 } }, status:  {$regex: ?2, $options: 'i'}}")
    Product findProductByBarcodeAndStatus(String version, String barcode, String status);

    @Query(value = "{ ?0:{ $elemMatch: {?1: ?2 } } }")
    Product findProductByBarcodeAndType(String version, String barCodeType, String barcode);

    @Query(value = "{ ?0:{ $elemMatch: {?1: ?2 } } , status:{$regex: ?3, $options: 'i'} }")
    Product findProductByBarcodeAndStatusAndType(String version, String barCodeType, String barcode, String status);

    @Query(value = "{?0:{ $elemMatch: { 'barcodes.upc': {$in : ?1} } }, ?2: { $eq: ?3 }, ?4: { $eq: ?5} }")
    List<Product> findByBarcodeInAndTwoFilters(String version, List<String> values, String filterAttribute, String filterValue, String filterAttribute2, String filterValue2);

    @Query(value = "{ ?0:{ $elemMatch: { ?1: {$in : ?2} } }, strokeNumber: { $eq: ?3 } }")
    List<Product> findByBarcodeInAndStrokeNumberAndBarcodeType(String version, String barcodeType, List<String> barcodes, String stroke);

    @Query(value = "{ ?0:{ $elemMatch: { ?1: {$in : ?2} } }, outletProduct: { $eq: ?3 } }")
    List<Product> findByBarcodeInBarcodeTypeAndReplenishmentMethod(String version, String barcodeType, List<String> barcodes, String replenishment);

    @Query(value = "{ ?0:{ $elemMatch: { ?1: {$in : ?2} } }, colourCode: { $eq: ?3 } }")
    List<Product> findByBarcodeInAndColourCodeAndBarcodeType(String version, String barcodeType, List<String> barcodes, String colourCode);

    List<Product> findByProductIdInAndStrokeNumberAndColourCode(List<String> productIds, String stroke, String colourCode);

    List<Product> findByProductIdInAndStrokeNumber(List<String> productIds, String stroke);

    List<Product> findByProductIdInAndColourCode(List<String> productIds, String colourCode);

    @Query(value = "{?0:{ $elemMatch: { 'barcodes.upc': {$in : ?1} } }, ?2: {$eq : ?3}}")
    List<Product> findByBarcodeInAndOneFilter(String version, List<String> values, String filterAttribute, String filterValue);

}
