package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.Product;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductStatusRepository extends MongoRepository<Product, String> {

	List<Product> findByStatus(final String status);


}
