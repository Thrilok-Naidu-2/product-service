package com.marksandspencer.product.repository;

import com.marksandspencer.product.domain.Product;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;

@Repository
public interface ProductRepository extends MongoRepository<Product, String> {

	Product findByProductId(String productId);

	Product findProductByBarcodeAndStatus(String barcode, String status);

	ArrayList<Product> findByProductDescriptionMatchesRegex(String regex);

    ArrayList<Product> findByProductIdMatchesRegex(String regex);

	ArrayList<Product> findByProductDescriptionMatchesRegexAndProductIdMatchesRegex(String descriptionRegex, String productIdRegex);
}
