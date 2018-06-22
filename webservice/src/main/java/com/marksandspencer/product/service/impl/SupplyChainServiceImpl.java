package com.marksandspencer.product.service.impl;

import com.marksandspencer.product.domain.projections.ProductWithDeliveryData;
import com.marksandspencer.product.exception.NoProductFoundException;
import com.marksandspencer.product.repository.ProductRepository;
import com.marksandspencer.product.service.SupplyChainService;
import org.springframework.stereotype.Service;

@Service
public class SupplyChainServiceImpl implements SupplyChainService {

	private final ProductRepository productRepository;

	public SupplyChainServiceImpl(final ProductRepository productRepository) {
		this.productRepository = productRepository;
	}


	@Override
	public ProductWithDeliveryData getDeliveryDataByProductId(final String productId) {
		final ProductWithDeliveryData deliveryData = productRepository.findDeliveryDataByProductId(productId);
		if (deliveryData == null ) {
			throw new NoProductFoundException("Product with id" + productId + " could not be found.");
		}
		
		if(deliveryData.getDeliveryData() == null) {
			throw new NoProductFoundException("deliverydata with id " + productId + " could not be found.");
		}
		return deliveryData;
	}


}
