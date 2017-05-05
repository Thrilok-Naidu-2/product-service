package com.marksandspencer.product.repository;

import com.marksandspencer.product.domain.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

import java.util.ArrayList;

@Repository
public interface ProductRepository extends PagingAndSortingRepository<Product, String> {

	Product findByArticleNo(String articleNo);

	List<Product> findByArticleNoIn(List<String> articleNos);

	Product findProductByBarcodeAndStatus(String barcode, String status);

	PageImpl<Product> findByArticleDescriptionMatchesRegex(Pageable pageable, String regex);

    PageImpl<Product> findByArticleNoMatchesRegex(Pageable pageable, String regex);

	PageImpl<Product> findByArticleDescriptionMatchesRegexAndArticleNoMatchesRegex(Pageable pageable, String descriptionRegex, String articleNoRegex);
}
