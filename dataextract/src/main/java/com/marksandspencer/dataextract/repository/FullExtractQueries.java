package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

@Component
public class FullExtractQueries implements DataExtractQueries<Product> {

    private final ProductRepository productRepository;

    @Autowired
    public FullExtractQueries(final ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public long count() {
        return productRepository.count();
    }

    @Override
    public Page<Product> findAll(final Pageable pageable) {
        return productRepository.findAll(pageable);
    }
}
