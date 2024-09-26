package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import static com.marksandspencer.dataextract.domain.ProductEnums.AssortmentListType.C_AND_H;
import static com.marksandspencer.dataextract.domain.ProductEnums.AssortmentListType.OUTLET;
import static java.util.Arrays.asList;

@Component
public class CandhExtractQueries implements DataExtractQueries<Product> {

    private final ProductRepository productRepository;

    @Autowired
    public CandhExtractQueries(final ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public long count() {
        return productRepository.countByAssortmentListTypeIn(asList(C_AND_H, OUTLET));
    }

    @Override
    public Page<Product> findAll(final Pageable pageable) {
        return productRepository.findByAssortmentListTypeIn(asList(C_AND_H, OUTLET), pageable);
    }
}
