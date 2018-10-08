package com.marksandspencer.product.service;

import com.marksandspencer.product.domain.ProductStatusEvent;

import java.util.List;

public interface ProductStatusEventService {

	ProductStatusEvent getFirstProductStatusEventByProductIdAndStatus(final String productId, final String status);

	List<ProductStatusEvent> getProductStatusEventsByProductIds(final List<String> productIds, final String status);

}
