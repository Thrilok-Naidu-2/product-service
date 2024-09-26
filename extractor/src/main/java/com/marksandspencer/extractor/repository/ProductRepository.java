package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.repository.referencedata.bulkupdate.ProductReferenceDataUpdater;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ProductRepository extends MongoRepository<Product, String>, ProductReferenceDataUpdater {

    Product findByProductId(String productId);

    List<Product> findAllByProductIdIn(List<String> productIds);

    @Query(value = "{assortmentListType: \"Foods\", version: {$elemMatch: {version: 0, $or: [{repStartDate: {$gt :?0}}, {repEndDate: {$lt :?0}}]}}}")
    List<Product> findFoodProductsWithIncorrectCurrentVersion(LocalDate date);

    @Query(value = "{assortmentListType: \"Foods\", version: {$elemMatch: {version: 0, repStartDate : {$exists : false}, repEndDate : {$exists : false}}}}")
    List<Product> findFoodProductsWithNoCurrentVersion();

}