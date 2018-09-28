package com.marksandspencer.product.service;

import com.marksandspencer.product.domain.ProductStatusEvent;

public interface ProductStatusEventService {

	ProductStatusEvent getFirstProductStatusEventByProductIdAndStatus(final String productId, final String status);

}
