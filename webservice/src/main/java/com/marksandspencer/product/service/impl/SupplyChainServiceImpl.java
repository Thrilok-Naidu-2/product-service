package com.marksandspencer.product.service.impl;

import com.marksandspencer.product.domain.projections.ProductWithDeliveryData;
import com.marksandspencer.product.exception.NoProductFoundException;
import com.marksandspencer.product.repository.ProductRepository;
import com.marksandspencer.product.service.SupplyChainService;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SupplyChainServiceImpl implements SupplyChainService {

    private final ProductRepository productRepository;

    public SupplyChainServiceImpl(final ProductRepository productRepository) {
        this.productRepository = productRepository;
    }


    @Override
    public ProductWithDeliveryData getDeliveryDataByProductId(final String productId) {
        final ProductWithDeliveryData deliveryData = productRepository.findDeliveryDataByProductId(productId);
        if (deliveryData == null) {
            throw new NoProductFoundException("Product with id" + productId + " could not be found.");
        }

        if (deliveryData.getDeliveryData() == null) {
            throw new NoProductFoundException("deliverydata with id " + productId + " could not be found.");
        }
        return deliveryData;
    }

    @Override
    public List<ProductWithDeliveryData> getDeliveryDataListByProductIds(final List<String> productIds) {
        final List<ProductWithDeliveryData> deliveryDataList = productRepository.findDeliveryDataByProductIdIn(productIds);
        if (CollectionUtils.isEmpty(deliveryDataList)) {
            throw new NoProductFoundException("Products with ids " + productIds + " could not be found.");
        }

        final List<ProductWithDeliveryData> filteredDeliveryDataList = getFilteredDeliveryDataList(deliveryDataList);
        if (CollectionUtils.isEmpty(filteredDeliveryDataList)) {
            throw new NoProductFoundException("Delivery data for ids " + productIds + " could not be found.");
        }
        return filteredDeliveryDataList;
    }

    private List<ProductWithDeliveryData> getFilteredDeliveryDataList(final List<ProductWithDeliveryData> deliveryDataList) {
        return deliveryDataList
                .stream()
                .filter(deliveryData -> (null != deliveryData && null != deliveryData.getDeliveryData()))
                .collect(Collectors.toList());
    }
}
