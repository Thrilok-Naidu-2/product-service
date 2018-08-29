package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.deletedupc.ProductDeleted;
import com.marksandspencer.extractor.handler.event.ProductStatusChangeEventHandler;
import com.marksandspencer.extractor.handler.event.ProductUpdateEventHandler;
import com.marksandspencer.extractor.logging.ProductLoggingConstants;
import com.marksandspencer.extractor.parser.I0016UpdateParser;
import com.marksandspencer.extractor.repository.ProductDeletedRepository;
import com.marksandspencer.extractor.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Collections;
import java.util.List;

@Component
public class ProductUpdateHandler {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Value("${eventhub.sendEvents}")
	private boolean sendEvents;

	@Autowired
	private ProductRepository productRepository;

	@Autowired
    private ProductUpdateEventHandler productUpdateEventHandler;

	@Autowired
	private ProductStatusChangeEventHandler productStatusChangeEventHandler;

	@Autowired
	private I0016UpdateParser i0016UpdateParser;

	@Autowired
	private ProductDeletedRepository productDeletedRepository;

	public void processMessage(final I0016Message message) {
		final List<Product> products = getProductsFromMessage(message);
		products.forEach(this::processProduct);
	}

	private List<Product> getProductsFromMessage(final I0016Message message) {
		List<Product> products = Collections.emptyList();

		try {
			products = i0016UpdateParser.parseMessage(message);
			logger.info("Successfully parsed record for saving");
		} catch (Exception e) {
			logger.error("Unsuccessfully parsed record for saving", e);
		}
		return products;
	}

	protected void processProduct(final Product product) {
		MDC.put(ProductLoggingConstants.LOGGING_FIELD_PRODUCTID, product.getProductId());
		try {

			/**	Emitting status event irrespective of whether the status has changed in db to avoid the scenario of
			 *  an out of sequence message coming in and that has the time when a product moved to status 05 for the first time
			 * */
			if (sendEvents) {
				productStatusChangeEventHandler.process(product);
			}

			/** If  any product is moved to Deleted collection by Deletion Handler due to Status 08 or UPC removed and if we
			 * receive the same article again we need to reject and track it later. This is not bound to happen since the same article either would have reached status 08
			 * or UPC removed and processed by Deletion Handler but we still want to log it. Please refer Deletion handler logic for more details.
			 */
			final ProductDeleted productDeleted = findDeletedProduct(product.getProductId());

			if (productDeleted != null) {
				logger.warn("Product: " + product.getProductId() + " is not valid to be  processed since it is already part of Deleted Product");
			} else {
				final Product existingProduct = productRepository.findByProductId(product.getProductId());
				if (productIsMoreRecentOrSameAsProduct(product, existingProduct)) {
					saveProduct(product, existingProduct);
				} else {
					logger.info("Product not most recent Ignoring");
				}
			}
		} finally {
			MDC.remove(ProductLoggingConstants.LOGGING_FIELD_PRODUCTID);
		}
	}

	private boolean productIsMoreRecentOrSameAsProduct(final Product product, final Product comparisonProduct) {
		if (comparisonProduct == null) {
			return true;
		}
		final Instant productCreationTimestamp = product.getLastUpdatedSource();
		final Instant comparisonProductCreationTimestamp = comparisonProduct.getLastUpdatedSource();
		final int cmp = productCreationTimestamp.compareTo(comparisonProductCreationTimestamp);
		if (cmp == 0) {
			logger.info("Duplicate product");
		}
		return comparisonProductCreationTimestamp == null || (productCreationTimestamp != null
				&& cmp >= 0);
	}

	protected void saveProduct(final Product product, final Product existingProduct) {
		saveProduct(product);
		if (existingProduct != null) {
			logger.info("Existing Product is updated");
			if (sendEvents) {
				productUpdateEventHandler.process(product, existingProduct);
			}
		}
	}

	private void saveProduct(final Product product) {
		try {
			productRepository.save(product);
			logger.info("Product saved successfully");
		} catch (Exception e) {
			logger.error("Product could not be saved", e);
		}
	}

	private ProductDeleted findDeletedProduct(final String productId) {

		return  productDeletedRepository.findByProductId(productId);
	}

	public ProductRepository getProductRepository() {
		return productRepository;
	}

	//TODO - do injection through constructor
	public void setProductRepository(final ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

    public ProductUpdateEventHandler getProductUpdateEventHandler() {
        return productUpdateEventHandler;
    }

    //TODO - do injection through constructor
    public void setProductUpdateEventHandler(final ProductUpdateEventHandler productUpdateEventHandler) {
        this.productUpdateEventHandler = productUpdateEventHandler;
    }

	public ProductDeletedRepository getProductDeletedRepository() {
		return productDeletedRepository;
	}

	public void setProductDeletedRepository(ProductDeletedRepository productDeletedRepository) {
		this.productDeletedRepository = productDeletedRepository;
	}

	public ProductStatusChangeEventHandler getProductStatusChangeEventHandler() {
		return productStatusChangeEventHandler;
	}

	public void setProductStatusChangeEventHandler(final ProductStatusChangeEventHandler productStatusChangeEventHandler) {
		this.productStatusChangeEventHandler = productStatusChangeEventHandler;
	}
}

