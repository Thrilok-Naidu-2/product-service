package com.marksandspencer.product.service;

import com.marksandspencer.product.domain.ProductPackListing;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductPackService {

    Page<ProductPackListing> getProductPackByProductId(final Pageable pageable, final String productId);
}
