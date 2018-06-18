package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.Product;
import com.marksandspencer.dataextract.domain.ProductWithDeliveryData;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends MongoRepository<Product, String> {

	List<Product> findBySupplyChainmethod(final String method);


}
