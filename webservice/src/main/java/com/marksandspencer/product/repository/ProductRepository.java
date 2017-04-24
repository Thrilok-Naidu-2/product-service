package com.marksandspencer.product.repository;

import com.marksandspencer.product.domain.Product;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;

@Repository
public interface ProductRepository extends MongoRepository<Product, String> {

	Product findByArticleNo(String articleNo);

	public ArrayList<Product> findByArticleDescriptionMatchesRegex(String regex);

	public ArrayList<Product> findByArticleNoMatchesRegex(String regex);

	public ArrayList<Product> findByArticleDescriptionMatchesRegexAndArticleNoMatchesRegex(String descriptionRegex, String articleNoRegex);

//	String getArticleByUoM(String uoM, String creationStatus);
}
