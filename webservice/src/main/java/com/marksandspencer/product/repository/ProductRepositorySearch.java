package com.marksandspencer.product.repository;

import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductEnums;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.Optional;

public interface ProductRepositorySearch {

    Page<Product> findByParamsMatchRegex(String productId, String productDescription, String barcode, String barcodeType, String stroke, String colourCode, String assortmentListType, String statusRegex, Pageable pageable);

    Page<Product> listProductsByLastUpdatedSourceAndAssortmentListType(Optional<Instant> updatedFrom, final Optional<Instant> updatedTo, Optional<ProductEnums.AssortmentListType> assortmentListType, final Pageable pageable);
}

