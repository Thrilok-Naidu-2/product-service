package com.marksandspencer.extractor.service.impl;

import com.google.common.collect.Iterables;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.Version;
import com.marksandspencer.extractor.handler.event.ProductUpdateEventHandler;
import com.marksandspencer.extractor.logging.ProductLoggingConstants;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.extractor.repository.ProductVersionUpdater;
import com.mongodb.client.result.UpdateResult;
import org.apache.commons.collections4.ListUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProductVersionUpdaterService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private ProductRepository productRepository;

    private ProductVersionUpdater productVersionUpdater;

    private ProductUpdateEventHandler productUpdateEventHandler;

    @Value("${kafkaeventhub.sendEvents}")
    private boolean sendEvents;

    @Value("${kafkaeventhub.productChangeEvents}")
    private boolean sendProductChangeEvents;

    @Autowired
    public ProductVersionUpdaterService(final ProductRepository productRepository, ProductVersionUpdater productVersionUpdater, ProductUpdateEventHandler productUpdateEventHandler) {
        this.productRepository = productRepository;
        this.productVersionUpdater = productVersionUpdater;
        this.productUpdateEventHandler = productUpdateEventHandler;
    }

    public void updateCurrentVersionForFoodProducts() {
        logger.info("Version 0 update job : Started");
        List<Product> foodProductsWithIncorrectCurrentVersion = productRepository.findFoodProductsWithIncorrectCurrentVersion(LocalDate.now());
        List<Product> foodProductsWithNoCurrentVersion = productRepository.findFoodProductsWithNoCurrentVersion();
        List<Product> productList = ListUtils.union(foodProductsWithIncorrectCurrentVersion, foodProductsWithNoCurrentVersion);

        productList.forEach(this::updateCurrentVersion);
        logger.info("Version 0 update job : Completed");
    }

    private void updateCurrentVersion(Product product) {
        MDC.put(ProductLoggingConstants.LOGGING_FIELD_PRODUCTID, product.getProductId());

        Product existingProduct = productRepository.findByProductId(product.getProductId());

        Optional<Version> currentVersion0 = findCurrentVersion0(product.getVersion());
        List<Version> updatedVersions = removeExistingVersion0(product.getVersion());
        Version newVersion0;
        try {
            if (currentVersion0.isPresent()) {
                newVersion0 = new Version(currentVersion0.get());
            } else {
                logger.info("No current version 0 found for Product");
                newVersion0 = new Version(Iterables.getLast(product.getVersion()));
                newVersion0.setRepStartDate(null);
                newVersion0.setRepEndDate(null);
                newVersion0.setUnitNetWeight(null);
                newVersion0.setDrainedWeight(null);
            }
            newVersion0.setVersion(0);
            updatedVersions.add(0, newVersion0);
            product.setVersion(updatedVersions);
            UpdateResult updateResult = productVersionUpdater.update(product);
            if (updateResult.getModifiedCount() == 1) {
                logger.info("Product version updated successfully");
            } else {
                logger.debug("No change in product version");
            }
            if (sendEvents && sendProductChangeEvents) {
                Product updatedProduct = productRepository.findByProductId(product.getProductId());
                productUpdateEventHandler.processEvent(updatedProduct, existingProduct);
            }
        } catch (Exception e) {
            logger.error("Error while setting version 0 : ", e.getMessage());
        } finally {
            MDC.remove(ProductLoggingConstants.LOGGING_FIELD_PRODUCTID);
        }
    }

    private Optional<Version> findCurrentVersion0(List<Version> versionList) {
        return versionList
                .stream()
                .filter(this::isCurrentVersion)
                .findFirst();
    }

    private boolean isCurrentVersion(Version version) {
        LocalDate today = LocalDate.now();
        return (version.getRepStartDate() != null && version.getRepEndDate() != null && !version.getRepStartDate().isAfter(today)) && (!version.getRepEndDate().isBefore(today));
    }

    private List<Version> removeExistingVersion0(List<Version> versionList) {
        return versionList
                .stream()
                .filter(this::isNotVersion0)
                .collect(Collectors.toList());
    }

    private boolean isNotVersion0(Version version) {
        return version.getVersion() != 0;
    }
}