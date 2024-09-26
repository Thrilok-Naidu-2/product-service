package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.Version;
import com.marksandspencer.extractor.domain.persistence.deletedupc.ProductDeleted;
import com.marksandspencer.extractor.domain.persistence.deletedupc.ProductDeletedVersion;
import com.marksandspencer.extractor.parser.I0016DeletionParser;
import com.marksandspencer.extractor.repository.ProductDeletedRepository;
import com.marksandspencer.extractor.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.marksandspencer.utils.xstream.CommonUtils.notEmptyCollection;

@Component
public class ProductDeletionHandler {

    public static final String LOGGING_FIELD_DELETIONIDS = "deletionIds";


    @Autowired
    private I0016DeletionParser i0016DeletionParser;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductDeletedRepository productDeletedRepository;


    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public void processMessage(final I0016Message message, final List<Product> existingProductsToBeDeleted) {

        try {

            // in deleted status 08
            List<Product> deletedProducts = i0016DeletionParser.parseMessageForDeletedProducts(message);

            List<String> deletionIds = deletedProducts.stream().map(product -> product.getProductId()).collect(Collectors.toList());

            if (deletionIds.size() > 0) {
                MDC.put(LOGGING_FIELD_DELETIONIDS, Objects.toString(deletionIds));
                logger.info("Successfully parsed records for deletion with Status 08, found {} to delete", deletionIds.size());
                MDC.remove(LOGGING_FIELD_DELETIONIDS);
                for (Product deletedProduct : deletedProducts) {
                    Product existingProduct = existingProductsToBeDeleted.stream().filter(product -> product.getProductId().equals(deletedProduct.getProductId())).findFirst().orElse(null);
                    processProductDeletedStatus(deletedProduct, existingProduct);
                }
                existingProductsToBeDeleted.removeAll(deletionIds);
            }
        } catch (Exception e) {
            logger.error("Unsuccessfully parsed records for deletion.", e);
        } finally {
            MDC.remove(LOGGING_FIELD_DELETIONIDS);
        }

    }

    private void deleteExistingProduct(final String id) {
        try {
            productRepository.deleteById(id);
            logger.info("Product with ID: " + id + " deleted successfully");
        } catch (Exception e) {
            logger.error("Product with ID: " + id + " was not deleted successfully", e);
        }
    }

    private void saveProductDeleted(final ProductDeleted product) {
        try {
            productDeletedRepository.save(product);

            logger.info("Deleted Product saved successfully");
        } catch (Exception e) {
            logger.error("Deleted Product could not be saved", e);
        }
    }

    private void processProductDeletedStatus(final Product product, final Product existingProduct) {

        if (existingProduct == null) {

            logger.info("Existing Product with ID: " + product.getProductId() + " is not found for deletion");

            /* Even there is no existing record we need to save the deleted product into Deleted Collection so that we can compare when valid or out of sequence article
             * comes later with status 05 and it should be handled in ProductUpdateHandler. Also we need to ensure to save first occurance of Deletion to retain the UPC info
             */
            ProductDeleted productDeleted = getExistingDeletedProduct(product.getProductId());
            if (productDeleted == null) {
                processProductDeleted(product);
            }
        } else {
            processProductDeleted(product, existingProduct);
        }
    }

    private void processProductDeleted(final Product product) {
        final ProductDeleted productDeleted = buildProductDeleted(product);
        final List<ProductDeletedVersion> versions = new ArrayList<>();
        final ProductDeletedVersion version = new ProductDeletedVersion();
        version.setVersion(0);
        versions.add(version);
        productDeleted.setVersion(versions);
        saveProductDeleted(productDeleted);
        deleteExistingProduct(product.getProductId());

    }

    private void processProductDeleted(final Product product, final Product existingProduct) {

        final ProductDeleted productDeleted = buildProductDeleted(product);

        getDetailsFromExistingProduct(existingProduct, productDeleted);

        saveProductDeleted(productDeleted);
        deleteExistingProduct(product.getProductId());

    }

    private void getDetailsFromExistingProduct(Product existingProduct, ProductDeleted productDeleted) {
        productDeleted.setLastActiveOffset(existingProduct.getOffset());
        productDeleted.setLastActivePartition(existingProduct.getPartition());
        productDeleted.setLastActiveDate(existingProduct.getLastUpdatedSource());
        List<Version> existingProductVersions = existingProduct.getVersion();
        if (notEmptyCollection(existingProductVersions)) {
            List<ProductDeletedVersion> versions = existingProductVersions.stream().map(this::copyExistingVersiontoDeletedVersion).collect(Collectors.toList());
            productDeleted.setVersion(versions);
        }
    }

    private ProductDeleted buildProductDeleted(final Product product) {
        ProductDeleted productDeleted = new ProductDeleted();
        productDeleted.setProductId(product.getProductId());
        productDeleted.setSourceTransactionId(product.getSourceTransactionId());
        productDeleted.setLastUpdatedSource(product.getLastUpdatedSource());
        productDeleted.setMessageId(product.getMessageId());
        productDeleted.setOffset(product.getOffset());
        productDeleted.setPartition(product.getPartition());
        productDeleted.setAssortmentListType(product.getAssortmentListType());
        productDeleted.setStatus(product.getStatus());

        return productDeleted;

    }

    private ProductDeletedVersion copyExistingVersiontoDeletedVersion(final Version existingVersion) {
        ProductDeletedVersion productDeletedVersion = new ProductDeletedVersion();
        productDeletedVersion.setVersion(existingVersion.getVersion());
        Version.Barcodes existingBarcodes = existingVersion.getBarcodes();
        if (existingBarcodes != null) {
            ProductDeletedVersion.Barcodes barcodes = new ProductDeletedVersion.Barcodes();
            barcodes.setShortCode(existingBarcodes.getShortCode());
            barcodes.setEan13(existingBarcodes.getEan13());
            barcodes.setEan8(existingBarcodes.getEan8());
            barcodes.setUpc(existingBarcodes.getUpc());
            barcodes.setUpcA(existingBarcodes.getUpcA());
            productDeletedVersion.setBarcodes(barcodes);
        }
        return productDeletedVersion;
    }

    private Product getExistingProduct(final String productId) {
        return productRepository.findByProductId(productId);
    }

    private ProductDeleted getExistingDeletedProduct(final String productId) {
        return productDeletedRepository.findByProductId(productId);
    }

    public ProductRepository getProductRepository() {
        return productRepository;
    }

    public void setProductRepository(final ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public ProductDeletedRepository getProductDeletedRepository() {
        return productDeletedRepository;
    }

    public void setProductDeletedRepository(ProductDeletedRepository productDeletedRepository) {
        this.productDeletedRepository = productDeletedRepository;
    }

    public I0016DeletionParser getI0016DeletionParser() {
        return i0016DeletionParser;
    }

    public void setI0016DeletionParser(I0016DeletionParser i0016DeletionParser) {
        this.i0016DeletionParser = i0016DeletionParser;
    }

}
