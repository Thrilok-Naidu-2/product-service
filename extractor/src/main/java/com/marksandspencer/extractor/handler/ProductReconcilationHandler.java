package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.reconciliation.ProductReconciliation;
import com.marksandspencer.extractor.repository.ProductReconciliationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ProductReconcilationHandler {

	@Autowired
	private ProductReconciliationRepository productReconciliationRepository;

	List<ProductReconciliation.Idoc> idocList = new ArrayList<>();

	public List<ProductReconciliation> parseProductForReconciliation(List<Product> product) {
		final List<ProductReconciliation> productReconciliationList = new ArrayList<>();
		for (int i = 0; i < product.size(); i++) {
			productReconciliationList.add(createReconciliationData(product.get(i)));
		}
		return productReconciliationList;
	}

	public ProductReconciliation createReconciliationData(Product product) {
		ProductReconciliation productReconciliation = new ProductReconciliation();
		ProductReconciliation existingReconciledProduct = productReconciliationRepository.findByProductId(product.getProductId());
		productReconciliation.setProductId(product.getProductId());
		if (existingReconciledProduct == null) {
			productReconciliation.setIdocsProcessed(createIdocList(product));
		}
		if (existingReconciledProduct != null) {
			productReconciliation.setIdocsProcessed(createIdocList(product, existingReconciledProduct));
		}
		return productReconciliation;
	}

	public List<ProductReconciliation.Idoc> createIdocList(Product currentProduct) {
		idocList.add(new ProductReconciliation.Idoc(currentProduct.getSourceTransactionId(), currentProduct.getCreatedOn()));
		return idocList;
	}

	public List<ProductReconciliation.Idoc> createIdocList(Product product, ProductReconciliation existingReconciledProduct) {
		idocList = existingReconciledProduct.getIdocsProcessed();
		for (int i = 0; i < idocList.size(); i++) {
			if (!isIdocSame(product.getSourceTransactionId(), idocList.get(i).getIdocNumber())) {
				idocList.add(new ProductReconciliation.Idoc(product.getSourceTransactionId(), product.getCreatedOn()));
			}
		}

		return idocList;
	}

	public boolean isIdocSame(String existingIdoc, String currentIdoc) {
		return existingIdoc.equals(currentIdoc);
	}
}
