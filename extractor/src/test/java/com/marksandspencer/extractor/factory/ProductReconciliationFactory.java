package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.ProductEnums;
import com.marksandspencer.extractor.domain.persistence.reconciliation.ProductReconciliation;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ProductReconciliationFactory {

	private static String PRODUCT_ID = "1001";

	private static String SOURCE_TRANSACTION_ID = "101";

	private static String SOURCE_TRANSACTION_ID_1 = "102";

	private static Instant instant = Instant.parse("2018-07-07T00:00:00Z");

	private static Instant instant1 = Instant.parse("2018-07-08T00:00:00Z");

	public static Product getProduct_01() {
		Product product = ProductFactory.getProduct_001();
		product.setProductId(PRODUCT_ID);
		product.setSourceTransactionId(SOURCE_TRANSACTION_ID);
		product.setLastUpdatedSource(instant);
		return product;
	}

	public static Product getProduct_01_TimeStampUpdated() {
		Product product = ProductFactory.getProduct_001();
		product.setProductId(PRODUCT_ID);
		product.setSourceTransactionId(SOURCE_TRANSACTION_ID);
		product.setLastUpdatedSource(instant1);
		return product;
	}

	public static Product getProduct_01_UpcRemoved() {
		Product product = ProductFactory.getProduct_001();
		product.setProductId(PRODUCT_ID);
		product.setSourceTransactionId(SOURCE_TRANSACTION_ID);
		product.setBarcodes(null);
		product.setLastUpdatedSource(instant);
		return product;
	}

	public static Product getProduct_01_updated() {
		Product product = ProductFactory.getProduct_001();
		product.setProductId(PRODUCT_ID);
		product.setSourceTransactionId(SOURCE_TRANSACTION_ID_1);
		product.setLastUpdatedSource(instant1);
		return product;
	}

	public static List<ProductReconciliation.Idoc> getIdoc() {
		List<ProductReconciliation.Idoc> idocList = new ArrayList<>();
		ProductReconciliation.Idoc idoc = new ProductReconciliation.Idoc(SOURCE_TRANSACTION_ID, instant);
		idocList.add(0, idoc);
		return idocList;
	}

	public static List<ProductReconciliation.Idoc> getIdoc_updated() {
		List<ProductReconciliation.Idoc> idocList = new ArrayList<>();
		ProductReconciliation.Idoc idoc = new ProductReconciliation.Idoc(SOURCE_TRANSACTION_ID, instant);
		ProductReconciliation.Idoc idoc1 = new ProductReconciliation.Idoc(SOURCE_TRANSACTION_ID_1, instant1);
		idocList.add(0, idoc);
		idocList.add(1, idoc1);
		return idocList;
	}

	public static ProductReconciliation getReconciledProduct_01() {
		ProductReconciliation productReconciliation = new ProductReconciliation();
		productReconciliation.setProductId(PRODUCT_ID);
		productReconciliation.setIdocsProcessed(getIdoc());
		return productReconciliation;
	}

	public static ProductReconciliation getReconciledProduct_01_TimeStampUpdated() {
		ProductReconciliation productReconciliation = new ProductReconciliation();
		productReconciliation.setProductId(PRODUCT_ID);
		productReconciliation.setIdocsProcessed(Arrays.asList(new ProductReconciliation.Idoc(SOURCE_TRANSACTION_ID, instant1)));
		return productReconciliation;
	}


	public static ProductReconciliation getReconciledProduct_01_updated() {
		ProductReconciliation productReconciliation = new ProductReconciliation();
		productReconciliation.setProductId(PRODUCT_ID);
		productReconciliation.setIdocsProcessed(getIdoc_updated());
		return productReconciliation;
	}

	public static List<Product> getDeletedProducts() {

		List<Product> products = new ArrayList<>();

		Product deletedProduct = new Product();
		deletedProduct.setProductId("1234");
		deletedProduct.setSourceTransactionId(SOURCE_TRANSACTION_ID);
		deletedProduct.setLastUpdatedSource(instant);
		deletedProduct.setStatus("08");
		deletedProduct.setMessageId("1526278992");
		deletedProduct.setAssortmentListType(ProductEnums.AssortmentListType.C_AND_H);

		products.add(deletedProduct);

		Product deletedProduct1 = new Product();
		deletedProduct1.setProductId("1235");
		deletedProduct1.setSourceTransactionId(SOURCE_TRANSACTION_ID_1);
		deletedProduct1.setLastUpdatedSource(instant);
		deletedProduct1.setStatus("08");
		deletedProduct1.setMessageId("1526278987");
		deletedProduct1.setAssortmentListType(ProductEnums.AssortmentListType.FOODS);

		products.add(deletedProduct1);

		return products;
	}

	public static List<ProductReconciliation> getReconciledDataForDeletedProduct() {

		List<ProductReconciliation> productReconciliations = new ArrayList<>();
		ProductReconciliation productReconciliation = new ProductReconciliation();
		productReconciliation.setProductId("1234");
		productReconciliation.setIdocsProcessed(getIdoc());
		productReconciliations.add(productReconciliation);

		ProductReconciliation productReconciliation1 = new ProductReconciliation();
		productReconciliation1.setProductId("1235");
		productReconciliation1.setIdocsProcessed(Arrays.asList(new ProductReconciliation.Idoc(SOURCE_TRANSACTION_ID_1, instant)));
		productReconciliations.add(productReconciliation1);

		return productReconciliations;
	}

}
