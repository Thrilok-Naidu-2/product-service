package com.marksandspencer.extractor.service.impl;

import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.Version;
import com.marksandspencer.extractor.exception.NoCurrentVersionFoundException;
import com.marksandspencer.extractor.logging.ProductLoggingConstants;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.extractor.repository.ProductVersionUpdater;
import org.apache.commons.collections.ListUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductVersionUpdaterService {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	ProductRepository productRepository;

	ProductVersionUpdater productVersionUpdater;

	@Autowired
	public ProductVersionUpdaterService(final ProductRepository productRepository, ProductVersionUpdater productVersionUpdater) {
		this.productRepository = productRepository;
		this.productVersionUpdater = productVersionUpdater;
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
		try {
			Version currentVersion = findCurrentVersion0(product.getVersion());
			List<Version> versionList = removeExistingVersion0(product.getVersion());
			setCurrentVersion0(product, versionList, currentVersion);
			productVersionUpdater.update(product);
		} catch (NoCurrentVersionFoundException e) {
			logger.info(e.getMessage());
			List<Version> versionList = removeExistingVersion0(product.getVersion());
			product.setVersion(versionList);
			productVersionUpdater.update(product);
		} finally {
			MDC.remove(ProductLoggingConstants.LOGGING_FIELD_PRODUCTID);
		}
		logger.info("Product version updated successfully");
	}

	private Version findCurrentVersion0(List<Version> versionList) throws NoCurrentVersionFoundException {
		return versionList
				.stream()
				.filter(this::isCurrentVersion)
				.findFirst()
				.orElseThrow(() -> new NoCurrentVersionFoundException("No version 0 found for Product"));
	}

	private boolean isCurrentVersion(Version version) {
		LocalDate today = LocalDate.now();
		return (version.getRepStartDate().isAfter(today) && version.getRepEndDate().isBefore(today))
				|| (version.getRepStartDate().isEqual(today) || version.getRepEndDate().isEqual(today));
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

	private void setCurrentVersion0(Product product, List<Version> versionList, Version version0) {
		version0.setVersion(0);
		versionList.add(0, version0);
		product.setVersion(versionList);
	}
}