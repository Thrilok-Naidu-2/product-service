package com.marksandspencer.product.repository;

import com.marksandspencer.product.domain.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductRepositorySearch {

    Page<Product> findByParamsMatchRegex(String productIdRegex, String descriptionRegex, String barcodeRegex, String strokeNumberRegex, String colourCodeRegex, Pageable pageable, String assortmentListTypeRegex, String statusRegex);
}

