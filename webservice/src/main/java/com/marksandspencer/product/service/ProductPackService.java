package com.marksandspencer.product.service;

import com.marksandspencer.product.domain.ProductPack;
import com.marksandspencer.product.domain.ProductPackListing;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProductPackService {

    Page<ProductPackListing> getProductPackByProductId(final Pageable pageable, final String productId);

    List<ProductPack> getProductPacksByProductId(final String productId);
}
