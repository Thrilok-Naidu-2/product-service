package com.marksandspencer.product.service.impl;

import com.marksandspencer.product.domain.ProductPack;
import com.marksandspencer.product.domain.ProductPackListing;
import com.marksandspencer.product.repository.ProductPackRepository;
import com.marksandspencer.product.service.ProductPackService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductPackServiceImpl implements ProductPackService {

    private final ProductPackRepository productPackRepository;

    public ProductPackServiceImpl(ProductPackRepository productPackRepository) {
        this.productPackRepository = productPackRepository;
    }

    @Override
    public Page<ProductPackListing> getProductPackByProductId(final Pageable pageable, final String productId) {

        final Page<ProductPack> pageProduct = productPackRepository.findByProductId(pageable, productId);
        return pageProduct.map(ProductPackListing::new);

    }

    @Override
    public List<ProductPack> getProductPacksByProductId(String productId) {
        return productPackRepository.findProductPacksByProductId(productId);
    }
}
