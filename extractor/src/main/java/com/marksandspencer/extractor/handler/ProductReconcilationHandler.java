package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.reconciliation.ProductReconciliation;
import com.marksandspencer.extractor.repository.ProductReconciliationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

@Component
public class ProductReconcilationHandler {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private ProductReconciliationRepository productReconciliationRepository;

	public void parseProductForReconciliation(List<Product> product) {
		product.stream().forEach(this::createReconciliationData);
	}

	public void createReconciliationData(Product product) {
		ProductReconciliation existingReconciledProduct = productReconciliationRepository.findByProductId(product.getProductId());
		if (existingReconciledProduct == null) {
			ProductReconciliation productReconciliation = new ProductReconciliation();
			productReconciliation.setProductId(product.getProductId());
			productReconciliation.setIdocsProcessed(createIdocList(product));
			productReconciliationRepository.save(productReconciliation);
			logger.info("Reconciliation for the product " + product.getProductId() + " is done");
		} else {
			existingReconciledProduct.setIdocsProcessed(createIdocList(product, existingReconciledProduct));
			productReconciliationRepository.save(existingReconciledProduct);
			logger.info("Reconciliation for the product " + product.getProductId() + " is done");
		}
	}

	public List<ProductReconciliation.Idoc> createIdocList(Product currentProduct) {
		List<ProductReconciliation.Idoc> idocList = new ArrayList<>();
		idocList.add(new ProductReconciliation.Idoc(currentProduct.getSourceTransactionId(), currentProduct.getLastUpdatedSource()));
		return idocList;
	}

	public List<ProductReconciliation.Idoc> createIdocList(Product product, ProductReconciliation existingReconciledProduct) {
		List<ProductReconciliation.Idoc> idocList;
		idocList = existingReconciledProduct.getIdocsProcessed();
		int index = getIndex(idocList, product.getSourceTransactionId());
		if (index >= 0) {
			idocList.get(index).setLastUpdatedSource(product.getLastUpdatedSource());
		} else {
			idocList.add(new ProductReconciliation.Idoc(product.getSourceTransactionId(), product.getLastUpdatedSource()));
		}
		return idocList;
	}

	public int getIndex(List<ProductReconciliation.Idoc> existingIdocList, String currentIdoc) {
		return IntStream.range(0, existingIdocList.size()).filter(i -> existingIdocList.get(i).getIdocNumber().equals(currentIdoc)).findFirst().orElse(-1);
	}
}
