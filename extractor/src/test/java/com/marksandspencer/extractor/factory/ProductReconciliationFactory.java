package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.reconciliation.ProductReconciliation;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ProductReconciliationFactory {

	public static Product getProduct_01() {
		Product product = ProductFactory.getProduct_001();
		product.setProductId("1001");
		product.setSourceTransactionId("101");
		product.setCreatedOn(LocalDate.parse("2018-07-07"));
		return product;
	}

	public static Product getProduct_01_updated() {
		Product product = ProductFactory.getProduct_001();
		product.setProductId("1001");
		product.setSourceTransactionId("102");
		product.setCreatedOn(LocalDate.parse("2018-07-08"));
		return product;
	}

	public static List<ProductReconciliation.Idoc> getIdoc() {
		List<ProductReconciliation.Idoc> idocList = new ArrayList<>();
		ProductReconciliation.Idoc idoc = new ProductReconciliation.Idoc("101", LocalDate.parse("2018-07-07"));
		idocList.add(0, idoc);
		return idocList;
	}

	public static List<ProductReconciliation.Idoc> getIdoc_updated() {
		List<ProductReconciliation.Idoc> idocList = new ArrayList<>();
		ProductReconciliation.Idoc idoc = new ProductReconciliation.Idoc("101", LocalDate.parse("2018-07-07"));
		ProductReconciliation.Idoc idoc1 = new ProductReconciliation.Idoc("102", LocalDate.parse("2018-07-08"));
		idocList.add(0, idoc);
		idocList.add(1, idoc1);
		return idocList;
	}

	public static ProductReconciliation getReconciledProduct_01() {
		ProductReconciliation productReconciliation = new ProductReconciliation();
		productReconciliation.setProductId("1001");
		productReconciliation.setIdocsProcessed(getIdoc());
		return productReconciliation;
	}

	public static ProductReconciliation getReconciledProduct_01_updated() {
		ProductReconciliation productReconciliation = new ProductReconciliation();
		productReconciliation.setProductId("1001");
		productReconciliation.setIdocsProcessed(getIdoc_updated());
		return productReconciliation;
	}


}
