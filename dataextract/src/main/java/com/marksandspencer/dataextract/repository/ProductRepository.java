package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;

@Repository
public interface ProductRepository extends MongoRepository<Product, String> {

	Page<Product> findByAssortmentListType(Product.AssortmentListType assortmentListType, Pageable pageable);

	Page<Product> findByAssortmentListTypeIn(Collection<Product.AssortmentListType> assortmentListType, Pageable pageable);

	long countByAssortmentListType(Product.AssortmentListType assortmentListType);

	long countByAssortmentListTypeIn(Collection<Product.AssortmentListType> assortmentListType);

}
