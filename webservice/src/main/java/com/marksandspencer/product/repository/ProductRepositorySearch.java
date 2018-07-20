package com.marksandspencer.product.repository;

import com.marksandspencer.product.domain.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.Instant;

public interface ProductRepositorySearch {

    Page<Product> findByParamsMatchRegex(String productId, String productDescription, String barcode, String barcodeType, String stroke, String colourCode, String assortmentListType, String statusRegex, Pageable pageable);

    Page<Product> listProductsByLastUpdatedSource(final Instant lastUpdatedSource, final Pageable pageable);
}

