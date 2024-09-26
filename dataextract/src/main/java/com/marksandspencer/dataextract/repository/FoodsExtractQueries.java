package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import static com.marksandspencer.dataextract.domain.ProductEnums.AssortmentListType.FOODS;

@Component
public class FoodsExtractQueries implements DataExtractQueries<Product> {

    private final ProductRepository productRepository;

    @Autowired
    public FoodsExtractQueries(final ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public long count() {
        return productRepository.countByAssortmentListType(FOODS);
    }

    @Override
    public Page<Product> findAll(final Pageable pageable) {
        return productRepository.findByAssortmentListType(FOODS, pageable);
    }
}
