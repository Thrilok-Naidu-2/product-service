package com.marksandspencer.product.service.impl;

import com.marksandspencer.product.domain.ProductStatusEvent;
import com.marksandspencer.product.domain.ProductStatusEventListing;
import com.marksandspencer.product.exception.NoProductFoundException;
import com.marksandspencer.product.repository.ProductStatusEventRepository;
import com.marksandspencer.product.service.ProductStatusEventService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductStatusEventServiceImpl implements ProductStatusEventService {

    private final ProductStatusEventRepository productStatusEventRepository;

    public ProductStatusEventServiceImpl(final ProductStatusEventRepository productStatusEventRepository) {
        this.productStatusEventRepository = productStatusEventRepository;
    }

    @Override
    public Page<ProductStatusEventListing> getProductStatusEventListing(final Pageable pageable, final String status) {
        Page<ProductStatusEvent> pageProductStatusEvent = null;

        pageProductStatusEvent = productStatusEventRepository.findByStatus(pageable, status);

        return pageProductStatusEvent.map(ProductStatusEventListing::new);
    }

    @Override
    public ProductStatusEvent getFirstProductStatusEventByProductIdAndStatus(final String productId, final String status) {
        final ProductStatusEvent productStatusEvent = productStatusEventRepository.findByProductIdAndStatus(productId, status);
        if (null == productStatusEvent) {
            throw new NoProductFoundException("Product with id " + productId + " could not be found.");
        }
        return productStatusEvent;
    }

    @Override
    public List<ProductStatusEvent> getProductStatusEventsByProductIds(final List<String> productIds, final String status) {
        return productStatusEventRepository.findByProductIdInAndStatus(productIds, status);
    }

}
