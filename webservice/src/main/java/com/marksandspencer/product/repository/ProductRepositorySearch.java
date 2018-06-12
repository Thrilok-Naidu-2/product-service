package com.marksandspencer.product.repository;

import com.marksandspencer.product.domain.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductRepositorySearch {

    Page<Product> findByParamsMatchRegex(String productIdRegex, String descriptionRegex, String barcodeRegex, String barcodeTypeRegex, String strokeNumberRegex, String colourCodeRegex, String assortmentListTypeRegex, String statusRegex, Pageable pageable);
}

