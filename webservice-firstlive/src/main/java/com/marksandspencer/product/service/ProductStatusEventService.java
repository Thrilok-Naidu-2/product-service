package com.marksandspencer.product.service;

import com.marksandspencer.product.domain.ProductStatusEvent;
import com.marksandspencer.product.domain.ProductStatusEventListing;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProductStatusEventService {

    Page<ProductStatusEventListing> getProductStatusEventListing(final Pageable pageable, final String status);

    ProductStatusEvent getFirstProductStatusEventByProductIdAndStatus(final String productId, final String status);

    List<ProductStatusEvent> getProductStatusEventsByProductIds(final List<String> productIds, final String status);

}
