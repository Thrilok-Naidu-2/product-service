package com.marksandspencer.product.service;

import com.marksandspencer.product.domain.ProductStatusEvent;
import com.marksandspencer.product.domain.ProductStatusEventListing;
import com.marksandspencer.product.domain.response.ProductStatusEventList;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProductStatusEventService {

	Page<ProductStatusEventListing> getProductsListings(final Pageable pageable);

	ProductStatusEvent getFirstProductStatusEventByProductIdAndStatus(final String productId, final String status);

	List<ProductStatusEvent> getProductStatusEventsByProductIds(final List<String> productIds, final String status);

}
