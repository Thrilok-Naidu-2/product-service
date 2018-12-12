package com.marksandspencer.product.service.impl;

import com.marksandspencer.product.domain.ProductStatusEvent;
import com.marksandspencer.product.domain.ProductStatusEventListing;
import com.marksandspencer.product.domain.response.ProductStatusEventList;
import com.marksandspencer.product.exception.NoProductFoundException;
import com.marksandspencer.product.repository.ProductStatusEventRepository;
import com.marksandspencer.product.service.ProductStatusEventService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.apache.commons.lang3.StringUtils.isNotEmpty;

@Service
public class ProductStatusEventServiceImpl implements ProductStatusEventService {

	private final ProductStatusEventRepository productStatusEventRepository;

	public ProductStatusEventServiceImpl(final ProductStatusEventRepository productStatusEventRepository) {
		this.productStatusEventRepository = productStatusEventRepository;
	}

	@Override
	public Page<ProductStatusEventListing> getProductsListings(final Pageable pageable) {
		Page<ProductStatusEvent> pageProductStatusEvent = null;

		pageProductStatusEvent = productStatusEventRepository.findAll(pageable);

		return pageProductStatusEvent.map(ProductStatusEventListing::new);
	}

	@Override
	public ProductStatusEvent getFirstProductStatusEventByProductIdAndStatus(final String productId, final String status) {
		final ProductStatusEvent productStatusEvent = productStatusEventRepository.findByProductIdAndStatusAndFirstStatusEvent(productId, status, true);
		if (null == productStatusEvent) {
			throw new NoProductFoundException("Product with id " + productId + " could not be found.");
		}
		return productStatusEvent;
	}

	@Override
	public List<ProductStatusEvent> getProductStatusEventsByProductIds(final List<String> productIds, final String status) {
		return productStatusEventRepository.findByProductIdInAndStatusAndFirstStatusEvent(productIds, status, true);
	}

}
