package com.marksandspencer.dataextract.repository;

/**
 * Created by b8569616_Sachin_Shetty on 04/05/2017.
 */

import com.marksandspencer.dataextract.domain.Product;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends MongoRepository<Product, String> {
}
