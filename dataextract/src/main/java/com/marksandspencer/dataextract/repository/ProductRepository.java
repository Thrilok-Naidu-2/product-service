package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.Product;
import com.marksandspencer.dataextract.domain.ProductEnums;
import com.marksandspencer.dataextract.domain.projections.ProductWithBom;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Collection;

@Repository
public interface ProductRepository extends MongoRepository<Product, String> {

	Page<Product> findByAssortmentListType(ProductEnums.AssortmentListType assortmentListType, Pageable pageable);

	Page<Product> findByAssortmentListTypeIn(Collection<ProductEnums.AssortmentListType> assortmentListType, Pageable pageable);

	Page<ProductWithBom> findByBomsNotNull(Pageable pageable);

	long countByAssortmentListType(ProductEnums.AssortmentListType assortmentListType);

	long countByAssortmentListTypeIn(Collection<ProductEnums.AssortmentListType> assortmentListType);

}
