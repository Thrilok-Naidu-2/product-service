package com.marksandspencer.product.repository;

import com.marksandspencer.product.domain.Product;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends MongoRepository<Product, String> {

	Product findByArticleNo(String articleNo);

	List<Product> findByArticleNoIn(List<String> articleNos);
//	String getArticleByUoM(String uoM, String creationStatus);
}
