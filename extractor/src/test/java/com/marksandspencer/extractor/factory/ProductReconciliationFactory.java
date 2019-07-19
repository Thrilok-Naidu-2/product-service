package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.ProductEnums;
import com.marksandspencer.extractor.domain.persistence.reconciliation.ProductReconciliation;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Component
public class ProductReconciliationFactory {

	private static String PRODUCT_ID = "1001";

	private static String RECONCILED_PRODUCT_ID = "000000000021200085";

	private static String SOURCE_TRANSACTION_ID = "101";

	private static String SOURCE_TRANSACTION_ID_1 = "102";

	private static String SOURCE_TRANSACTION_ID_2 = "0000000011600593";

	private static String SOURCE_TRANSACTION_ID_3 = "0000000011600596";

	private static Instant instant = Instant.parse("2017-03-14T13:23:03Z");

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

	public static ProductReconciliation productReconciliation() {
		ProductReconciliation productReconciliation = new ProductReconciliation();
		productReconciliation.setProductId("000000000021200085");
		productReconciliation.setIdocsProcessed(null);
		return productReconciliation;
	}

	public static ProductReconciliation getReconciledProduct_01() {
		ProductReconciliation productReconciliation = new ProductReconciliation();
		productReconciliation.setProductId(RECONCILED_PRODUCT_ID);
		productReconciliation.setLastUpdatedSource(instant);
		productReconciliation.setIdocsProcessed(getIdoc());
		return productReconciliation;
	}

	public static ProductReconciliation getReconciledProduct_newMessageId() {
		ProductReconciliation productReconciliation = getReconciledProduct_01();
		productReconciliation.getIdocsProcessed().get(0).setMessageId("58C5FE66B1B62510E1008000UPDATED");
		return productReconciliation;
	}

	public static ProductReconciliation getReconciledProduct_01_updated() {
		ProductReconciliation productReconciliation = getReconciledProduct_01();
		productReconciliation.setProductId(RECONCILED_PRODUCT_ID);
		productReconciliation.setIdocsProcessed(getIdoc_updated());
		return productReconciliation;
	}

	public static List<ProductReconciliation.Idoc> getIdoc() {
		List<ProductReconciliation.Idoc> idocList = new ArrayList<>();
		ProductReconciliation.Idoc idoc = new ProductReconciliation.Idoc(SOURCE_TRANSACTION_ID_2, "0", "58C5FE66B1B62510E10080000A9020E8", instant);
		idocList.add(0, idoc);
		return idocList;
	}

	public static List<ProductReconciliation.Idoc> getIdoc_updated() {
		List<ProductReconciliation.Idoc> idocList = new ArrayList<>();
		ProductReconciliation.Idoc idoc = new ProductReconciliation.Idoc(SOURCE_TRANSACTION_ID_2, "0", "58C5FE66B1B62510E10080000A9020E8", instant);
		ProductReconciliation.Idoc idoc1 = new ProductReconciliation.Idoc(SOURCE_TRANSACTION_ID_3, "1", "58C5FE66B1B62510E10080000A9020UPDATED", instant);
		idocList.add(0, idoc);
		idocList.add(1, idoc1);
		return idocList;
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

}
