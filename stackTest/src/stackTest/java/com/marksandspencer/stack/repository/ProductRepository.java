package com.marksandspencer.stack.repository;

import com.marksandspencer.stack.configuration.ApplicationConfig;
import com.marksandspencer.stack.domain.ProductPlaceholder;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends MongoRepository<ProductPlaceholder, String> {
}
