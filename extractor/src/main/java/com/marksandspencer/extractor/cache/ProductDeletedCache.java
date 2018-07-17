package com.marksandspencer.extractor.cache;

import com.marksandspencer.extractor.domain.persistence.deletedupc.ProductDeleted;
import com.marksandspencer.extractor.repository.ProductDeletedRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

import java.util.List;

import static java.util.Collections.unmodifiableList;

@Component
public class ProductDeletedCache implements ApplicationListener<ApplicationReadyEvent> {

    private final ProductDeletedRepository productDeletedRepository;

    private volatile List<ProductDeleted> deletedProducts;

    @Autowired
    public ProductDeletedCache(ProductDeletedRepository productDeletedRepository) {
        this.productDeletedRepository = productDeletedRepository;
    }

    public ProductDeleted getProductDeleted(final String productId) {

        if (deletedProducts == null) {
            refresh();
        }

        return deletedProducts.stream().filter(product -> product.getProductId().equals(productId)).findFirst().orElse(null);

    }

    public void refresh() {
        deletedProducts = unmodifiableList(productDeletedRepository.findAll());
    }

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        refresh();
    }
}

