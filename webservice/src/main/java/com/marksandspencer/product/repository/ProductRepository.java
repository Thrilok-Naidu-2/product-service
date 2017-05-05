package com.marksandspencer.product.repository;

import com.marksandspencer.product.domain.Product;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

import java.util.ArrayList;

@Repository
public interface ProductRepository extends MongoRepository<Product, String> {

	Product findByArticleNo(String articleNo);

	List<Product> findByArticleNoIn(List<String> articleNos);

	Product findProductByBarcodeAndStatus(String barcode, String status);

	ArrayList<Product> findByArticleDescriptionMatchesRegex(String regex);

    ArrayList<Product> findByArticleNoMatchesRegex(String regex);

	ArrayList<Product> findByArticleDescriptionMatchesRegexAndArticleNoMatchesRegex(String descriptionRegex, String articleNoRegex);
}
